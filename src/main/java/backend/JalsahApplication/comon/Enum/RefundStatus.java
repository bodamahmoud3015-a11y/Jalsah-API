package backend.JalsahApplication.comon.Enum;



import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;

import java.util.Locale;

public enum RefundStatus {
    PENDING,
    APPROVED,
    REJECTED;

    public String json() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static RefundStatus fromJson(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "حالة الاسترداد غير صحيحة");
        }
    }
}
