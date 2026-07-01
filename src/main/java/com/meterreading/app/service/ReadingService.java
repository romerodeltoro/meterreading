// ReadingService.java (ключевой метод)
package com.meterreading.app.service;

import com.meterreading.app.dto.request.ReadingCreateRequest;
import com.meterreading.app.dto.response.ReadingResponse;
import com.meterreading.app.entity.Meter;
import com.meterreading.app.entity.Reading;
import com.meterreading.app.exception.InvalidReadingException;
import com.meterreading.app.exception.MeterNotFoundException;
import com.meterreading.app.repository.MeterRepository;
import com.meterreading.app.repository.ReadingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReadingService {

    private final ReadingRepository readingRepository;
    private final MeterRepository meterRepository;

    /**
     * Получить историю показаний с вычислением разницы и стоимости.
     */
    public List<ReadingResponse> getReadingHistory(UUID meterId) {
        Meter meter = meterRepository.findById(meterId)
                .orElseThrow(() -> new MeterNotFoundException(meterId));

        List<Reading> readings = readingRepository
                .findByMeterIdOrderByReadingDateAsc(meterId);

        return buildReadingResponses(readings, meter.getTariff());
    }

    /**
     * Добавить новое показание с валидацией.
     */
    @Transactional
    public ReadingResponse addReading(UUID meterId, ReadingCreateRequest request) {
        Meter meter = meterRepository.findById(meterId)
                .orElseThrow(() -> new MeterNotFoundException(meterId));

        // Получаем предыдущее показание
        Optional<Reading> previousReading = readingRepository
                .findPreviousReading(meterId, request.getReadingDate());

        // Валидация: текущее показание не должно быть меньше предыдущего
        if (previousReading.isPresent() &&
                request.getValue().compareTo(previousReading.get().getValue()) < 0) {
            throw new InvalidReadingException(
                    "Текущее показание (" + request.getValue() +
                            ") не может быть меньше предыдущего (" +
                            previousReading.get().getValue() + ")"
            );
        }

        // Создаем запись
        Reading reading = Reading.builder()
                .meter(meter)
                .value(request.getValue())
                .readingDate(request.getReadingDate())
                .build();

        reading = readingRepository.save(reading);

        // Вычисляем ответ
        BigDecimal previousValue = previousReading
                .map(Reading::getValue)
                .orElse(request.getValue()); // Если первое показание, разница = 0

        BigDecimal consumption = request.getValue().subtract(previousValue);
        BigDecimal cost = consumption.multiply(meter.getTariff());

        return ReadingResponse.builder()
                .id(reading.getId())
                .readingDate(reading.getReadingDate())
                .currentValue(request.getValue())
                .previousValue(previousValue)
                .consumption(consumption)
                .tariff(meter.getTariff())
                .cost(cost)
                .build();
    }

    private List<ReadingResponse> buildReadingResponses(
            List<Reading> readings, BigDecimal tariff) {

        List<ReadingResponse> responses = new ArrayList<>();
        BigDecimal previousValue = null;

        for (Reading reading : readings) {
            BigDecimal consumption = previousValue == null ?
                    BigDecimal.ZERO :
                    reading.getValue().subtract(previousValue);

            responses.add(ReadingResponse.builder()
                    .id(reading.getId())
                    .readingDate(reading.getReadingDate())
                    .currentValue(reading.getValue())
                    .previousValue(previousValue)
                    .consumption(consumption)
                    .tariff(tariff)
                    .cost(consumption.multiply(tariff))
                    .build());

            previousValue = reading.getValue();
        }

        return responses;
    }
}