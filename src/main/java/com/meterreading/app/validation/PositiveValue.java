package com.meterreading.app.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = PositiveValueValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface PositiveValue {

    String message() default "Значение должно быть положительным";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
