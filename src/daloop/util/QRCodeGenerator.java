package daloop.util;

public final class QRCodeGenerator {
    private QRCodeGenerator() { }

    public static String generate(String eventId, int sequence) {
        return String.format("DAL-%s-%04d", eventId, sequence);
    }
}
