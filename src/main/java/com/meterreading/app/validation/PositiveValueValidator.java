package com.meterreading.app.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.math.BigDecimal;

public class PositiveValueValidator implements ConstraintValidator<PositiveValue, BigDecimal> {

    @Override
    public boolean isValid(BigDecimal value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // null не валидируем, для этого есть @NotNull
        }
        return value.compareTo(BigDecimal.ZERO) > 0;
    }
}