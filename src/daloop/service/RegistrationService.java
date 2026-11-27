package daloop.service;

import daloop.exception.DaloopException;
import daloop.exception.DuplicateRegistrationException;
import daloop.exception.EventFullException;
import daloop.exception.InvalidInputException;
import daloop.exception.RecordNotFoundException;
import daloop.model.Event;
import daloop.model.Participant;
import daloop.model.Registration;
import daloop.model.StandardRegistration;
import daloop.model.VIPRegistration;
import daloop.storage.FileHandler;
import daloop.util.QRCodeGenerator;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RegistrationService implements Manageable<Registration> {
    private final List<Registration> registrations = new ArrayList<>();
    private final Map<String, Registration> qrIndex = new HashMap<>();   // QR code -> registration
    private final EventService eventService;
    private final FileHandler fileHandler;

    public RegistrationService(EventService eventService, FileHandler fileHandler) {
        this.eventService = eventService;
        this.fileHandler = fileHandler;
    }

    /** Loads saved registrations (events must be loaded first) and continues the ID numbering. */
    public void load() throws DaloopException {
        int highestSequence = 0;
        int highestParticipant = 0;
        for (Registration r : fileHandler.loadRegistrations()) {
            store(r);   // also rebuilds each event's registered count
            highestSequence = Math.max(highestSequence, Integer.parseInt(r.getRegistrationId().substring(4)));
            highestParticipant = Math.max(highestParticipant, Integer.parseInt(r.getParticipant().getId().substring(1)));
        }
        Registration.setSequence(highestSequence);
        Participant.setCounter(highestParticipant);
    }

    /** Overloaded: registers a Standard participant. */
    public Registration register(Participant participant, String eventId) throws DaloopException {
        return register(participant, eventId, Registration.STANDARD);
    }

    /** Overloaded: registers with a chosen type (Standard or VIP). */
    public Registration register(Participant participant, String eventId, String type) throws DaloopException {
        validateNewRegistration(participant, eventId);
        int sequence = Registration.nextSequence();
        String registrationId = String.format("REG-%04d", sequence);
        String qrCode = QRCodeGenerator.generate(eventId.toUpperCase(), sequence);
        Registration registration;
        if (type.equals(Registration.VIP)) {
            registration = new VIPRegistration(registrationId, participant, eventId.toUpperCase(), LocalDate.now(), qrCode);
        } else {
            registration = new StandardRegistration(registrationId, participant, eventId.toUpperCase(), LocalDate.now(), qrCode);
        }
        store(registration);
        fileHandler.saveRegistrations(registrations);
        return registration;
    }

    @Override
    public void add(Registration registration) throws DaloopException {
        validateNewRegistration(registration.getParticipant(), registration.getEventId());
        store(registration);
        fileHandler.saveRegistrations(registrations);
    }

    @Override
    public List<Registration> getAll() {
        return new ArrayList<>(registrations);
    }

    @Override
    public void update(Registration updated) throws DaloopException {
        Registration old = findById(updated.getRegistrationId());
        registrations.set(registrations.indexOf(old), updated);
        qrIndex.put(updated.getQrCode(), updated);
        fileHandler.saveRegistrations(registrations);
    }

    /** Overloaded: updates only the participant details of a registration. */
    public void update(String registrationId, Participant newDetails) throws DaloopException {
        Registration registration = findById(registrationId);
        for (Registration other : registrations) {
            if (other != registration
                    && other.getEventId().equals(registration.getEventId())
                    && other.getParticipant().getEmail().equalsIgnoreCase(newDetails.getEmail())) {
                throw new DuplicateRegistrationException("That email is already registered for this event.");
            }
        }
        registration.setParticipant(newDetails);
        update(registration);
    }

    @Override
    public void delete(String registrationId) throws DaloopException {
        Registration registration = findById(registrationId);
        registrations.remove(registration);
        qrIndex.remove(registration.getQrCode());
        eventService.findById(registration.getEventId()).decrementRegistered();
        fileHandler.saveRegistrations(registrations);
    }

    public Registration findById(String registrationId) throws RecordNotFoundException {
        for (Registration r : registrations) {
            if (r.getRegistrationId().equalsIgnoreCase(registrationId.trim())) {
                return r;
            }
        }
        throw new RecordNotFoundException("No registration found with ID: " + registrationId);
    }

    /** Fast lookup using the HashMap index. */
    public Registration findByQrCode(String qrCode) throws RecordNotFoundException {
        Registration registration = qrIndex.get(qrCode.trim().toUpperCase());
        if (registration == null) {
            throw new RecordNotFoundException("Invalid QR code: " + qrCode.trim());
        }
        return registration;
    }

    public List<Registration> getByEvent(String eventId) {
        List<Registration> result = new ArrayList<>();
        for (Registration r : registrations) {
            if (r.getEventId().equalsIgnoreCase(eventId)) {
                result.add(r);
            }
        }
        return result;
    }

    /** Searches name, email, registration ID, QR code, and event ID (case-insensitive). */
    public List<Registration> search(String keyword) {
        String key = keyword.trim().toLowerCase();
        List<Registration> result = new ArrayList<>();
        for (Registration r : registrations) {
            if (r.getParticipant().getName().toLowerCase().contains(key)
                    || r.getParticipant().getEmail().toLowerCase().contains(key)
                    || r.getRegistrationId().toLowerCase().contains(key)
                    || r.getQrCode().toLowerCase().contains(key)
                    || r.getEventId().toLowerCase().contains(key)) {
                result.add(r);
            }
        }
        return result;
    }

    /** Returns a sorted copy. field: name, date, type, or id. */
    public List<Registration> sort(String field) throws InvalidInputException {
        Comparator<Registration> comparator;
        switch (field) {
            case "name" -> comparator = Comparator.comparing(r -> r.getParticipant().getName().toLowerCase());
            case "date" -> comparator = Comparator.comparing(Registration::getRegistrationDate);
            case "type" -> comparator = Comparator.comparing(Registration::getRegistrationType);
            case "id" -> comparator = Comparator.comparing(Registration::getRegistrationId);
            default -> throw new InvalidInputException("Cannot sort by: " + field);
        }
        List<Registration> sorted = new ArrayList<>(registrations);
        sorted.sort(comparator);
        return sorted;
    }

    private void validateNewRegistration(Participant participant, String eventId) throws DaloopException {
        Event event = eventService.findById(eventId);
        if (event.isFull()) {
            throw new EventFullException("Sorry, \"" + event.getName() + "\" is already full.");
        }
        for (Registration r : registrations) {
            if (r.getEventId().equalsIgnoreCase(eventId)
                    && r.getParticipant().getEmail().equalsIgnoreCase(participant.getEmail())) {
                throw new DuplicateRegistrationException("This email is already registered for \"" + event.getName() + "\".");
            }
        }
    }

    private void store(Registration registration) throws RecordNotFoundException {
        registrations.add(registration);
        qrIndex.put(registration.getQrCode(), registration);
        eventService.findById(registration.getEventId()).incrementRegistered();
    }
}
