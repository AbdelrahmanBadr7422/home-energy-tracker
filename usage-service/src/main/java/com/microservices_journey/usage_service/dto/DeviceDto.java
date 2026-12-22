package com.microservices_journey.usage_service.dto;

import lombok.Builder;

@Builder
public record DeviceDto(Long id,
                        String name,
                        String deviceType,
                        String location,
                        Long userId) {
}
