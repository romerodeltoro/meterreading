// ReadingResponse.java
package com.meterreading.app.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class ReadingResponse {
    private UUID id;
    private LocalDate readingDate;
    private BigDecimal currentValue;
    private BigDecimal previousValue;
    private BigDecimal consumption;
    private BigDecimal tariff;
    private BigDecimal cost;
}
