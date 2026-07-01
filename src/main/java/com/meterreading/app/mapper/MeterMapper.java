package com.meterreading.app.mapper;

import com.meterreading.app.dto.request.MeterCreateRequest;
import com.meterreading.app.dto.request.MeterUpdateRequest;
import com.meterreading.app.dto.response.MeterResponse;
import com.meterreading.app.entity.Meter;
import org.springframework.stereotype.Component;

@Component
public class MeterMapper {

    public Meter toEntity(MeterCreateRequest request) {
        return Meter.builder()
                .type(request.getType())
                .name(request.getName())
                .serialNumber(request.getSerialNumber())
                .tariff(request.getTariff())
                .build();
    }

    public MeterResponse toResponse(Meter meter) {
        return MeterResponse.builder()
                .id(meter.getId())
                .type(meter.getType())
                .name(meter.getName())
                .serialNumber(meter.getSerialNumber())
                .tariff(meter.getTariff())
                .build();
    }

    public void updateEntity(Meter meter, MeterUpdateRequest request) {
        if (request.getName() != null) {
            meter.setName(request.getName());
        }
        if (request.getSerialNumber() != null) {
            meter.setSerialNumber(request.getSerialNumber());
        }
        if (request.getTariff() != null) {
            meter.setTariff(request.getTariff());
        }
    }
}