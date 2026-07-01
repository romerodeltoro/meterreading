package com.meterreading.app.exception;

import java.util.UUID;

public class MeterNotFoundException extends RuntimeException {

    public MeterNotFoundException(UUID id) {
        super("Счетчик с id " + id + " не найден");
    }

    public MeterNotFoundException(String message) {
        super(message);
    }
}
