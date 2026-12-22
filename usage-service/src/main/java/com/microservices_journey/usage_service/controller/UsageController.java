package com.microservices_journey.usage_service.controller;

import com.microservices_journey.usage_service.dto.UsageDto;
import com.microservices_journey.usage_service.service.UsageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usage")
public class UsageController {
    private final UsageService usageService;

    public UsageController(UsageService usageService) {
        this.usageService = usageService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UsageDto> getUsage(@PathVariable Long userId, @RequestParam(defaultValue = "3") int days) {
        final UsageDto usageDto = usageService.getXDaysUsageForUser(userId, days);
    }
}

