package daloop.model;

import java.time.LocalDate;

public class Event {
    private static int counter = 0;

    private String eventId;
    private String name;
    private LocalDate date;
    private String venue;
    private int capacity;
    private int registeredCount;

    public Event(String eventId, String name, LocalDate date, String venue, int capacity, int registeredCount) {
        this.eventId = eventId;
        this.name = name;
        this.date = date;
        this.venue = venue;
        this.capacity = capacity;
        this.registeredCount = registeredCount;
    }

    /** Creates a brand-new event with an auto-generated ID and no registrations. */
    public Event(String name, LocalDate date, String venue, int capacity) {
        this(nextId(), name, date, venue, capacity, 0);
    }

    /** Used after loading saved data so new IDs continue from the last one. */
    public static void setCounter(int value) {
        counter = value;
    }

    private static String nextId() {
        counter++;
        return String.format("EVT%02d", counter);
    }

    public String getEventId() { return eventId; }
    public String getName() { return name; }
    public LocalDate getDate() { return date; }
    public String getVenue() { return venue; }
    public int getCapacity() { return capacity; }
    public int getRegisteredCount() { return registeredCount; }

    public int getAvailableSeats() { return capacity - registeredCount; }
    public boolean isFull() { return registeredCount >= capacity; }

    public void incrementRegistered() { registeredCount++; }
    public void decrementRegistered() { if (registeredCount > 0) registeredCount--; }

    @Override
    public String toString() {
        return eventId + " - " + name + " (" + date + ", " + venue + ")";
    }
}
