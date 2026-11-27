package daloop.util;

public final class Validator {
    private Validator() { }

    public static boolean isNotBlank(String text) {
        return text != null && !text.trim().isEmpty();
    }

    public static boolean isValidName(String text) {
        return text != null && text.matches("[\\p{L} .,'-]{2,50}");
    }

    public static boolean isValidEmail(String text) {
        return text != null && text.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    }

    public static boolean isValidContact(String text) {
        return text != null && text.matches("09\\d{9}");
    }
}
