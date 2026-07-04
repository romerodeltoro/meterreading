package com.meterreading.app.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TariffCreateRequest {

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal tariff;

    private BigDecimal waterDisposalTariff;

    @NotNull
    private LocalDate startDate;

    private boolean isDefault;
}