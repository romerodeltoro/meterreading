package com.meterreading.app.mapper;

import com.meterreading.app.dto.request.MeterCreateRequest;
import com.meterreading.app.dto.request.MeterUpdateRequest;
import com.meterreading.app.dto.response.MeterResponse;
import com.meterreading.app.entity.Meter;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class MeterMapper {

    public Meter toEntity(MeterCreateRequest request) {
        return Meter.builder()
                .type(request.getType())
                .name(request.getName())
                .serialNumber(request.getSerialNumber())
                .build();
    }

    public MeterResponse toResponse(Meter meter, BigDecimal currentTariff) {
        return MeterResponse.builder()
                .id(meter.getId())
                .type(meter.getType())
                .name(meter.getName())
                .serialNumber(meter.getSerialNumber())
                .currentTariff(currentTariff)
                .build();
    }

    public void updateEntity(Meter meter, MeterUpdateRequest request) {
        if (request.getName() != null) {
            meter.setName(request.getName());
        }
        if (request.getSerialNumber() != null) {
            meter.setSerialNumber(request.getSerialNumber());
        }
    }
}