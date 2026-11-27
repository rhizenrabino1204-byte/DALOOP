package daloop.model;

import java.time.LocalDate;

public class StandardRegistration extends Registration {
    private static final double FEE = 0.0;

    public StandardRegistration(String registrationId, Participant participant, String eventId,
                                LocalDate registrationDate, String qrCode) {
        super(registrationId, participant, eventId, registrationDate, qrCode);
    }

    @Override
    public String getRegistrationType() {
        return STANDARD;
    }

    @Override
    public double computeFee() {
        return FEE;
    }
}
