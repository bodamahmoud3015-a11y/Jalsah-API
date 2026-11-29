package backend.JalsahApplication.comon.Enum;


public enum FileKind {
    PAYMENT(
            "payments",
            true
    ),


    REFUND(
            "refunds",
            true
    ),


    PROFILE(
            "profiles",
            false
    );

    private final String dir;
    private final boolean signed;

    FileKind(String dir, boolean signed) {
        this.dir = dir;
        this.signed = signed;
    }

    public String dir() {
        return dir;
    }

    public boolean signed() {
        return signed;
    }

    public static FileKind fromDir(String dir) {
        for (FileKind k : values()) {
            if (k.dir.equals(dir)) return k;
        }
        return null;
    }
}
