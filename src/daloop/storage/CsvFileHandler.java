package daloop.storage;

import daloop.exception.DataStorageException;
import daloop.model.AttendanceRecord;
import daloop.model.Event;
import daloop.model.Participant;
import daloop.model.Registration;
import daloop.model.StandardRegistration;
import daloop.model.VIPRegistration;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Saves and loads the records as CSV text files inside a data folder. */
public class CsvFileHandler implements FileHandler {
    private static final String EVENTS_HEADER = "eventId,name,date,venue,capacity";
    private static final String REGISTRATIONS_HEADER =
            "registrationId,participantId,name,email,contactNumber,organization,eventId,type,registrationDate,qrCode";
    private static final String ATTENDANCE_HEADER = "registrationId,checkInTime";

    private final Path eventsFile;
    private final Path registrationsFile;
    private final Path attendanceFile;

    public CsvFileHandler(String folder) {
        Path dir = Paths.get(folder);
        this.eventsFile = dir.resolve("events.csv");
        this.registrationsFile = dir.resolve("registrations.csv");
        this.attendanceFile = dir.resolve("attendance.csv");
    }

    @Override
    public boolean hasSavedData() {
        return Files.exists(eventsFile);
    }

    // ===================== EVENTS =====================
    @Override
    public void saveEvents(List<Event> events) throws DataStorageException {
        List<String> lines = new ArrayList<>();
        for (Event e : events) {
            lines.add(toCsvLine(e.getEventId(), e.getName(), e.getDate().toString(),
                    e.getVenue(), String.valueOf(e.getCapacity())));
        }
        writeLines(eventsFile, EVENTS_HEADER, lines);
    }

    @Override
    public List<Event> loadEvents() throws DataStorageException {
        List<Event> events = new ArrayList<>();
        int lineNumber = 1;
        for (String line : readLines(eventsFile)) {
            lineNumber++;
            List<String> f = parseCsvLine(line);
            try {
                if (f.size() != 5 || !f.get(0).matches("EVT\\d+")) {
                    throw new DataStorageException(invalidLine(eventsFile, lineNumber));
                }
                events.add(new Event(f.get(0), f.get(1), LocalDate.parse(f.get(2)), f.get(3),
                        Integer.parseInt(f.get(4)), 0));   // registered count is rebuilt from registrations
            } catch (NumberFormatException | DateTimeParseException e) {
                throw new DataStorageException(invalidLine(eventsFile, lineNumber), e);
            }
        }
        return events;
    }

    // ===================== REGISTRATIONS =====================
    @Override
    public void saveRegistrations(List<Registration> registrations) throws DataStorageException {
        List<String> lines = new ArrayList<>();
        for (Registration r : registrations) {
            Participant p = r.getParticipant();
            lines.add(toCsvLine(r.getRegistrationId(), p.getId(), p.getName(), p.getEmail(),
                    p.getContactNumber(), p.getOrganization(), r.getEventId(), r.getRegistrationType(),
                    r.getRegistrationDate().toString(), r.getQrCode()));
        }
        writeLines(registrationsFile, REGISTRATIONS_HEADER, lines);
    }

    @Override
    public List<Registration> loadRegistrations() throws DataStorageException {
        List<Registration> registrations = new ArrayList<>();
        int lineNumber = 1;
        for (String line : readLines(registrationsFile)) {
            lineNumber++;
            List<String> f = parseCsvLine(line);
            try {
                if (f.size() != 10 || !f.get(0).matches("REG-\\d+") || !f.get(1).matches("P\\d+")) {
                    throw new DataStorageException(invalidLine(registrationsFile, lineNumber));
                }
                Participant participant = new Participant(f.get(1), f.get(2), f.get(3), f.get(4), f.get(5));
                LocalDate date = LocalDate.parse(f.get(8));
                if (f.get(7).equals(Registration.VIP)) {
                    registrations.add(new VIPRegistration(f.get(0), participant, f.get(6), date, f.get(9)));
                } else {
                    registrations.add(new StandardRegistration(f.get(0), participant, f.get(6), date, f.get(9)));
                }
            } catch (DateTimeParseException e) {
                throw new DataStorageException(invalidLine(registrationsFile, lineNumber), e);
            }
        }
        return registrations;
    }

    // ===================== ATTENDANCE =====================
    @Override
    public void saveAttendance(Collection<AttendanceRecord> records) throws DataStorageException {
        List<String> lines = new ArrayList<>();
        for (AttendanceRecord r : records) {
            lines.add(toCsvLine(r.getRegistrationId(), r.getCheckInTime().toString()));
        }
        writeLines(attendanceFile, ATTENDANCE_HEADER, lines);
    }

    @Override
    public List<AttendanceRecord> loadAttendance() throws DataStorageException {
        List<AttendanceRecord> records = new ArrayList<>();
        int lineNumber = 1;
        for (String line : readLines(attendanceFile)) {
            lineNumber++;
            List<String> f = parseCsvLine(line);
            try {
                if (f.size() != 2) {
                    throw new DataStorageException(invalidLine(attendanceFile, lineNumber));
                }
                records.add(new AttendanceRecord(f.get(0), LocalDateTime.parse(f.get(1))));
            } catch (DateTimeParseException e) {
                throw new DataStorageException(invalidLine(attendanceFile, lineNumber), e);
            }
        }
        return records;
    }

    // ===================== FILE HELPERS =====================
    private void writeLines(Path file, String header, List<String> lines) throws DataStorageException {
        try {
            Files.createDirectories(file.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                writer.write(header);
                writer.newLine();
                for (String line : lines) {
                    writer.write(line);
                    writer.newLine();
                }
            }   // the writer is closed automatically here
        } catch (IOException e) {
            throw new DataStorageException("Could not save " + file.getFileName() + ": " + e.getMessage(), e);
        }
    }

    /** Returns the data lines (header and blank lines skipped). A missing file means no data yet. */
    private List<String> readLines(Path file) throws DataStorageException {
        List<String> lines = new ArrayList<>();
        if (!Files.exists(file)) {
            return lines;
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            reader.readLine();   // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            throw new DataStorageException("Could not read " + file.getFileName() + ": " + e.getMessage(), e);
        }
        return lines;
    }

    private String invalidLine(Path file, int lineNumber) {
        return file.getFileName() + " has an invalid record at line " + lineNumber + ".";
    }

    // ===================== CSV FORMAT =====================
    /** Joins fields with commas. A field with a comma or quote is wrapped in quotes. */
    private static String toCsvLine(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            String field = fields[i];
            if (field.contains(",") || field.contains("\"")) {
                field = "\"" + field.replace("\"", "\"\"") + "\"";
            }
            sb.append(field);
        }
        return sb.toString();
    }

    /** Splits one CSV line back into fields, understanding quoted fields. */
    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else if (c == '"') {
                    inQuotes = false;
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
