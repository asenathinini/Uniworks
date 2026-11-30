package za.ac.cput.uniworksbackend.util;

import java.util.regex.Pattern;

public class Helper {

    /** CPUT student email: 9 digits (first two = intake year, e.g. 22 = 2022) then @mycput.ac.za. */
    private static final Pattern CPUT_STUDENT_EMAIL = Pattern.compile("^\\d{9}@mycput\\.ac\\.za$");

    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /** Case-insensitive check that the email looks like 123456789@mycput.ac.za. */
    public static boolean isCputStudentEmail(String email) {
        return email != null && CPUT_STUDENT_EMAIL.matcher(email.trim().toLowerCase()).matches();
    }
}