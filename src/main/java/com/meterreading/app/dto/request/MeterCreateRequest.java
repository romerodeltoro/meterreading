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

    @Size(max = 50, message = "Номер счетчика не должен превышать 50 символов")
    private String serialNumber;

    @NotNull(message = "Тариф обязателен")
    @DecimalMin(value = "0.01", message = "Тариф должен быть положительным")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal tariff;
}
