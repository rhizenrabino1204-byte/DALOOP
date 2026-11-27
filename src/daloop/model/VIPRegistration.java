package daloop.model;

import java.time.LocalDate;

public class VIPRegistration extends Registration {
    private static final double FEE = 200.0;

    public VIPRegistration(String registrationId, Participant participant, String eventId,
                           LocalDate registrationDate, String qrCode) {
        super(registrationId, participant, eventId, registrationDate, qrCode);
    }

    @Override
    public String getRegistrationType() {
        return VIP;
    }

    @Override
    public double computeFee() {
        return FEE;
    }
}
