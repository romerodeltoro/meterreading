package com.meterreading.app.service;

import com.meterreading.app.dto.request.MeterCreateRequest;
import com.meterreading.app.dto.request.MeterUpdateRequest;
import com.meterreading.app.dto.response.MeterResponse;
import com.meterreading.app.entity.Meter;
import com.meterreading.app.entity.TariffHistory;
import com.meterreading.app.entity.MeterType;
import com.meterreading.app.exception.MeterNotFoundException;
import com.meterreading.app.repository.MeterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MeterService {

    private final MeterRepository meterRepository;
    private final TariffService tariffService;

    public List<MeterResponse> getAllMeters() {
        return meterRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(meter -> {
                    var tariff = tariffService.getDefaultTariff(meter.getId());
                    return toResponse(meter, tariff.orElse(null));
                })
                .collect(Collectors.toList());
    }

    public MeterResponse getMeterById(UUID id) {
        Meter meter = findMeterById(id);
        var tariff = tariffService.getDefaultTariff(id);
        return toResponse(meter, tariff.orElse(null));
    }

    @Transactional
    public MeterResponse createMeter(MeterCreateRequest request) {
        Meter meter = Meter.builder()
                .type(request.getType())
                .name(request.getName())
                .serialNumber(request.getSerialNumber())
                .build();
        meter = meterRepository.save(meter);

        // Создаём первый тариф, он же дефолтный
        TariffHistory tariff = tariffService.createTariff(
                meter.getId(),
                request.getInitialTariff(),
                isWaterMeter(meter) ? request.getInitialWaterDisposalTariff() : null,
                LocalDate.now(),
                true
        );

        log.info("Created meter: id={}, tariff={}, waterDisposal={}",
                meter.getId(), tariff.getTariff(), tariff.getWaterDisposalTariff());

        return toResponse(meter, tariff);
    }

    @Transactional
    public MeterResponse updateMeter(UUID id, MeterUpdateRequest request) {
        Meter meter = findMeterById(id);

        if (request.getName() != null) {
            meter.setName(request.getName());
        }
        if (request.getSerialNumber() != null) {
            meter.setSerialNumber(request.getSerialNumber());
        }
        meter = meterRepository.save(meter);

        if (request.getNewTariff() != null) {
            TariffHistory tariff = tariffService.createTariff(
                    meter.getId(),
                    request.getNewTariff(),
                    isWaterMeter(meter) ? request.getNewWaterDisposalTariff() : null,
                    LocalDate.now(),
                    true
            );
            return toResponse(meter, tariff);
        }

        var currentTariff = tariffService.getDefaultTariff(id);
        return toResponse(meter, currentTariff.orElse(null));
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

    private boolean isWaterMeter(Meter meter) {
        return meter.getType() == MeterType.COLD_WATER || meter.getType() == MeterType.HOT_WATER;
    }

    private MeterResponse toResponse(Meter meter, TariffHistory tariff) {
        return MeterResponse.builder()
                .id(meter.getId())
                .type(meter.getType())
                .name(meter.getName())
                .serialNumber(meter.getSerialNumber())
                .currentTariff(tariff != null ? tariff.getTariff() : null)
                .currentWaterDisposalTariff(tariff != null ? tariff.getWaterDisposalTariff() : null)
                .build();
    }
}