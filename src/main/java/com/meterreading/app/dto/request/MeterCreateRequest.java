package com.meterreading.app.dto.request;

import com.meterreading.app.entity.enums.MeterType;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class MeterCreateRequest {

    @NotNull(message = "Тип счетчика обязателен")
    private MeterType type;

    @NotBlank(message = "Название счетчика обязательно")
    @Size(max = 100)
    private String name;

    @Size(max = 50)
    private String serialNumber;
}