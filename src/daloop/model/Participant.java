package daloop.model;

/** A person who registers for an event. */
public class Participant extends Person {
    private static int counter = 0;

    private String contactNumber;
    private String organization;

    public Participant(String id, String name, String email, String contactNumber, String organization) {
        super(id, name, email);
        this.contactNumber = contactNumber;
        this.organization = organization;
    }

    /** Convenience constructor that generates the ID automatically. */
    public Participant(String name, String email, String contactNumber, String organization) {
        this(nextId(), name, email, contactNumber, organization);
    }

    /** Used after loading saved data so new IDs continue from the last one. */
    public static void setCounter(int value) {
        counter = value;
    }

    private static String nextId() {
        counter++;
        return String.format("P%03d", counter);
    }

    public String getContactNumber() { return contactNumber; }
    public String getOrganization() { return organization; }

    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public void setOrganization(String organization) { this.organization = organization; }

    @Override
    public String getRole() {
        return "Participant";
    }
}
