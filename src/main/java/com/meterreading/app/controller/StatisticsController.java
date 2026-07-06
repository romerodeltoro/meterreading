package com.meterreading.app.controller;

import com.meterreading.app.dto.response.MeterStatisticsResponse;
import com.meterreading.app.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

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

    @GetMapping("/meters/{meterId}/chart")
    @ResponseBody
    public List<Map<String, Object>> getChartData(@PathVariable UUID meterId) {
        var stats = statisticsService.getStatisticsByMeterId(meterId);
        return stats.getMonthlyStats().stream()
                .map(ms -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("month", ms.getYear() + "-" + String.format("%02d", ms.getMonth()));
                    map.put("consumption", ms.getConsumption());
                    map.put("cost", ms.getCost());
                    return map;
                })
                .collect(Collectors.toList());
    }
}
