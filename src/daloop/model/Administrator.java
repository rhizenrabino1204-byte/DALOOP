package daloop.model;

/** The only user allowed to manage events, records, attendance, and reports. */
public class Administrator extends Person {
    private String username;
    private String password;

    public Administrator(String id, String name, String email, String username, String password) {
        super(id, name, email);
        this.username = username;
        this.password = password;
    }

    public boolean authenticate(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    @Override
    public String getRole() {
        return "Administrator";
    }
}
