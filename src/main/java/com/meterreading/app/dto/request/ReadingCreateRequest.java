package com.meterreading.app.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class ReadingCreateRequest {

    @NotNull(message = "Значение показания обязательно")
    @DecimalMin(value = "0.0", inclusive = true)
    @Digits(integer = 10, fraction = 2)
    private BigDecimal value;

    @NotNull(message = "Дата показания обязательна")
    @PastOrPresent(message = "Дата не может быть будущей")
    private LocalDate readingDate;

    /**
     * ID выбранного тарифа. Если null — используется тариф по умолчанию.
     */
    private UUID tariffId;
}