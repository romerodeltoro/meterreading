package com.meterreading.app.service;

import com.meterreading.app.dto.request.MeterCreateRequest;
import com.meterreading.app.dto.request.MeterUpdateRequest;
import com.meterreading.app.dto.response.MeterResponse;
import com.meterreading.app.entity.Meter;
import com.meterreading.app.entity.TariffHistory;
import com.meterreading.app.exception.MeterNotFoundException;
import com.meterreading.app.mapper.MeterMapper;
import com.meterreading.app.repository.MeterRepository;
import com.meterreading.app.repository.TariffHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MeterService {

    private final MeterRepository meterRepository;
    private final TariffHistoryRepository tariffHistoryRepository;
    private final MeterMapper meterMapper;

    public List<MeterResponse> getAllMeters() {
        return meterRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(meter -> {
                    var tariff = tariffHistoryRepository
                            .findActiveTariff(meter.getId(), LocalDate.now())
                            .map(TariffHistory::getTariff)
                            .orElse(null);
                    return meterMapper.toResponse(meter, tariff);
                })
                .collect(Collectors.toList());
    }

    public MeterResponse getMeterById(UUID id) {
        Meter meter = findMeterById(id);
        var tariff = tariffHistoryRepository
                .findActiveTariff(id, LocalDate.now())
                .map(TariffHistory::getTariff)
                .orElse(null);
        return meterMapper.toResponse(meter, tariff);
    }

    @Transactional
    public MeterResponse createMeter(MeterCreateRequest request) {
        Meter meter = meterMapper.toEntity(request);
        meter = meterRepository.save(meter);

        // Создаём первую запись в истории тарифов
        TariffHistory tariffHistory = TariffHistory.builder()
                .meter(meter)
                .tariff(request.getInitialTariff())
                .startDate(LocalDate.now())
                .build();
        tariffHistoryRepository.save(tariffHistory);

        return meterMapper.toResponse(meter, request.getInitialTariff());
    }

    @Transactional
    public MeterResponse updateMeter(UUID id, MeterUpdateRequest request) {
        Meter meter = findMeterById(id);
        meterMapper.updateEntity(meter, request);
        meter = meterRepository.save(meter);

        // Если передан новый тариф — создаём запись в истории
        BigDecimal currentTariff = null;
        if (request.getNewTariff() != null) {
            TariffHistory tariffHistory = TariffHistory.builder()
                    .meter(meter)
                    .tariff(request.getNewTariff())
                    .startDate(LocalDate.now())
                    .build();
            tariffHistoryRepository.save(tariffHistory);
            currentTariff = request.getNewTariff();
        } else {
            currentTariff = tariffHistoryRepository
                    .findActiveTariff(id, LocalDate.now())
                    .map(TariffHistory::getTariff)
                    .orElse(null);
        }

        return meterMapper.toResponse(meter, currentTariff);
    }

    @Transactional
    public void deleteMeter(UUID id) {
        Meter meter = findMeterById(id);
        meterRepository.delete(meter);
    }

    public Meter findMeterById(UUID id) {
        return meterRepository.findById(id)
                .orElseThrow(() -> new MeterNotFoundException(id));
    }
}