package com.microservices_journey.device_service.dto;

import com.microservices_journey.device_service.model.DeviceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class DeviceDto {
    private Long id;
    private String name;
    private DeviceType deviceType;
    private String location;
    private Long userId;
}
