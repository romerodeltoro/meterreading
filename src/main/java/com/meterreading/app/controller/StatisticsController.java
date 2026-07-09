package com.meterreading.app.controller;

import com.meterreading.app.dto.response.MeterStatisticsResponse;
import com.meterreading.app.entity.enums.MeterType;
import com.meterreading.app.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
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
    public Map<String, Object> getChartData(@PathVariable UUID meterId) {
        var stats = statisticsService.getStatisticsByMeterId(meterId);

        Map<Integer, Map<Integer, BigDecimal>> dataByYear = new LinkedHashMap<>();
        for (var ms : stats.getMonthlyStats()) {
            dataByYear
                    .computeIfAbsent(ms.getYear(), k -> new LinkedHashMap<>())
                    .put(ms.getMonth(), ms.getConsumption());
        }

        List<String> months = List.of("Янв", "Фев", "Мар", "Апр", "Май", "Июн",
                "Июл", "Авг", "Сен", "Окт", "Ноя", "Дек");

        List<Map<String, Object>> series = new ArrayList<>();
        String[] colors = {"#3874ff", "#00d27a", "#f5803e", "#e63757", "#6c5ce7"};
        int colorIndex = 0;

        for (var entry : dataByYear.entrySet()) {
            // Находим первый и последний месяц с данными
            int firstMonth = 13;
            int lastMonth = 0;
            for (int m = 1; m <= 12; m++) {
                if (entry.getValue().containsKey(m)) {
                    if (m < firstMonth) firstMonth = m;
                    if (m > lastMonth) lastMonth = m;
                }
            }

            List<BigDecimal> yearData = new ArrayList<>();
            for (int m = 1; m <= 12; m++) {
                if (m >= firstMonth && m <= lastMonth) {
                    yearData.add(entry.getValue().get(m));  // null если нет данных
                } else {
                    yearData.add(null);
                }
            }

            Map<String, Object> serie = new LinkedHashMap<>();
            serie.put("name", String.valueOf(entry.getKey()));
            serie.put("data", yearData);
            serie.put("color", colors[colorIndex % colors.length]);
            series.add(serie);
            colorIndex++;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("months", months);
        result.put("series", series);
        result.put("unit", stats.getMeterType() == MeterType.ELECTRICITY ? "кВт·ч" : "м³");

        return result;
    }
}
