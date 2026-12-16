package com.microservices_journey.device_service;

import com.microservices_journey.device_service.entity.Device;
import com.microservices_journey.device_service.model.DeviceType;
import com.microservices_journey.device_service.repository.DeviceRepository;
import com.microservices_journey.device_service.service.DeviceService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@Slf4j
@SpringBootTest
class DeviceServiceApplicationTests {

    public static final int NUMBER_OF_DEVICES = 200;

    @Autowired
    private DeviceRepository deviceRepository;


    @Test
    void contextLoads() {
    }

    @Disabled
    @Test
    void createDevice() {
        for (int i = 1; i < NUMBER_OF_DEVICES; i++) {
            var device = Device.builder().name("Device").type(DeviceType.values()[i % DeviceType.values().length]).location("Location" + ((i % 3) + 1)).userId((long) i % 10 + 1).build();
            deviceRepository.save(device);
        }
        log.info("Device Repository has been populated: {}", deviceRepository.findAll());
    }
}
