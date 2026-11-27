package daloop.service;

import daloop.exception.AlreadyCheckedInException;
import daloop.exception.DataStorageException;
import daloop.exception.RecordNotFoundException;
import daloop.model.AttendanceRecord;
import daloop.model.Registration;
import daloop.storage.FileHandler;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class AttendanceService {
    private final Map<String, AttendanceRecord> records = new HashMap<>();   // registration ID -> record
    private final RegistrationService registrationService;
    private final FileHandler fileHandler;

    public AttendanceService(RegistrationService registrationService, FileHandler fileHandler) {
        this.registrationService = registrationService;
        this.fileHandler = fileHandler;
    }

    public void load() throws DataStorageException {
        for (AttendanceRecord record : fileHandler.loadAttendance()) {
            records.put(record.getRegistrationId(), record);
        }
    }

    /** Validates the scanned QR code, records the check-in time, and saves it. */
    public AttendanceRecord checkIn(String qrCode)
            throws RecordNotFoundException, AlreadyCheckedInException, DataStorageException {
        Registration registration = registrationService.findByQrCode(qrCode);
        if (records.containsKey(registration.getRegistrationId())) {
            throw new AlreadyCheckedInException(registration.getParticipant().getName()
                    + " has already checked in at "
                    + records.get(registration.getRegistrationId()).getCheckInTime().toLocalTime().withNano(0) + ".");
        }
        AttendanceRecord record = new AttendanceRecord(registration.getRegistrationId(), LocalDateTime.now());
        records.put(registration.getRegistrationId(), record);
        fileHandler.saveAttendance(records.values());
        return record;
    }

    public boolean isCheckedIn(String registrationId) {
        return records.containsKey(registrationId);
    }
}
