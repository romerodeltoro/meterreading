package com.meterreading.app.dto.response;

import com.meterreading.app.entity.enums.MeterType;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class MeterResponse {
    private UUID id;
    private MeterType type;
    private String name;
    private String serialNumber;
    private BigDecimal currentTariff;
    private BigDecimal currentWaterDisposalTariff;
    private BigDecimal currentReading;
}