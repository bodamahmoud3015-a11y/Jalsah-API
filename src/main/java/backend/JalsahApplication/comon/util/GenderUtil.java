package backend.JalsahApplication.comon.util;


import java.util.List;
import java.util.Locale;

public final class GenderUtil {

    private enum Kind { MALE, FEMALE, UNKNOWN }

    private static final List<String> FEMALE = List.of("أنثى", "انثى", "female", "دكتورة", "بنت", "lady", "woman");
    private static final List<String> MALE = List.of("ذكر", "male", "دكتور", "ولد", "رجل", "man", "boy", "doctor");

    private GenderUtil() {
    }

    public static boolean isMismatch(String doctorGender, String requiredGender) {
        Kind required = kind(requiredGender);
        Kind doctor = kind(doctorGender);
        return required != Kind.UNKNOWN && doctor != Kind.UNKNOWN && required != doctor;
    }

    private static Kind kind(String value) {
        if (value == null) return Kind.UNKNOWN;
        String s = value.trim().toLowerCase(Locale.ROOT);
        if (s.isEmpty()) return Kind.UNKNOWN;
        if (s.equals("f") || containsAny(s, FEMALE)) return Kind.FEMALE;
        if (s.equals("m") || containsAny(s, MALE)) return Kind.MALE;
        return Kind.UNKNOWN;
    }

    private static boolean containsAny(String s, List<String> words) {
        return words.stream().anyMatch(s::contains);
    }
}