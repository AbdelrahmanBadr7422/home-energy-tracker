
package com.microservices_journey.device_service;

import com.microservices_journey.device_service.entity.Device;
import com.microservices_journey.device_service.model.DeviceType;
import com.microservices_journey.device_service.repository.DeviceRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@SpringBootTest
class DeviceServiceApplicationTests {

    public static final int NUMBER_OF_USERS = 25;
    public static final int MIN_DEVICES_PER_USER = 3;
    public static final int MAX_DEVICES_PER_USER = 6;

    @Autowired
    private DeviceRepository deviceRepository;

    @Test
    void contextLoads() {
    }

    @Disabled
    @Test
    void createDevices() {

        List<String> deviceNames = List.of(
                "Smart Home Speaker",
                "Security Camera",
                "Smart Thermostat",
                "Smart LED Light",
                "Smart Door Lock",
                "Video Doorbell",
                "Wireless Smart Speaker",
                "Indoor Security Camera",
                "Climate Control Thermostat",
                "RGB Smart Light",
                "Fingerprint Smart Lock",
                "AI Video Doorbell"
        );

        List<String> locations = List.of(
                "Living Room",
                "Master Bedroom",
                "Kitchen",
                "Home Office",
                "Dining Room",
                "Bathroom",
                "Garage",
                "Garden",
                "Front Door",
                "Backyard",
                "Hallway",
                "Balcony"
        );

        DeviceType[] deviceTypes = DeviceType.values();

        List<Device> devices = new ArrayList<>();

        for (long userId = 1; userId <= NUMBER_OF_USERS; userId++) {

            // Each user gets between 3 and 6 devices
            int numberOfDevices = 3 + (int) (userId % 4);

            for (int i = 0; i < numberOfDevices; i++) {

                int index = (int) ((userId + i) % deviceNames.size());

                Device device = Device.builder()
                        .name(deviceNames.get(index) + " " + (i + 1))
                        .type(deviceTypes[(int) ((userId + i) % deviceTypes.length)])
                        .location(locations.get((int) ((userId * 3 + i) % locations.size())))
                        .userId(userId)
                        .build();

                devices.add(device);
            }
        }

        deviceRepository.saveAll(devices);

        log.info("Successfully populated {} devices", devices.size());

        for (var ref = new Object() {
            long userId = 1;
        }; ref.userId <= NUMBER_OF_USERS; ref.userId++) {
            long count = devices.stream()
                    .filter(device -> device.getUserId().equals(ref.userId))
                    .count();

            log.info("User ID: {} has {} devices", ref.userId, count);
        }
    }
}
