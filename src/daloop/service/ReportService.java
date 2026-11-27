package daloop.service;

import daloop.model.Event;
import daloop.model.Registration;

/** Builds the text of the registration and attendance reports. */
public class ReportService {
    private final EventService eventService;
    private final RegistrationService registrationService;
    private final AttendanceService attendanceService;

    public ReportService(EventService eventService, RegistrationService registrationService,
                         AttendanceService attendanceService) {
        this.eventService = eventService;
        this.registrationService = registrationService;
        this.attendanceService = attendanceService;
    }

    public String registrationSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n========== REGISTRATION SUMMARY ==========\n");
        sb.append(String.format("%-7s %-22s %8s %10s %9s %5s %12s%n",
                "Event", "Name", "Capacity", "Registered", "Standard", "VIP", "Fees (PHP)"));
        int totalRegistered = 0;
        double totalFees = 0;
        for (Event event : eventService.getAll()) {
            int standard = 0;
            int vip = 0;
            double fees = 0;
            for (Registration r : registrationService.getByEvent(event.getEventId())) {
                if (r.getRegistrationType().equals(Registration.VIP)) {
                    vip++;
                } else {
                    standard++;
                }
                fees += r.computeFee();
            }
            sb.append(String.format("%-7s %-22s %8d %10d %9d %5d %12.2f%n", event.getEventId(), event.getName(),
                    event.getCapacity(), event.getRegisteredCount(), standard, vip, fees));
            totalRegistered += event.getRegisteredCount();
            totalFees += fees;
        }
        sb.append(String.format("TOTAL registrations: %d | TOTAL fees: PHP %.2f%n", totalRegistered, totalFees));
        return sb.toString();
    }

    public String attendanceReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=========== ATTENDANCE REPORT ===========\n");
        sb.append(String.format("%-7s %-22s %10s %9s %8s %11s%n",
                "Event", "Name", "Registered", "Attended", "Absent", "Attendance"));
        for (Event event : eventService.getAll()) {
            int registered = 0;
            int attended = 0;
            for (Registration r : registrationService.getByEvent(event.getEventId())) {
                registered++;
                if (attendanceService.isCheckedIn(r.getRegistrationId())) {
                    attended++;
                }
            }
            double rate = registered == 0 ? 0 : attended * 100.0 / registered;
            sb.append(String.format("%-7s %-22s %10d %9d %8d %10.1f%%%n", event.getEventId(), event.getName(),
                    registered, attended, registered - attended, rate));
        }
        return sb.toString();
    }
}
