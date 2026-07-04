package com.meterreading.app.dto.request;

import com.meterreading.app.entity.MeterType;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class MeterCreateRequest {

    @NotNull(message = "Тип счетчика обязателен")
    private MeterType type;

    @NotBlank(message = "Название счетчика обязательно")
    @Size(max = 100)
    private String name;

    @Size(max = 50)
    private String serialNumber;

    @NotNull(message = "Начальный тариф обязателен")
    @DecimalMin(value = "0.01")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal initialTariff;
}