package com.meterreading.app.service;

import com.meterreading.app.entity.Meter;
import com.meterreading.app.entity.Reading;
import com.meterreading.app.entity.TariffHistory;
import com.meterreading.app.entity.enums.MeterType;
import com.meterreading.app.repository.MeterRepository;
import com.meterreading.app.repository.ReadingRepository;
import com.meterreading.app.repository.TariffHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TariffService {

    private final TariffHistoryRepository tariffHistoryRepository;
    private final ReadingRepository readingRepository;
    private final MeterRepository meterRepository;

    public List<TariffHistory> getTariffs(UUID meterId) {
        return tariffHistoryRepository.findByMeterIdOrderByStartDateDesc(meterId);
    }

    public Optional<TariffHistory> getDefaultTariff(UUID meterId) {
        return tariffHistoryRepository.findByMeterIdAndIsDefaultTrue(meterId);
    }

    public TariffHistory getTariffById(UUID tariffId) {
        return tariffHistoryRepository.findById(tariffId)
                .orElseThrow(() -> new RuntimeException("Tariff not found: " + tariffId));
    }

    public List<TariffHistory> getAvailableTariffs(UUID meterId, LocalDate date) {
        List<TariffHistory> tariffs = tariffHistoryRepository.findActiveTariffs(meterId, date);
        if (tariffs.isEmpty()) {
            tariffs = tariffHistoryRepository.findByMeterIdOrderByStartDateDesc(meterId);
        }
        return tariffs;
    }

    @Transactional
    public TariffHistory createTariff(UUID meterId, BigDecimal tariff,
                                      BigDecimal waterDisposalTariff,
                                      LocalDate startDate, boolean isDefault) {
        if (isDefault) {
            tariffHistoryRepository.resetDefaultTariffs(meterId);
        }

        TariffHistory th = TariffHistory.builder()
                .meter(Meter.builder().id(meterId).build())
                .tariff(tariff)
                .waterDisposalTariff(waterDisposalTariff)
                .startDate(startDate)
                .isDefault(isDefault)
                .build();

        return tariffHistoryRepository.save(th);
    }

    @Transactional
    public void setDefaultTariff(UUID meterId, UUID tariffId) {
        tariffHistoryRepository.resetDefaultTariffs(meterId);
        TariffHistory tariff = getTariffById(tariffId);
        tariff.setIsDefault(true);
        tariffHistoryRepository.save(tariff);
    }

    @Transactional
    public void deleteTariff(UUID tariffId) {
        tariffHistoryRepository.deleteById(tariffId);
    }

    public BigDecimal[] calculateCost(TariffHistory tariff, BigDecimal consumption, boolean isWaterMeter) {
        BigDecimal appliedTariff;
        BigDecimal cost;

        log.info("calculateCost: tariff={}, consumption={}, isWaterMeter={}",
                tariff != null ? "id=" + tariff.getId() + ", tariff=" + tariff.getTariff() + ", wd=" + tariff.getWaterDisposalTariff() : "NULL",
                consumption, isWaterMeter);

        if (tariff != null && tariff.getTariff() != null) {
            if (isWaterMeter) {
                BigDecimal wd = tariff.getWaterDisposalTariff() != null
                        ? tariff.getWaterDisposalTariff()
                        : BigDecimal.ZERO;
                appliedTariff = tariff.getTariff().add(wd);
            } else {
                appliedTariff = tariff.getTariff();
            }
            cost = consumption.multiply(appliedTariff);

            log.info("calculateCost result: appliedTariff={}, cost={}", appliedTariff, cost);
        } else {
            log.warn("calculateCost: tariff is null or has no value, returning ZERO");
            appliedTariff = BigDecimal.ZERO;
            cost = BigDecimal.ZERO;
        }

        return new BigDecimal[]{appliedTariff, cost};
    }

    @Transactional
    public void recalculateReadingsForMeter(UUID meterId) {
        Meter meter = meterRepository.findById(meterId).orElseThrow();
        boolean isWaterMeter = meter.getType() == MeterType.COLD_WATER
                || meter.getType() == MeterType.HOT_WATER;

        List<Reading> readings = readingRepository
                .findByMeterIdOrderByReadingDateAsc(meterId);

        BigDecimal previousValue = null;

        for (Reading reading : readings) {
            BigDecimal consumption = previousValue == null
                    ? BigDecimal.ZERO
                    : reading.getValue().subtract(previousValue);

            TariffHistory tariff = getActiveTariffForDate(meterId, reading.getReadingDate());
            BigDecimal[] result = calculateCost(tariff, consumption, isWaterMeter);

            reading.setConsumption(consumption);
            reading.setTariff(result[0]);
            reading.setCost(result[1]);
            readingRepository.save(reading);

            previousValue = reading.getValue();
        }
    }

    public TariffHistory getActiveTariffForDate(UUID meterId, LocalDate date) {
        List<TariffHistory> tariffs = tariffHistoryRepository
                .findByMeterIdOrderByStartDateAsc(meterId);

        TariffHistory active = null;
        for (TariffHistory t : tariffs) {
            if (!t.getStartDate().isAfter(date)) {
                active = t;
            } else {
                break;
            }
        }
        return active;
    }
}