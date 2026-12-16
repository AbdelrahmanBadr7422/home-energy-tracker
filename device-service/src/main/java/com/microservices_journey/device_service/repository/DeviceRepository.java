package com.microservices_journey.device_service.repository;

import com.microservices_journey.device_service.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceRepository extends JpaRepository<Device, Long> {
}
