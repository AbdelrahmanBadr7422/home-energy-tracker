package com.microservices_journey.kafka.event;

import lombok.Builder;

@Builder
public record AlertingEvent(
        Long userId,
        String message,
        String email,
        Double energyConsumed,
        Double threshold
) {
}
