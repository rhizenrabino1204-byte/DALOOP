package daloop.storage;

import daloop.exception.DataStorageException;
import daloop.model.AttendanceRecord;
import daloop.model.Event;
import daloop.model.Registration;
import java.util.Collection;
import java.util.List;

/** What any storage must be able to do. The services depend on this, not on CSV. */
public interface FileHandler {
    boolean hasSavedData();

    void saveEvents(List<Event> events) throws DataStorageException;

    List<Event> loadEvents() throws DataStorageException;

    void saveRegistrations(List<Registration> registrations) throws DataStorageException;

    List<Registration> loadRegistrations() throws DataStorageException;

    void saveAttendance(Collection<AttendanceRecord> records) throws DataStorageException;

    List<AttendanceRecord> loadAttendance() throws DataStorageException;
}
