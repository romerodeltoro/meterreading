package com.meterreading.app.service;

import com.meterreading.app.dto.request.ReadingCreateRequest;
import com.meterreading.app.dto.response.ReadingResponse;
import com.meterreading.app.entity.Meter;
import com.meterreading.app.entity.Reading;
import com.meterreading.app.entity.TariffHistory;
import com.meterreading.app.entity.enums.MeterType;
import com.meterreading.app.exception.InvalidReadingException;
import com.meterreading.app.exception.MeterNotFoundException;
import com.meterreading.app.repository.MeterRepository;
import com.meterreading.app.repository.ReadingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReadingService {

    private final ReadingRepository readingRepository;
    private final MeterRepository meterRepository;
    private final TariffService tariffService;

    public List<ReadingResponse> getReadingHistory(UUID meterId) {
        Meter meter = findMeterById(meterId);
        List<Reading> readings = readingRepository
                .findByMeterIdOrderByReadingDateDesc(meterId);

        List<ReadingResponse> responses = new ArrayList<>();
        BigDecimal previousValue = null;

        for (Reading reading : readings) {
            ReadingResponse response = toResponse(reading, previousValue);
            responses.add(response);
            previousValue = reading.getValue();
        }

        return responses;
    }

    @Transactional
    public ReadingResponse addReading(UUID meterId, ReadingCreateRequest request) {
        Meter meter = findMeterById(meterId);

        // Проверяем, есть ли уже показание на эту дату
        Optional<Reading> existingReading = readingRepository
                .findByMeterIdAndReadingDate(meterId, request.getReadingDate());

        // Предыдущее показание (до этой даты)
        Optional<Reading> previousReading = readingRepository
                .findPreviousReading(meterId, request.getReadingDate());

        // Валидация с предыдущим показанием
        if (previousReading.isPresent()
                && request.getValue().compareTo(previousReading.get().getValue()) < 0) {
            throw new InvalidReadingException(
                    "Текущее показание (" + request.getValue()
                            + ") не может быть меньше предыдущего ("
                            + previousReading.get().getValue() + ")");
        }

        BigDecimal previousValue = previousReading
                .map(Reading::getValue)
                .orElse(request.getValue());
        BigDecimal consumption = request.getValue().subtract(previousValue);

        // Выбираем тариф
        TariffHistory selectedTariff;
        if (request.getTariffId() != null) {
            selectedTariff = tariffService.getTariffById(request.getTariffId());
        } else {
            selectedTariff = tariffService.getDefaultTariff(meterId).orElse(null);
        }

        boolean isWaterMeter = meter.getType() == MeterType.COLD_WATER
                || meter.getType() == MeterType.HOT_WATER;

        BigDecimal[] result = tariffService.calculateCost(selectedTariff, consumption, isWaterMeter);
        BigDecimal appliedTariff = result[0];
        BigDecimal cost = result[1];

        Reading reading;

        if (existingReading.isPresent()) {
            // Обновляем существующее показание
            reading = existingReading.get();
            reading.setValue(request.getValue());
            reading.setConsumption(consumption);
            reading.setTariff(appliedTariff);
            reading.setCost(cost);
            reading.setTariffHistory(selectedTariff);

            log.info("Updating reading: meter={}, date={}, value={}, consumption={}, tariff={}, cost={}",
                    meter.getId(), request.getReadingDate(), request.getValue(),
                    consumption, appliedTariff, cost);
        } else {
            // Создаём новое показание
            reading = Reading.builder()
                    .meter(meter)
                    .value(request.getValue())
                    .readingDate(request.getReadingDate())
                    .consumption(consumption)
                    .tariff(appliedTariff)
                    .cost(cost)
                    .tariffHistory(selectedTariff)
                    .build();

            log.info("Creating reading: meter={}, date={}, value={}, consumption={}, tariff={}, cost={}",
                    meter.getId(), request.getReadingDate(), request.getValue(),
                    consumption, appliedTariff, cost);
        }

        reading = readingRepository.save(reading);

        // Пересчитываем все последующие показания
        recalculateSubsequentReadings(meterId, request.getReadingDate());

        return toResponse(reading, previousValue);
    }

    /**
     * Пересчитывает потребление и стоимость для всех показаний после указанной даты.
     */
    private void recalculateSubsequentReadings(UUID meterId, LocalDate afterDate) {
        Meter meter = findMeterById(meterId);
        boolean isWaterMeter = meter.getType() == MeterType.COLD_WATER
                || meter.getType() == MeterType.HOT_WATER;

        List<Reading> subsequentReadings = readingRepository
                .findByMeterIdAndReadingDateAfterOrderByReadingDateAsc(meterId, afterDate);

        Reading previous = readingRepository
                .findByMeterIdAndReadingDate(meterId, afterDate)
                .orElse(null);

        for (Reading reading : subsequentReadings) {
            if (previous != null) {
                BigDecimal consumption = reading.getValue().subtract(previous.getValue());

                // Используем тариф, привязанный к этому показанию, или дефолтный
                TariffHistory tariff = reading.getTariffHistory();
                if (tariff == null) {
                    tariff = tariffService.getDefaultTariff(meterId).orElse(null);
                }

                BigDecimal[] result = tariffService.calculateCost(tariff, consumption, isWaterMeter);
                reading.setConsumption(consumption);
                reading.setTariff(result[0]);
                reading.setCost(result[1]);
                readingRepository.save(reading);
            }
            previous = reading;
        }
    }

    private ReadingResponse toResponse(Reading reading, BigDecimal previousValue) {
        return ReadingResponse.builder()
                .id(reading.getId())
                .readingDate(reading.getReadingDate())
                .currentValue(reading.getValue())
                .previousValue(previousValue)
                .consumption(reading.getConsumption())
                .tariff(reading.getTariff())
                .cost(reading.getCost())
                .build();
    }

    private Meter findMeterById(UUID id) {
        return meterRepository.findById(id)
                .orElseThrow(() -> new MeterNotFoundException(id));
    }
}