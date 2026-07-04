package com.meterreading.app.service;

import com.meterreading.app.dto.request.ReadingCreateRequest;
import com.meterreading.app.dto.response.ReadingResponse;
import com.meterreading.app.entity.Meter;
import com.meterreading.app.entity.Reading;
import com.meterreading.app.entity.TariffHistory;
import com.meterreading.app.exception.InvalidReadingException;
import com.meterreading.app.exception.MeterNotFoundException;
import com.meterreading.app.repository.MeterRepository;
import com.meterreading.app.repository.ReadingRepository;
import com.meterreading.app.repository.TariffHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReadingService {

    private final ReadingRepository readingRepository;
    private final MeterRepository meterRepository;
    private final TariffHistoryRepository tariffHistoryRepository;

    public List<ReadingResponse> getReadingHistory(UUID meterId) {
        Meter meter = findMeterById(meterId);
        List<Reading> readings = readingRepository
                .findByMeterIdOrderByReadingDateAsc(meterId);

        List<ReadingResponse> responses = new ArrayList<>();
        BigDecimal previousValue = null;

        for (Reading reading : readings) {
            BigDecimal consumption = previousValue == null
                    ? BigDecimal.ZERO
                    : reading.getValue().subtract(previousValue);

            // Получаем тариф, актуальный на дату показания
            BigDecimal tariff = tariffHistoryRepository
                    .findActiveTariff(meterId, reading.getReadingDate())
                    .map(TariffHistory::getTariff)
                    .orElse(BigDecimal.ZERO);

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

    @Transactional
    public ReadingResponse addReading(UUID meterId, ReadingCreateRequest request) {
        Meter meter = findMeterById(meterId);

        Optional<Reading> previousReading = readingRepository
                .findPreviousReading(meterId, request.getReadingDate());

        if (previousReading.isPresent()
                && request.getValue().compareTo(previousReading.get().getValue()) < 0) {
            throw new InvalidReadingException(
                    "Текущее показание (" + request.getValue()
                            + ") не может быть меньше предыдущего ("
                            + previousReading.get().getValue() + ")");
        }

        Reading reading = Reading.builder()
                .meter(meter)
                .value(request.getValue())
                .readingDate(request.getReadingDate())
                .build();

        reading = readingRepository.save(reading);

        BigDecimal previousValue = previousReading
                .map(Reading::getValue)
                .orElse(request.getValue());

        BigDecimal tariff = tariffHistoryRepository
                .findActiveTariff(meterId, request.getReadingDate())
                .map(TariffHistory::getTariff)
                .orElse(BigDecimal.ZERO);

        BigDecimal consumption = request.getValue().subtract(previousValue);
        BigDecimal cost = consumption.multiply(tariff);

        return ReadingResponse.builder()
                .id(reading.getId())
                .readingDate(reading.getReadingDate())
                .currentValue(request.getValue())
                .previousValue(previousValue)
                .consumption(consumption)
                .tariff(tariff)
                .cost(cost)
                .build();
    }

    private Meter findMeterById(UUID id) {
        return meterRepository.findById(id)
                .orElseThrow(() -> new MeterNotFoundException(id));
    }
}