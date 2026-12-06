package com.mycompany.projectfinal;

import java.util.regex.Pattern;

/** Small, GUI-independent validation helpers. */
public final class InputValidator {
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_CHARS = Pattern.compile("^\\+?[0-9 ()-]+$");

    private InputValidator() {}

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email.trim()).matches();
    }

    /** Accepts digits with optional leading +, spaces, dashes and brackets; 7 to 15 digits in total. */
    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        String p = phone.trim();
        if (!PHONE_CHARS.matcher(p).matches()) return false;
        int digits = p.replaceAll("[^0-9]", "").length();
        return digits >= 7 && digits <= 15;
    }
}

