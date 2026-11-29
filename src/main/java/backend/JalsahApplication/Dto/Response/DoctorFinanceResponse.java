package backend.JalsahApplication.Dto.Response;


import backend.JalsahApplication.Dto.DailyPoint;
import com.fasterxml.jackson.annotation.JsonProperty;


import java.math.BigDecimal;
import java.util.List;

public record DoctorFinanceResponse(
        @JsonProperty("total_spent")
        BigDecimal totalSpent,
        @JsonProperty("total_refunded")
        BigDecimal totalRefunded,
        @JsonProperty("total_pending_amount")
        BigDecimal totalPendingAmount,
        @JsonProperty("total_pending_refund_amount")
        BigDecimal totalPendingRefundAmount,
        @JsonProperty("total_requested_refund_amount")
        BigDecimal totalRequestedRefundAmount,
        @JsonProperty("expected_total_commission")
        BigDecimal expectedTotalCommission,
        @JsonProperty("total_bookings")
        long totalBookings,
        @JsonProperty("completed_bookings")
        long completedBookings,
        @JsonProperty("cancelled_bookings")
        long cancelledBookings,
        @JsonProperty("pending_refunds_count")
        long pendingRefundsCount,
        @JsonProperty("approved_refunds_count")
        long approvedRefundsCount,
        @JsonProperty("rejected_refunds_count")
        long rejectedRefundsCount,
        @JsonProperty("failed_attempts_count")
        long failedAttemptsCount,
        @JsonProperty("restricted_posts_count")
        long restrictedPostsCount,
        List<PaymentResponse> payments,
        List<RefundResponse> refunds,
        @JsonProperty("daily_spending")
        List<DailyPoint> dailySpending
) {
}
