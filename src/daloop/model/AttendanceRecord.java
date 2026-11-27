package daloop.model;

import java.time.LocalDateTime;

public class AttendanceRecord {
    private String registrationId;
    private LocalDateTime checkInTime;

    public AttendanceRecord(String registrationId, LocalDateTime checkInTime) {
        this.registrationId = registrationId;
        this.checkInTime = checkInTime;
    }

    public String getRegistrationId() { return registrationId; }
    public LocalDateTime getCheckInTime() { return checkInTime; }
}
