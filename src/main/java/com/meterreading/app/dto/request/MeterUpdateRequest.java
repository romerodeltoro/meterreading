package com.meterreading.app.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class MeterUpdateRequest {

    @Size(max = 100)
    private String name;

    @Size(max = 50)
    private String serialNumber;

    @DecimalMin(value = "0.01")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal newTariff;

    @DecimalMin(value = "0.01")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal newWaterDisposalTariff;
}