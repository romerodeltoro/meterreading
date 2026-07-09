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

    public List<MeterStatisticsResponse> getStatisticsForAllMeters() {
        List<Meter> meters = meterRepository.findAll();
        return meters.stream()
                .map(this::buildStatistics)
                .collect(Collectors.toList());
    }

    public MeterStatisticsResponse getStatisticsByMeterId(UUID meterId) {
        Meter meter = meterRepository.findById(meterId)
                .orElseThrow(() -> new MeterNotFoundException(meterId));
        return buildStatistics(meter);
    }

    private MeterStatisticsResponse buildStatistics(Meter meter) {
        List<Reading> readings = readingRepository
                .findByMeterIdOrderByReadingDateDesc(meter.getId());

        BigDecimal totalConsumption = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        List<MonthlyStat> monthlyStats = new ArrayList<>();

        for (Reading reading : readings) {
            if (reading.getConsumption() != null) {
                totalConsumption = totalConsumption.add(reading.getConsumption());

                if (reading.getCost() != null) {
                    totalCost = totalCost.add(reading.getCost());
                }

                monthlyStats.add(MonthlyStat.builder()
                        .year(reading.getReadingDate().getYear())
                        .month(reading.getReadingDate().getMonthValue())
                        .consumption(reading.getConsumption())
                        .cost(reading.getCost() != null ? reading.getCost() : BigDecimal.ZERO)
                        .build());
            }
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