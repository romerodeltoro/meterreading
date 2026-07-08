// MeterStatisticsResponse.java
package com.meterreading.app.dto.response;

import com.meterreading.app.entity.enums.MeterType;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class MeterStatisticsResponse {
    private String meterName;
    private MeterType meterType;
    private BigDecimal totalConsumption;
    private BigDecimal totalCost;
    private List<MonthlyStat> monthlyStats;

    @Data
    @Builder
    public static class MonthlyStat {
        private int year;
        private int month;
        private BigDecimal consumption;
        private BigDecimal cost;
    }
}
