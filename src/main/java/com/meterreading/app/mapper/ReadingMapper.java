package com.meterreading.app.mapper;

import com.meterreading.app.dto.response.ReadingResponse;
import com.meterreading.app.entity.Reading;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class ReadingMapper {

    /**
     * Преобразует список показаний в список ответов с вычислением разницы и стоимости.
     */
    public List<ReadingResponse> toResponseList(List<Reading> readings, BigDecimal tariff) {
        List<ReadingResponse> responses = new ArrayList<>();
        BigDecimal previousValue = null;

        for (Reading reading : readings) {
            BigDecimal consumption = previousValue == null
                    ? BigDecimal.ZERO
                    : reading.getValue().subtract(previousValue);

            responses.add(ReadingResponse.builder()
                    .id(reading.getId())
                    .readingDate(reading.getReadingDate())
                    .currentValue(reading.getValue())
                    .previousValue(previousValue)
                    .consumption(consumption)
                    .tariff(tariff)
                    .cost(consumption.multiply(tariff))
                    .build());

            previousValue = reading.getValue();
        }

        return responses;
    }
}