package backend.JalsahApplication.Dto.Response;


import backend.JalsahApplication.Dto.DailyPoint;
import com.fasterxml.jackson.annotation.JsonProperty;


import java.math.BigDecimal;
import java.util.List;

public record FinanceStatsResponse(
        @JsonProperty("total_revenue")
        BigDecimal totalRevenue,
        @JsonProperty("total_refunds")
        BigDecimal totalRefunds,
        @JsonProperty("net_profit")
        BigDecimal netProfit,
        @JsonProperty("daily_revenue")
        List<DailyPoint> dailyRevenue,
        @JsonProperty("recent_payments")
        List<PaymentResponse> recentPayments,
        @JsonProperty("recent_refunds")
        List<RefundResponse> recentRefunds
) {
}
