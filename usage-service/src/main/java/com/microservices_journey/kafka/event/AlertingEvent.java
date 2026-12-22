package com.microservices_journey.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class AlertingEvent {
    private Long userId;
    private String message;
    private String email;
    private Double energyConsumed;
    private Double threshold;
}
