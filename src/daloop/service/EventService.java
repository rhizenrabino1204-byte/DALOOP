package daloop.service;

import daloop.exception.DaloopException;
import daloop.exception.DataStorageException;
import daloop.exception.InvalidInputException;
import daloop.exception.RecordNotFoundException;
import daloop.model.Event;
import daloop.storage.FileHandler;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EventService implements Manageable<Event> {
    private final List<Event> events = new ArrayList<>();
    private final FileHandler fileHandler;

    public EventService(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
    }

    /** Loads saved events at program start and continues the ID numbering. */
    public void load() throws DataStorageException {
        events.addAll(fileHandler.loadEvents());
        int highest = 0;
        for (Event e : events) {
            highest = Math.max(highest, Integer.parseInt(e.getEventId().substring(3)));
        }
        Event.setCounter(highest);
    }

    @Override
    public void add(Event event) throws DaloopException {
        for (Event e : events) {
            if (e.getName().equalsIgnoreCase(event.getName()) && e.getDate().equals(event.getDate())) {
                throw new InvalidInputException("An event with the same name and date already exists.");
            }
        }
        events.add(event);
        fileHandler.saveEvents(events);
    }

    @Override
    public List<Event> getAll() {
        return new ArrayList<>(events);
    }

    /** Replaces the event that has the same ID. The new capacity cannot be below current registrations. */
    @Override
    public void update(Event updated) throws DaloopException {
        if (updated.getCapacity() < updated.getRegisteredCount()) {
            throw new InvalidInputException("Capacity cannot be less than the "
                    + updated.getRegisteredCount() + " existing registration(s).");
        }
        Event old = findById(updated.getEventId());
        events.set(events.indexOf(old), updated);
        fileHandler.saveEvents(events);
    }

    @Override
    public void delete(String eventId) throws DaloopException {
        events.remove(findById(eventId));
        fileHandler.saveEvents(events);
    }

    public Event findById(String eventId) throws RecordNotFoundException {
        for (Event e : events) {
            if (e.getEventId().equalsIgnoreCase(eventId.trim())) {
                return e;
            }
        }
        throw new RecordNotFoundException("No event found with ID: " + eventId);
    }

    /** Events that are not full and not yet past. */
    public List<Event> getAvailableEvents() {
        List<Event> result = new ArrayList<>();
        for (Event e : events) {
            if (!e.isFull() && !e.getDate().isBefore(LocalDate.now())) {
                result.add(e);
            }
        }
        return result;
    }
}
