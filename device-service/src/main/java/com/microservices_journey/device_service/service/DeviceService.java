package com.microservices_journey.device_service.service;

import com.microservices_journey.device_service.dto.CreateDeviceDto;
import com.microservices_journey.device_service.dto.DeviceDto;
import com.microservices_journey.device_service.entity.Device;
import com.microservices_journey.device_service.exception.DeviceNotFoundException;
import com.microservices_journey.device_service.repository.DeviceRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class DeviceService {
    private final DeviceRepository deviceRepository;

    public DeviceDto getDeviceById(Long id) {
        Device device = deviceRepository.findById(id).orElseThrow(() -> new DeviceNotFoundException("Device not found with id " + id));
        return this.mapToDto(device);
    }

    public List<DeviceDto> getAllDevicesByUserId(Long userId) {
        List<Device> devices = deviceRepository.findAllByUserId(userId);
        return devices.stream()
                .map(this::mapToDto)
                .toList();
    }

    public DeviceDto createDevice(CreateDeviceDto inputDevice) {
        Device device = new Device();
        device.setName(inputDevice.getName());
        device.setType(inputDevice.getDeviceType());
        device.setLocation(inputDevice.getLocation());
        device.setUserId(inputDevice.getUserId());

        Device savedDevice = deviceRepository.save(device);
        return this.mapToDto(savedDevice);

    }


    public DeviceDto updateDevice(DeviceDto deviceDto) {
        Long id = deviceDto.getId();
        Device existingDevice = deviceRepository.findById(id).orElseThrow(() -> new DeviceNotFoundException("Device not found with id " + id));
        existingDevice.setName(deviceDto.getName());
        existingDevice.setType(deviceDto.getDeviceType());
        existingDevice.setLocation(deviceDto.getLocation());
        existingDevice.setUserId(deviceDto.getUserId());

        final Device updatedDevice = deviceRepository.save(existingDevice);
        return this.mapToDto(updatedDevice);
    }

    public void deleteDevice(Long id) {
        if (!deviceRepository.existsById(id)) {
            throw new DeviceNotFoundException("Device not found with id " + id);
        }
        deviceRepository.deleteById(id);
    }

    public DeviceDto mapToDto(Device device) {
        DeviceDto deviceDto = new DeviceDto();
        deviceDto.setId(device.getId());
        deviceDto.setName(device.getName());
        deviceDto.setDeviceType(device.getType());
        deviceDto.setLocation(device.getLocation());
        deviceDto.setUserId(device.getUserId());
        return deviceDto;
    }
}
