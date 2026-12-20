package tn.esen.fixit.util;

import java.util.regex.Pattern;

public final class Validator {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]{1,64}@[A-Za-z0-9.-]{1,190}\\.[A-Za-z]{2,}$");

    private Validator() {}

    public static String clean(String s) {
        if (s == null) return "";
        return s.replaceAll("[\\p{Cntrl}&&[^\\r\\n\\t]]", "").trim();
    }

    public static boolean isEmail(String s) {
        return s != null && EMAIL.matcher(s).matches();
    }

    public static boolean between(String s, int min, int max) {
        return s != null && s.length() >= min && s.length() <= max;
    }

    public static Long parseId(String s) {
        if (s == null) return null;
        try {
            long v = Long.parseLong(s.trim());
            return v > 0 ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static boolean isStrongPassword(String s) {
        return s != null && s.length() >= 8 && s.length() <= 72
                && s.matches(".*[A-Za-z].*") && s.matches(".*\\d.*");
    }
}