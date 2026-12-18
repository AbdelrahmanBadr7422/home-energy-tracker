package com.microservices_journey.ingestion_service.simulation;

import com.microservices_journey.ingestion_service.dto.EnergyUsageDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Random;

@Component
@Slf4j
public class ContinuousDataSimulator implements CommandLineRunner {
    private final RestTemplate restTemplate = new RestTemplate();
    private final Random random = new Random();

    @Value("${simulation.requests-per-intervals}")
    private int requestsPerInterval;

    @Value("${simulation.endpoint}")
    private String ingestionEndPiont;

    @Override
    public void run(String... args) throws Exception {
        log.info("Simulation started...");
    }

    @Scheduled(fixedRateString = "${simulation.interval-ms}")
    public void sendMockData() {
        for (int i = 0; i <= requestsPerInterval; i++) {
            EnergyUsageDto dto = EnergyUsageDto.builder().deviceId(random.nextLong(1, 6)).energyConsumed(Math.round(random.nextDouble(0.0, 2.0) * 100.0) / 100.0).timestamp(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()).build();
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                HttpEntity<EnergyUsageDto> entity = new HttpEntity<>(dto, headers);
                restTemplate.postForEntity(ingestionEndPiont, entity, Void.class);

                log.info("sent mock data...");
            } catch (RuntimeException e) {
                log.error("sent mock data failed {}.", e.getMessage());
            }
        }
    }
}
