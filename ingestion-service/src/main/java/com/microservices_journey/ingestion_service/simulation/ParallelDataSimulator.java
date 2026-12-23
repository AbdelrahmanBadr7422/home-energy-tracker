package com.microservices_journey.ingestion_service.simulation;

import com.microservices_journey.ingestion_service.dto.EnergyUsageDto;
import jakarta.annotation.PreDestroy;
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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

@Component
@Slf4j
public class ParallelDataSimulator implements CommandLineRunner {
    private ExecutorService executorService;

    private final RestTemplate restTemplate = new RestTemplate();
    private final Random random = new Random();

    @Value("${simulation.parallel-threads}")
    private int parallelThreads;

    @Value("${simulation.endpoint}")
    private String ingestionEndpoint;

    @Value("${simulation.requests-per-intervals}")
    private int requestsPerInterval;

    public ParallelDataSimulator() {
        this.executorService = Executors.newCachedThreadPool();
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("ParallelDataSimulator Started...");
        ((ThreadPoolExecutor) executorService).setCorePoolSize(parallelThreads);
    }

    @Scheduled(fixedRateString = "${simulation.interval-ms}")
    public void sendMockData() {
        int batchSize = requestsPerInterval / parallelThreads;
        int remainder = requestsPerInterval % parallelThreads;
        for (int i = 0; i < parallelThreads; i++) {
            int requestsForThreads = batchSize + (i < remainder ? 1 : 0);
            executorService.submit(() -> {
                for (int j = 0; j < requestsForThreads; j++) {
                    EnergyUsageDto dto = EnergyUsageDto.builder().deviceId(random.nextLong(1, 200)).energyConsumed(Math.round(random.nextDouble(0.0, 2.0) * 100.0) / 100.0).timestamp(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()).build();
                    try {
                        HttpHeaders headers = new HttpHeaders();
                        headers.setContentType(MediaType.APPLICATION_JSON);

                        HttpEntity<EnergyUsageDto> request = new HttpEntity<>(dto, headers);
                        restTemplate.postForEntity(ingestionEndpoint, request, EnergyUsageDto.class);
                        log.info("Sent mock data: " + dto.toString());
                    } catch (Exception e) {
                        log.error("Error while sending request to ingestion service, {}", e.getMessage());
                    }
                }

            });
        }
    }

    @PreDestroy
    public void shutdown() {
        executorService.shutdown();
        log.info("ParallelDataSimulator shutdown...");
    }
}
