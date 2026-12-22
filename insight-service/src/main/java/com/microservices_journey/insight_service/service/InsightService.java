package com.microservices_journey.insight_service.service;

import com.microservices_journey.insight_service.InsightDto.InsightDto;
import com.microservices_journey.insight_service.InsightDto.UsageDto;
import com.microservices_journey.insight_service.client.UsageClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class InsightService {

    private final UsageClient usageClient;

    public InsightService(UsageClient usageClient) {
        this.usageClient = usageClient;
    }

    public InsightDto getSavingTips(Long userId) {

    }

    public InsightDto getOverview(Long userId) {
        final UsageDto usageData = usageClient.getXDaysUsageForUser(userId, 3);

    }
}
