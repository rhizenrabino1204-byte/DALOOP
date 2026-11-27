package daloop.model;

import java.time.LocalDate;

/** Abstract registration. Child classes decide the type label and the fee. */
public abstract class Registration {
    public static final String STANDARD = "Standard";
    public static final String VIP = "VIP";

    private static int sequence = 0;

    private String registrationId;
    private Participant participant;
    private String eventId;
    private LocalDate registrationDate;
    private String qrCode;

    public Registration(String registrationId, Participant participant, String eventId,
                        LocalDate registrationDate, String qrCode) {
        this.registrationId = registrationId;
        this.participant = participant;
        this.eventId = eventId;
        this.registrationDate = registrationDate;
        this.qrCode = qrCode;
    }

    /** Used after loading saved data so new IDs continue from the last one. */
    public static void setSequence(int value) {
        sequence = value;
    }

    /** Shared counter used to build the registration ID and the QR code. */
    public static int nextSequence() {
        sequence++;
        return sequence;
    }

    public String getRegistrationId() { return registrationId; }
    public Participant getParticipant() { return participant; }
    public String getEventId() { return eventId; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public String getQrCode() { return qrCode; }

    public void setParticipant(Participant participant) { this.participant = participant; }

    public abstract String getRegistrationType();

    public abstract double computeFee();

    @Override
    public String toString() {
        return registrationId + " | " + participant.getName() + " | " + eventId
                + " | " + getRegistrationType() + " | " + qrCode;
    }
}
