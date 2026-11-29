package backend.JalsahApplication.comon.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "بيانات غير صحيحة"),
    MALFORMED_REQUEST(HttpStatus.BAD_REQUEST, "صيغة الطلب غير صحيحة"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "العنصر المطلوب غير موجود"),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "هذا الطلب غير مسموح"),
    CONFLICT(HttpStatus.CONFLICT, "تعارض في البيانات، حاول مرة أخرى"),
    FILE_TOO_LARGE(HttpStatus.PAYLOAD_TOO_LARGE, "حجم الملف أكبر من المسموح"),
    TOO_MANY_REQUESTS(HttpStatus.TOO_MANY_REQUESTS, "محاولات كثيرة، حاول لاحقاً"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "حدث خطأ غير متوقع، حاول مرة أخرى"),


    REFUND_NOT_ALLOWED(HttpStatus.FORBIDDEN, "لا يمكن طلب استرداد لهذه الحالة"),
    REFUND_ALREADY_EXISTS(HttpStatus.CONFLICT, "لديك طلب استرداد قائم لهذه الحالة"),
    REFUND_ALREADY_REVIEWED(HttpStatus.CONFLICT, "تمت مراجعة طلب الاسترداد مسبقاً"),
    DISEASE_ALREADY_EXISTS(HttpStatus.CONFLICT, "اسم المرض موجود بالفعل"),

    INVALID_FILE(HttpStatus.BAD_REQUEST, "الملف غير صالح، يُسمح بصور JPG أو PNG أو WEBP فقط"),
    AMOUNT_MISMATCH(HttpStatus.BAD_REQUEST, "المبلغ غير مطابق لمبلغ العمولة المطلوب"),
    BOOKING_EXPIRED(HttpStatus.CONFLICT, "انتهى وقت حجز الحالة أو لا يوجد حجز نشط لها"),
    PAYMENT_ALREADY_REVIEWED(HttpStatus.CONFLICT, "تمت مراجعة هذا الدفع مسبقاً"),


    POST_UNAVAILABLE(HttpStatus.CONFLICT, "عذراً، هذه الحالة تم حجزها بالفعل"),
    POST_LOCKED_BY_OTHER(HttpStatus.CONFLICT, "هذه الحالة قيد الحجز من دكتور آخر"),
    BOOKING_ATTEMPTS_EXCEEDED(HttpStatus.FORBIDDEN, "لقد استنفدت محاولات حجز هذه الحالة"),
    ACTIVE_BOOKING_EXISTS(HttpStatus.CONFLICT, "لديك حجز نشط بالفعل، أكمله أو ألغه أولاً"),
    GENDER_MISMATCH(HttpStatus.FORBIDDEN, "هذه الحالة تتطلب جنساً مختلفاً"),
    BOOKING_UNDER_REVIEW(HttpStatus.CONFLICT, "لا يمكن تنفيذ ذلك أثناء مراجعة الدفع"),


    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "يجب تسجيل الدخول أولاً"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "ليس لديك صلاحية لهذا الإجراء"),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "البريد الإلكتروني أو كلمة السر غير صحيحة"),
    ACCOUNT_LOCKED(HttpStatus.LOCKED, "تم إيقاف الحساب مؤقتاً بسبب محاولات كثيرة"),
    ACCOUNT_PENDING(HttpStatus.FORBIDDEN, "حسابك قيد المراجعة من الإدارة"),
    ACCOUNT_BLOCKED(HttpStatus.FORBIDDEN, "تم إيقاف حسابك"),


    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "هذا البريد الإلكتروني مسجل مسبقاً"),
    EMAIL_NOT_VERIFIED(HttpStatus.FORBIDDEN, "يجب تأكيد البريد الإلكتروني أولاً"),
    TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "الجلسة غير صالحة، سجل الدخول مرة أخرى"),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "انتهت الجلسة، سجل الدخول مرة أخرى"),
    SPECIALTY_ALREADY_EXISTS(HttpStatus.CONFLICT, "هذا التخصص موجود مسبقاً"),


    POST_ALREADY_BOOKED(HttpStatus.CONFLICT, "لا يمكن حذف حالة تم حجزها"),
    OTP_INVALID(HttpStatus.BAD_REQUEST, "رمز التحقق غير صحيح"),
    OTP_EXPIRED(HttpStatus.BAD_REQUEST, "انتهت صلاحية رمز التحقق، اطلب رمزاً جديداً"),
    OTP_TOO_MANY_ATTEMPTS(HttpStatus.TOO_MANY_REQUESTS, "محاولات كثيرة خاطئة، اطلب رمزاً جديداً"),


    OTP_COOLDOWN(HttpStatus.TOO_MANY_REQUESTS, "انتظر دقيقة قبل طلب رمز جديد"),
    EMAIL_SEND_FAILED(HttpStatus.SERVICE_UNAVAILABLE, "تعذر إرسال البريد الإلكتروني، حاول لاحقاً"),
    WRONG_PASSWORD(HttpStatus.BAD_REQUEST, "كلمة السر الحالية غير صحيحة"),
    SAME_PASSWORD(HttpStatus.BAD_REQUEST, "كلمة السر الجديدة يجب أن تختلف عن الحالية");

    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }
}