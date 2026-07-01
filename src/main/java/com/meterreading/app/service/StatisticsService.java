package com.meterreading.app.service;

import com.meterreading.app.dto.response.MeterStatisticsResponse;
import com.meterreading.app.dto.response.MeterStatisticsResponse.MonthlyStat;
import com.meterreading.app.entity.Meter;
import com.meterreading.app.entity.Reading;
import com.meterreading.app.exception.MeterNotFoundException;
import com.meterreading.app.repository.MeterRepository;
import com.meterreading.app.repository.ReadingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsService {

    private final MeterRepository meterRepository;
    private final ReadingRepository readingRepository;

    /**
     * Получить статистику по всем счетчикам.
     */
    public List<MeterStatisticsResponse> getStatisticsForAllMeters() {
        List<Meter> meters = meterRepository.findAll();
        return meters.stream()
                .map(this::buildStatistics)
                .collect(Collectors.toList());
    }

    /**
     * Получить статистику по конкретному счетчику.
     */
    public MeterStatisticsResponse getStatisticsByMeterId(UUID meterId) {
        Meter meter = meterRepository.findById(meterId)
                .orElseThrow(() -> new MeterNotFoundException(meterId));
        return buildStatistics(meter);
    }

    private MeterStatisticsResponse buildStatistics(Meter meter) {
        List<Reading> readings = readingRepository
                .findByMeterIdOrderByReadingDateAsc(meter.getId());

        BigDecimal totalConsumption = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        List<MonthlyStat> monthlyStats = new ArrayList<>();

        Reading previousReading = null;

        for (Reading reading : readings) {
            if (previousReading != null) {
                BigDecimal consumption = reading.getValue()
                        .subtract(previousReading.getValue());
                BigDecimal cost = consumption.multiply(meter.getTariff());

                totalConsumption = totalConsumption.add(consumption);
                totalCost = totalCost.add(cost);

                monthlyStats.add(MonthlyStat.builder()
                        .year(reading.getReadingDate().getYear())
                        .month(reading.getReadingDate().getMonthValue())
                        .consumption(consumption)
                        .cost(cost)
                        .build());
            }
            previousReading = reading;
        }

        return MeterStatisticsResponse.builder()
                .meterName(meter.getName())
                .meterType(meter.getType())
                .totalConsumption(totalConsumption)
                .totalCost(totalCost)
                .monthlyStats(monthlyStats)
                .build();
    }
}