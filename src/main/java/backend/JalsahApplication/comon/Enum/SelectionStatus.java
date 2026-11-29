package backend.JalsahApplication.comon.Enum;

import java.util.Locale;

public enum SelectionStatus {
    PENDING_PAYMENT,
    PENDING_REVIEW,
    APPROVED,
    REJECTED,
    CANCELLED;

    public String json() {
        return name().toLowerCase(Locale.ROOT);
    }
}
