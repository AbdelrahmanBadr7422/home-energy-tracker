package com.microservices_journey.usage_service.service;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.QueryApi;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import com.microservices_journey.kafka.event.AlertingEvent;
import com.microservices_journey.kafka.event.EnergyUsageEvent;
import com.microservices_journey.usage_service.client.DeviceClient;
import com.microservices_journey.usage_service.client.UserClient;
import com.microservices_journey.usage_service.dto.DeviceDto;
import com.microservices_journey.usage_service.dto.UsageDto;
import com.microservices_journey.usage_service.dto.UserDto;
import com.microservices_journey.usage_service.model.Device;
import com.microservices_journey.usage_service.model.DeviceEnergy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UsageService {
    private final InfluxDBClient influxDBClient;

    private final DeviceClient deviceClient;
    private final UserClient userClient;

    private final KafkaTemplate<String, AlertingEvent> kafkaTemplate;

    public UsageService(InfluxDBClient influxDBClient, DeviceClient deviceClient, UserClient userClient, KafkaTemplate kafkaTemplate) {
        this.influxDBClient = influxDBClient;
        this.deviceClient = deviceClient;
        this.userClient = userClient;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Value("${influx.bucket}")
    private String influxBucket;

    @Value("${influx.org}")
    private String influxOrg;

    @KafkaListener(topics = "energy-usage", groupId = "usage-service")
    public void energyUsageEvent(EnergyUsageEvent energyUsageEvent) {
//        log.info("Received energy usage event: {}", energyUsageEvent);
        Point point = Point.measurement("energy-usage").addTag("deviceId", String.valueOf(energyUsageEvent.deviceId())).addField("energyConsumed", energyUsageEvent.energyConsumed()).time(energyUsageEvent.timestamp(), WritePrecision.MS);

        influxDBClient.getWriteApiBlocking().writePoint(influxBucket, influxOrg, point);
    }

    @Scheduled(cron = "*/10 * * * * * ")
    public void aggregationDeviceEnergyUsage() {
        final Instant now = Instant.now();
        final Instant oneHourAgo = now.minusSeconds(3600);

        String fluxQuery = String.format("""
                from(bucket: "%s")
                    |> range(start: time(v: "%s"), stop: time(v: "%s"))
                    |> filter(fn: (r) => r["_measurement"] == "energy-usage")
                    |> filter(fn: (r) => r["_field"] == "energyConsumed")
                    |> group(columns:["deviceId"])
                    |> sum(column: "_value")
                """, influxBucket, oneHourAgo.toString(), now);

        QueryApi queryApi = influxDBClient.getQueryApi();
        List<FluxTable> tables = queryApi.query(fluxQuery, influxOrg);

        List<DeviceEnergy> deviceEnergies = new ArrayList<>();
        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                String deviceIdStr = (String) record.getValueByKey("deviceId");
                Double energyConsumed = (Double) record.getValueByKey("_value") != null ? ((Number) record.getValueByKey("_value")).doubleValue() : 0.0;
                Long userId = (Long) record.getValueByKey("userId");

                deviceEnergies.add(DeviceEnergy.builder().deviceId(Long.valueOf(deviceIdStr)).energyConsumed(energyConsumed).build());
            }
            log.info("Aggregated Device Energies over the past hour: {}", deviceEnergies);
            for (DeviceEnergy deviceEnergy : deviceEnergies) {
                try {
                    final DeviceDto deviceResponse = deviceClient.getDeviceById(deviceEnergy.getDeviceId());
                    if (deviceResponse == null || deviceResponse.id() == null) {
                        log.warn("Device with id {} not found", deviceEnergy.getDeviceId());
                        continue;
                    }
                    deviceEnergy.setUserId(deviceResponse.userId());
                } catch (Exception e) {
                    log.warn("Device with id {} not found", deviceEnergy.getDeviceId());
                }
            }

            deviceEnergies.removeIf(de -> de.getUserId() == null);

            Map<Long, List<DeviceEnergy>> userDeviceEnergyMap = deviceEnergies.stream().collect(Collectors.groupingBy(DeviceEnergy::getUserId));

            log.info("User Device Energy Map: {}", userDeviceEnergyMap);

            List<Long> userIds = new ArrayList<>(userDeviceEnergyMap.keySet());
            final Map<Long, Double> userThresholdMap = new HashMap<>();
            final Map<Long, String> userEmailMap = new HashMap<>();

            for (Long userId : userIds) {
                try {
                    UserDto user = userClient.getUserById(userId);
                    if (user == null || user.id() == null || !user.alerting()) {
                        log.warn("User with id {} not found, or alerting is disabled", userId);
                        continue;
                    }
                    userThresholdMap.put(userId, user.energyAlertingThreshold());
                    userEmailMap.put(userId, user.email());
                } catch (Exception e) {
                    log.warn("Failed to fetch user for ID - {}", userId);
                }
            }
            log.info("User Threshold Map: {}", userThresholdMap);

            final List<Long> alertingUsers = new ArrayList<>(userThresholdMap.keySet());
            for (final Long userId : alertingUsers) {
                final Double threshold = userThresholdMap.get(userId);
                final List<DeviceEnergy> deviceEnergyList = userDeviceEnergyMap.get(userId);

                final Double totalConsumption = deviceEnergyList.stream().mapToDouble(DeviceEnergy::getEnergyConsumed).sum();

                if (totalConsumption > threshold) {
                    log.info("ALERT: User ID {} has exceeded the energy threshold" + "Total Consumption: {}, Threshold: {}", userId, totalConsumption, threshold);

                    final AlertingEvent alertingEvent = AlertingEvent.builder().userId(userId).message("Energy consumption threshold exceeded").threshold(threshold).energyConsumed(totalConsumption).email(userEmailMap.get(userId)).build();

                    kafkaTemplate.send("energy-alerts", alertingEvent);
                } else {
                    log.info("User ID {} is within the energy threshold" + "Total Consumption: {}, Threshold: {}", userId, totalConsumption, threshold);
                }
            }
        }
    }


    public UsageDto getXDaysUsageForUser(Long userId, int days) {
        log.info("Getting usage for user {}, over past {} days", userId, days);
        final List<DeviceDto> devicesDto = deviceClient.getAlldevicesForUser(userId);
        final List<Device> devices = new ArrayList<>();
        for (DeviceDto deviceDto : devicesDto) {
            devices.add(
                    Device.builder()
                            .id(deviceDto.id())
                            .name(deviceDto.name())
                            .type(deviceDto.type())
                            .location(deviceDto.location())
                            .userId(deviceDto.userId())
                            .build()
            );
        }

        if (devices.isEmpty()) {
            return UsageDto.builder().userId(userId).devices(null).build();
        }

        List<String> deviceIdStrings = devices.stream().map(Device::getId).filter(Objects::nonNull).map(String::valueOf).toList();

        final Instant now = Instant.now();
        final Instant start = now.minusSeconds((long) days * 24 * 60 * 60);

        final String deviceFilter = deviceIdStrings.stream().map(idStr -> String.format("r[\"deviceId\"] == \"%s\"", idStr)).collect(Collectors.joining(" or "));

        String fluxQuery = String.format("""
                from(bucket: "%s")
                    |> range(start: time(v: %s),stop: time(v: %s))
                    |> filter(fn: (r) => r["_measurement"] == "energy_usage")
                    |> filter(fn: (r) => r["_field"] == "energyConsumed")
                    |> filter(fn: (r) => %s)
                    |> group(columns: ["deviceId"])
                    |> sum(column: "_value")
                """,
                influxBucket,
                start.toString(),
                now.toString(),
                deviceFilter);

        final Map<Long, Double> aggregatedMap = new HashMap<>();
        try {
            QueryApi queryApi = influxDBClient.getQueryApi();
            List<FluxTable> tables = queryApi.query(fluxQuery);
            for (FluxTable table : tables) {
                for (FluxRecord record : table.getRecords()) {
                    Object deviceObj = record.getValueByKey("deviceId");
                    String deviceIdStr = deviceObj == null ? "" : deviceObj.toString();
                    if (Objects.equals(deviceIdStr, "")) continue;

                    Double energyConsumed = record.getValueByKey("_value") instanceof Number ?
                            ((Number) record.getValueByKey("_value")).doubleValue() : 0.0;
                    try {
                        Long deviceId = Long.valueOf(deviceIdStr);
                        aggregatedMap.put(deviceId, aggregatedMap.getOrDefault(deviceId, 0.0) + energyConsumed);
                    } catch (Exception e) {
                        log.warn("Failed to parse deviceId form flux record: {}", deviceIdStr);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Failed to query InfluxDB for user {} usage over {} days: {}", userId, days, e.getMessage());

            devices.forEach(device -> {
                device.setEnergyConsumed(0.0);
            });
            return UsageDto.builder().userId(userId).devices(null).build();
        }
        for (Device device : devices) {
            if (device.getUserId() == null || device.getId() == null) continue;
            device.setEnergyConsumed(aggregatedMap.getOrDefault(device.getId(), 0.0));
        }
        log.info("Aggregated energy consumption for userId {}: {}", userId, aggregatedMap);

        final List<DeviceDto> resultDevices = devices.stream()
                .map(device -> DeviceDto.builder()
                        .id(device.getId())
                        .name(device.getName())
                        .type(device.getType())
                        .location(device.getLocation())
                        .userId(device.getUserId())
                        .energyConsumed(device.getEnergyConsumed())
                        .build())
                .toList();
        return UsageDto.builder().userId(userId).devices(resultDevices).build();
    }
}
