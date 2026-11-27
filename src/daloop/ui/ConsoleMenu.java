package daloop.ui;

import daloop.exception.DaloopException;
import daloop.exception.InvalidInputException;
import daloop.model.Administrator;
import daloop.model.AttendanceRecord;
import daloop.model.Event;
import daloop.model.Participant;
import daloop.model.Registration;
import daloop.service.AttendanceService;
import daloop.service.EventService;
import daloop.service.RegistrationService;
import daloop.service.ReportService;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Console user interface: shows menus and calls the services. */
public class ConsoleMenu {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final EventService eventService;
    private final RegistrationService registrationService;
    private final AttendanceService attendanceService;
    private final ReportService reportService;
    private final Administrator admin;
    private final InputReader in;

    public ConsoleMenu(EventService eventService, RegistrationService registrationService,
                       AttendanceService attendanceService, ReportService reportService,
                       Administrator admin, InputReader in) {
        this.eventService = eventService;
        this.registrationService = registrationService;
        this.attendanceService = attendanceService;
        this.reportService = reportService;
        this.admin = admin;
        this.in = in;
    }

    // ===================== MAIN MENU =====================
    public void start() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== DALOOP: Digital Event Registration and Attendance Management System ===");
            System.out.println("[1] Administrator Login");
            System.out.println("[2] Participant Registration");
            System.out.println("[0] Exit");
            switch (in.readInt("Choose: ", 0, 2)) {
                case 1 -> adminLogin();
                case 2 -> participantRegistration();
                case 0 -> running = false;
            }
        }
    }

    // ===================== PARTICIPANT =====================
    private void participantRegistration() {
        System.out.println("\n--- PARTICIPANT REGISTRATION ---");
        List<Event> open = eventService.getAvailableEvents();
        if (open.isEmpty()) {
            System.out.println("No events are open for registration right now.");
            return;
        }
        printEvents(open);
        try {
            String eventId = in.readString("Enter Event ID: ");
            Event event = eventService.findById(eventId);          // fail early if the event does not exist
            String name = in.readName("Full name: ");
            String email = in.readEmail("Email: ");
            String contact = in.readContact("Contact number (09XXXXXXXXX): ");
            String organization = in.readString("School/Organization: ");
            int type = in.readInt("Type [1] Standard (PHP 0.00)  [2] VIP (PHP 200.00): ", 1, 2);

            Participant participant = new Participant(name, email, contact, organization);
            Registration registration = (type == 1)
                    ? registrationService.register(participant, eventId)
                    : registrationService.register(participant, eventId, Registration.VIP);

            System.out.println("\nRegistration successful!");
            System.out.println("Registration ID : " + registration.getRegistrationId());
            System.out.println("Participant     : " + name);
            System.out.println("Event           : " + event.getName());
            System.out.printf("Type / Fee      : %s / PHP %.2f%n",
                    registration.getRegistrationType(), registration.computeFee());
            System.out.println("QR Code         : " + registration.getQrCode());
            System.out.println("Keep your QR code. Present it at the event entrance.");
        } catch (DaloopException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    // ===================== ADMIN =====================
    private void adminLogin() {
        System.out.println("\n--- ADMINISTRATOR LOGIN ---");
        for (int attempt = 1; attempt <= 3; attempt++) {
            String username = in.readString("Username: ");
            String password = in.readString("Password: ");
            if (admin.authenticate(username, password)) {
                System.out.println("Welcome, " + admin.getName() + "!");
                adminMenu();
                return;
            }
            System.out.println("Wrong username or password. Attempts left: " + (3 - attempt));
        }
        System.out.println("Too many failed attempts. Returning to the main menu.");
    }

    private void adminMenu() {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("[1] Event Management");
            System.out.println("[2] Registration Management");
            System.out.println("[3] Search and Sort Registrations");
            System.out.println("[4] QR Check-in (Attendance)");
            System.out.println("[5] Reports");
            System.out.println("[0] Logout");
            switch (in.readInt("Choose: ", 0, 5)) {
                case 1 -> eventMenu();
                case 2 -> registrationMenu();
                case 3 -> searchAndSortMenu();
                case 4 -> checkIn();
                case 5 -> reportMenu();
                case 0 -> loggedIn = false;
            }
        }
    }

    // ----- Event Management -----
    private void eventMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- EVENT MANAGEMENT ---");
            System.out.println("[1] Add event  [2] View events  [3] Update event  [4] Delete event  [0] Back");
            try {
                switch (in.readInt("Choose: ", 0, 4)) {
                    case 1 -> addEvent();
                    case 2 -> printEvents(eventService.getAll());
                    case 3 -> updateEvent();
                    case 4 -> deleteEvent();
                    case 0 -> back = true;
                }
            } catch (DaloopException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void addEvent() throws DaloopException {
        String name = in.readString("Event name: ");
        var date = in.readFutureDate("Event date (yyyy-MM-dd): ");
        String venue = in.readString("Venue: ");
        int capacity = in.readInt("Capacity (1-5000): ", 1, 5000);
        Event event = new Event(name, date, venue, capacity);
        eventService.add(event);
        System.out.println("Event added with ID " + event.getEventId() + ".");
    }

    private void updateEvent() throws DaloopException {
        Event old = eventService.findById(in.readString("Event ID to update: "));
        System.out.println("Current: " + old);
        System.out.println("Enter the new details.");
        String name = in.readString("Event name: ");
        var date = in.readFutureDate("Event date (yyyy-MM-dd): ");
        String venue = in.readString("Venue: ");
        int capacity = in.readInt("Capacity (1-5000): ", 1, 5000);
        eventService.update(new Event(old.getEventId(), name, date, venue, capacity, old.getRegisteredCount()));
        System.out.println("Event updated.");
    }

    private void deleteEvent() throws DaloopException {
        Event event = eventService.findById(in.readString("Event ID to delete: "));
        if (!registrationService.getByEvent(event.getEventId()).isEmpty()) {
            throw new InvalidInputException("This event still has registrations. Delete or cancel them first.");
        }
        if (in.readYesNo("Delete \"" + event.getName() + "\"? (y/n): ")) {
            eventService.delete(event.getEventId());
            System.out.println("Event deleted.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    // ----- Registration Management -----
    private void registrationMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- REGISTRATION MANAGEMENT ---");
            System.out.println("[1] View all  [2] Update participant details  [3] Cancel registration  [0] Back");
            try {
                switch (in.readInt("Choose: ", 0, 3)) {
                    case 1 -> printRegistrations(registrationService.getAll());
                    case 2 -> updateRegistration();
                    case 3 -> cancelRegistration();
                    case 0 -> back = true;
                }
            } catch (DaloopException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void updateRegistration() throws DaloopException {
        Registration registration = registrationService.findById(in.readString("Registration ID to update: "));
        Participant current = registration.getParticipant();
        System.out.println("Current: " + current.getName() + " | " + current.getEmail());
        System.out.println("Enter the new details.");
        String name = in.readName("Full name: ");
        String email = in.readEmail("Email: ");
        String contact = in.readContact("Contact number (09XXXXXXXXX): ");
        String organization = in.readString("School/Organization: ");
        registrationService.update(registration.getRegistrationId(),
                new Participant(current.getId(), name, email, contact, organization));
        System.out.println("Registration updated.");
    }

    private void cancelRegistration() throws DaloopException {
        Registration registration = registrationService.findById(in.readString("Registration ID to cancel: "));
        if (attendanceService.isCheckedIn(registration.getRegistrationId())) {
            throw new InvalidInputException("Cannot cancel. This participant has already checked in.");
        }
        if (in.readYesNo("Cancel registration of " + registration.getParticipant().getName() + "? (y/n): ")) {
            registrationService.delete(registration.getRegistrationId());
            System.out.println("Registration cancelled.");
        } else {
            System.out.println("Cancellation aborted.");
        }
    }

    // ----- Search and Sort -----
    private void searchAndSortMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- SEARCH AND SORT ---");
            System.out.println("[1] Search  [2] Sort by name  [3] Sort by date  [4] Sort by type  [5] Sort by ID  [0] Back");
            try {
                switch (in.readInt("Choose: ", 0, 5)) {
                    case 1 -> printRegistrations(registrationService.search(
                            in.readString("Keyword (name, email, ID, QR code, event): ")));
                    case 2 -> printRegistrations(registrationService.sort("name"));
                    case 3 -> printRegistrations(registrationService.sort("date"));
                    case 4 -> printRegistrations(registrationService.sort("type"));
                    case 5 -> printRegistrations(registrationService.sort("id"));
                    case 0 -> back = true;
                }
            } catch (DaloopException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ----- Attendance -----
    private void checkIn() {
        System.out.println("\n--- QR CHECK-IN ---");
        String qrCode = in.readString("Scan/enter QR code: ");
        try {
            AttendanceRecord record = attendanceService.checkIn(qrCode);
            Registration registration = registrationService.findById(record.getRegistrationId());
            System.out.println("Check-in successful: " + registration.getParticipant().getName()
                    + " (" + registration.getRegistrationType() + ") at "
                    + record.getCheckInTime().format(TIME_FORMAT));
        } catch (DaloopException e) {
            System.out.println("Check-in failed: " + e.getMessage());
        }
    }

    // ----- Reports -----
    private void reportMenu() {
        System.out.println("\n--- REPORTS ---");
        System.out.println("[1] Registration summary  [2] Attendance report  [0] Back");
        switch (in.readInt("Choose: ", 0, 2)) {
            case 1 -> System.out.println(reportService.registrationSummary());
            case 2 -> System.out.println(reportService.attendanceReport());
            case 0 -> { }
        }
    }

    // ===================== DISPLAY HELPERS =====================
    private void printEvents(List<Event> events) {
        if (events.isEmpty()) {
            System.out.println("No events found.");
            return;
        }
        System.out.printf("%-7s %-22s %-11s %-18s %8s %10s%n",
                "ID", "Name", "Date", "Venue", "Capacity", "Available");
        for (Event e : events) {
            System.out.printf("%-7s %-22s %-11s %-18s %8d %10d%n",
                    e.getEventId(), e.getName(), e.getDate(), e.getVenue(), e.getCapacity(), e.getAvailableSeats());
        }
    }

    private void printRegistrations(List<Registration> list) {
        if (list.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        System.out.printf("%-9s %-20s %-7s %-9s %-16s %-8s%n",
                "Reg ID", "Participant", "Event", "Type", "QR Code", "Attended");
        for (Registration r : list) {
            System.out.printf("%-9s %-20s %-7s %-9s %-16s %-8s%n",
                    r.getRegistrationId(), r.getParticipant().getName(), r.getEventId(),
                    r.getRegistrationType(), r.getQrCode(),
                    attendanceService.isCheckedIn(r.getRegistrationId()) ? "Yes" : "No");
        }
        System.out.println(list.size() + " record(s).");
    }
}
