package com.microservices_journey.alert_service.service;

import com.microservices_journey.kafka.event.AlertingEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AlertService {

    @KafkaListener(topics = "energy-alerts", groupId = "energy-alerts")
    public void energyUsageAlertEvent(AlertingEvent alertingEvent) {
        log.info("Received Alert Event: ${}", alertingEvent);


    }
}
