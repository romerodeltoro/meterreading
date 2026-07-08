package com.meterreading.app.service;

import com.meterreading.app.dto.request.MeterCreateRequest;
import com.meterreading.app.dto.request.MeterUpdateRequest;
import com.meterreading.app.dto.response.MeterResponse;
import com.meterreading.app.entity.Meter;
import com.meterreading.app.entity.Reading;
import com.meterreading.app.entity.TariffHistory;
import com.meterreading.app.entity.User;
import com.meterreading.app.entity.enums.MeterType;
import com.meterreading.app.exception.MeterNotFoundException;
import com.meterreading.app.repository.MeterRepository;
import com.meterreading.app.repository.ReadingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
    private final ReadingRepository readingRepository;
    private final TariffService tariffService;

    public List<MeterResponse> getAllMeters(UUID userId) {
        return meterRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(meter -> {
                    var tariff = tariffService.getDefaultTariff(meter.getId());
                    var lastReading = readingRepository
                            .findTopByMeterIdOrderByReadingDateDesc(meter.getId())
                            .map(Reading::getValue)
                            .orElse(null);
                    return toResponse(meter, tariff.orElse(null), lastReading);
                })
                .collect(Collectors.toList());
    }

    public MeterResponse getMeterById(UUID id, UUID userId) {
        Meter meter = findMeterByIdAndCheckAccess(id, userId);
        var tariff = tariffService.getDefaultTariff(id);
        var lastReading = readingRepository
                .findTopByMeterIdOrderByReadingDateDesc(id)
                .map(Reading::getValue)
                .orElse(null);
        return toResponse(meter, tariff.orElse(null), lastReading);
    }

    @Transactional
    public MeterResponse createMeter(MeterCreateRequest request, User user) {
        Meter meter = Meter.builder()
                .user(user)
                .type(request.getType())
                .name(request.getName())
                .serialNumber(request.getSerialNumber())
                .build();
        meter = meterRepository.save(meter);

        TariffHistory tariff = tariffService.createTariff(
                meter.getId(),
                request.getInitialTariff(),
                isWaterMeter(meter) ? request.getInitialWaterDisposalTariff() : null,
                LocalDate.now(),
                true
        );

        log.info("Created meter: id={}, userId={}, tariff={}, waterDisposal={}",
                meter.getId(), user.getId(), tariff.getTariff(), tariff.getWaterDisposalTariff());

        return toResponse(meter, tariff, null);
    }

    @Transactional
    public MeterResponse updateMeter(UUID id, MeterUpdateRequest request, UUID userId) {
        Meter meter = findMeterByIdAndCheckAccess(id, userId);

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
            var lastReading = readingRepository
                    .findTopByMeterIdOrderByReadingDateDesc(id)
                    .map(Reading::getValue)
                    .orElse(null);
            return toResponse(meter, tariff, lastReading);
        }

        var currentTariff = tariffService.getDefaultTariff(id);
        var lastReading = readingRepository
                .findTopByMeterIdOrderByReadingDateDesc(id)
                .map(Reading::getValue)
                .orElse(null);
        return toResponse(meter, currentTariff.orElse(null), lastReading);
    }

    @Transactional
    public void deleteMeter(UUID id, UUID userId) {
        Meter meter = findMeterByIdAndCheckAccess(id, userId);
        meterRepository.delete(meter);
    }

    /**
     * Находит счётчик и проверяет, принадлежит ли он пользователю.
     */
    public Meter findMeterByIdAndCheckAccess(UUID id, UUID userId) {
        Meter meter = meterRepository.findById(id)
                .orElseThrow(() -> new MeterNotFoundException(id));

        if (!meter.getUser().getId().equals(userId)) {
            throw new MeterNotFoundException(id); // Не говорим, что счётчик существует, но у другого пользователя
        }

        return meter;
    }

    /**
     * Находит счётчик без проверки доступа (для внутреннего использования).
     */
    public Meter findMeterById(UUID id) {
        return meterRepository.findById(id)
                .orElseThrow(() -> new MeterNotFoundException(id));
    }

    private boolean isWaterMeter(Meter meter) {
        return meter.getType() == MeterType.COLD_WATER || meter.getType() == MeterType.HOT_WATER;
    }

    private MeterResponse toResponse(Meter meter, TariffHistory tariff, BigDecimal currentReading) {
        return MeterResponse.builder()
                .id(meter.getId())
                .type(meter.getType())
                .name(meter.getName())
                .serialNumber(meter.getSerialNumber())
                .currentTariff(tariff != null ? tariff.getTariff() : null)
                .currentWaterDisposalTariff(tariff != null ? tariff.getWaterDisposalTariff() : null)
                .currentReading(currentReading)
                .build();
    }
}