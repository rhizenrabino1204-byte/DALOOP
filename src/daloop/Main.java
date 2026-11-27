package daloop;

import daloop.exception.DaloopException;
import daloop.model.Administrator;
import daloop.model.Event;
import daloop.service.AttendanceService;
import daloop.service.EventService;
import daloop.service.RegistrationService;
import daloop.service.ReportService;
import daloop.storage.CsvFileHandler;
import daloop.storage.FileHandler;
import daloop.ui.ConsoleMenu;
import daloop.ui.InputReader;
import java.time.LocalDate;
import java.util.NoSuchElementException;

public class Main {
    public static void main(String[] args) {
        FileHandler fileHandler = new CsvFileHandler("data");
        EventService eventService = new EventService(fileHandler);
        RegistrationService registrationService = new RegistrationService(eventService, fileHandler);
        AttendanceService attendanceService = new AttendanceService(registrationService, fileHandler);
        ReportService reportService = new ReportService(eventService, registrationService, attendanceService);
        Administrator admin = new Administrator("A001", "System Administrator", "admin@daloop.com",
                "sarapmopo", "masmasarapka");
        InputReader input = new InputReader();

        try {
            boolean firstRun = !fileHandler.hasSavedData();
            eventService.load();                 
            registrationService.load();
            attendanceService.load();
            if (firstRun) {
                addSampleEvents(eventService);
            }
            new ConsoleMenu(eventService, registrationService, attendanceService, reportService, admin, input).start();
        } catch (DaloopException e) {
            System.out.println("Startup error: " + e.getMessage());
            System.out.println("Fix or delete the files in the data folder, then run the program again.");
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Exiting.");
        } finally {
            input.close();
            System.out.println("Thank you for using DALOOP. Goodbye!");
        }
    }

    private static void addSampleEvents(EventService eventService) throws DaloopException {
        eventService.add(new Event("Tech Summit 2026", LocalDate.now().plusDays(10), "BSU Malvar Gym", 100));
        eventService.add(new Event("Coding Workshop", LocalDate.now().plusDays(17), "CICS Laboratory 1", 2));
    }
}
