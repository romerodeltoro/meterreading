package com.meterreading.app.service;

import com.meterreading.app.dto.request.MeterCreateRequest;
import com.meterreading.app.dto.request.MeterUpdateRequest;
import com.meterreading.app.dto.response.MeterResponse;
import com.meterreading.app.entity.Meter;
import com.meterreading.app.exception.MeterNotFoundException;
import com.meterreading.app.mapper.MeterMapper;
import com.meterreading.app.repository.MeterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MeterService {

    private final MeterRepository meterRepository;
    private final MeterMapper meterMapper;

    public List<MeterResponse> getAllMeters() {
        return meterRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(meterMapper::toResponse)
                .collect(Collectors.toList());
    }

    public MeterResponse getMeterById(UUID id) {
        Meter meter = findMeterById(id);
        return meterMapper.toResponse(meter);
    }

    @Transactional
    public MeterResponse createMeter(MeterCreateRequest request) {
        Meter meter = meterMapper.toEntity(request);
        meter = meterRepository.save(meter);
        return meterMapper.toResponse(meter);
    }

    @Transactional
    public MeterResponse updateMeter(UUID id, MeterUpdateRequest request) {
        Meter meter = findMeterById(id);
        meterMapper.updateEntity(meter, request);
        meter = meterRepository.save(meter);
        return meterMapper.toResponse(meter);
    }

    @Transactional
    public void deleteMeter(UUID id) {
        Meter meter = findMeterById(id);
        meterRepository.delete(meter);
    }

    private Meter findMeterById(UUID id) {
        return meterRepository.findById(id)
                .orElseThrow(() -> new MeterNotFoundException(id));
    }
}
