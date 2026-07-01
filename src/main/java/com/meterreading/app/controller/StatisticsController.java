package com.meterreading.app.controller;

import com.meterreading.app.dto.response.MeterStatisticsResponse;
import com.meterreading.app.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping
    public List<MeterStatisticsResponse> getAllStatistics() {
        return statisticsService.getStatisticsForAllMeters();
    }

    @GetMapping("/meters/{meterId}")
    public MeterStatisticsResponse getMeterStatistics(@PathVariable UUID meterId) {
        return statisticsService.getStatisticsByMeterId(meterId);
    }
}
