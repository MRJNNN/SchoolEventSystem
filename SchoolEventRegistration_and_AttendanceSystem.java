import java.io.*;
import java.util.*;

//Group 4 - School Event Registration and Attendance System

//Merged single-file version of every group member's part.

//Part 1 (OOP) .............. Event, Participant, Registration
//Part 2 (Exceptions) ....... the four custom exception classes
//Part 3 (Collections) ...... EventManager, RegistrationManager (ArrayList + HashSet)
//Part 4 (File I/O) ......... FileHandler (BufferedReader / BufferedWriter)
//Part 5 (Threads) .......... AttendanceMonitor, AutoSaver (bonus)
//Part 6 (Menu + Summary) ... Main, SummaryGenerator, InputHelper
 
 
public class SchoolEventRegistration_and_AttendanceSystem {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        EventManager eventManager = new EventManager();
        RegistrationManager registrationManager = new RegistrationManager();

        // ---------- Startup: load saved data (events first, then registrations) ----------
        try {
            for (Event e : FileHandler.loadEvents()) {
                eventManager.addEvent(e);
            }
            // addLoaded rebuilds the HashSets so duplicates are still blocked after a restart.
            for (Registration r : FileHandler.loadRegistrations(eventManager)) {
                registrationManager.addLoaded(r);
            }
        } catch (Exception e) {
            System.out.println("Note: could not load saved data (" + e.getMessage() + "). Starting fresh.");
        }

        // ---------- Startup: background threads (daemon = they never block exit) ----------
        AttendanceMonitor monitor = new AttendanceMonitor(eventManager, registrationManager);
        Thread monitorThread = new Thread(monitor, "AttendanceMonitor");
        monitorThread.setDaemon(true);
        monitorThread.start();

        AutoSaver autoSaver = new AutoSaver(() -> {
            try {
                FileHandler.saveEvents(eventManager.getAll());
                FileHandler.saveRegistrations(registrationManager.getAll());
            } catch (IOException e) {
                throw new UncheckedIOException(e); // Runnable cannot throw a checked exception
            }
        });
        Thread autoSaveThread = new Thread(autoSaver, "AutoSaver");
        autoSaveThread.setDaemon(true);
        autoSaveThread.start();

        // ---------- Menu loop ----------
        boolean running = true;
        while (running) {
            printMenu();
            int choice = InputHelper.readInt(scanner, "Enter choice: ");
            switch (choice) {
                case 1:
                    manageEvents(scanner, eventManager, registrationManager);
                    break;
                case 2:
                    registerParticipant(scanner, eventManager, registrationManager);
                    break;
                case 3:
                    removeParticipant(scanner, eventManager, registrationManager);
                    break;
                case 4:
                    recordAttendance(scanner, registrationManager);
                    break;
                case 5:
                    viewParticipants(scanner, eventManager, registrationManager);
                    break;
                case 6:
                    searchParticipant(scanner, registrationManager);
                    break;
                case 7:
                    attendanceSummary(scanner, eventManager, registrationManager);
                    break;
                case 8:
                    saveRecords(eventManager, registrationManager);
                    break;
                case 9:
                    monitor.stop();
                    autoSaver.stop();
                    monitorThread.interrupt();
                    autoSaveThread.interrupt();
                    saveRecords(eventManager, registrationManager);
                    System.out.println("Goodbye! Thank you for using the Event Registration and Attendance System.");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number from 1 to 9.");
            }
        }
        scanner.close();
    }

    // ================= Menu =================

    private static void printMenu() {
        System.out.println();
        System.out.println("===== SCHOOL EVENT REGISTRATION AND ATTENDANCE SYSTEM =====");
        System.out.println("1. Manage Events");
        System.out.println("2. Register Participant");
        System.out.println("3. Remove Participant");
        System.out.println("4. Record Attendance (Present / Absent)");
        System.out.println("5. View Participants");
        System.out.println("6. Search Participant by Student ID");
        System.out.println("7. Attendance Summary");
        System.out.println("8. Save Records");
        System.out.println("9. Exit");
    }

    // ================= Option 1: Manage Events =================

    private static void manageEvents(Scanner scanner, EventManager eventManager,
                                     RegistrationManager registrationManager) {
        System.out.println("--- Manage Events ---");
        System.out.println("1. Add event");
        System.out.println("2. Edit event");
        System.out.println("3. Remove event");
        System.out.println("4. List events");
        int choice = InputHelper.readInt(scanner, "Enter choice: ");
        switch (choice) {
            case 1:
                addEvent(scanner, eventManager);
                break;
            case 2:
                editEvent(scanner, eventManager, registrationManager);
                break;
            case 3:
                removeEvent(scanner, eventManager, registrationManager);
                break;
            case 4:
                listEvents(eventManager);
                break;
            default:
                System.out.println("Invalid choice. Please enter a number from 1 to 4.");
        }
    }

    private static void addEvent(Scanner scanner, EventManager eventManager) {
        try {
            String name = InputHelper.readText(scanner, "Event name: ");
            String date = InputHelper.readText(scanner, "Event date (yyyy-MM-dd): ");
            String venue = InputHelper.readText(scanner, "Venue: ");
            int capacity = InputHelper.readPositiveInt(scanner, "Capacity: ");
            Event event = new Event(name, date, venue, capacity); // ID is generated automatically
            eventManager.addEvent(event);
            System.out.println("Event added with ID " + event.getEventID() + ".");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not add event: " + e.getMessage());
        }
    }

    private static void editEvent(Scanner scanner, EventManager eventManager,
                                  RegistrationManager registrationManager) {
        if (eventManager.getAll().isEmpty()) {
            System.out.println("No events yet.");
            return;
        }
        listEvents(eventManager);
        int id = InputHelper.readInt(scanner, "Enter the event ID to edit: ");
        Event event = eventManager.findEventById(id);
        if (event == null) {
            System.out.println("Event not found.");
            return;
        }
        try {
            String name = InputHelper.readText(scanner, "New event name: ");
            String date = InputHelper.readText(scanner, "New event date (yyyy-MM-dd): ");
            String venue = InputHelper.readText(scanner, "New venue: ");
            int capacity = InputHelper.readPositiveInt(scanner, "New capacity: ");

            int alreadyRegistered = registrationManager.countRegistered(id);
            if (capacity < alreadyRegistered) {
                System.out.println("Could not edit event: capacity cannot be lower than the "
                        + alreadyRegistered + " participants already registered.");
                return;
            }
            // Validate ALL new values first (a throwaway Event with the same ID),
            // so a bad value cannot leave the real event half-edited.
            new Event(id, name, date, venue, capacity);

            event.setEventName(name);
            event.setEventDate(date);
            event.setVenue(venue);
            event.setCapacity(capacity);
            System.out.println("Event updated.");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not edit event: " + e.getMessage());
        }
    }

    private static void removeEvent(Scanner scanner, EventManager eventManager,
                                    RegistrationManager registrationManager) {
        if (eventManager.getAll().isEmpty()) {
            System.out.println("No events yet.");
            return;
        }
        listEvents(eventManager);
        int id = InputHelper.readInt(scanner, "Enter the event ID to remove: ");
        if (eventManager.findEventById(id) == null) {
            System.out.println("Event not found.");
            return;
        }
        int count = registrationManager.countRegistered(id);
        if (count > 0) {
            System.out.println("Cannot remove this event: it still has " + count + " registration(s).");
            return;
        }
        eventManager.removeEvent(id);
        System.out.println("Event removed.");
    }

    private static void listEvents(EventManager eventManager) {
        List<Event> events = eventManager.getAll();
        if (events.isEmpty()) {
            System.out.println("No events yet.");
            return;
        }
        System.out.println("--- Events ---");
        for (Event e : events) {
            System.out.println(e.getEventID() + ". " + e.getEventName()
                    + " | " + e.getEventDate()
                    + " | " + e.getVenue()
                    + " | Capacity: " + e.getCapacity());
        }
    }

    // ================= Option 2: Register Participant =================

    private static void registerParticipant(Scanner scanner, EventManager eventManager,
                                            RegistrationManager registrationManager) {
        Event event = chooseEvent(scanner, eventManager);
        if (event == null) {
            return;
        }

        String studentId = InputHelper.readDigits(scanner, "Student ID (numbers only): ", "Student ID");
        String fullName = InputHelper.readLetters(scanner, "Full name: ", "Full name");
        int grade = InputHelper.readPositiveInt(scanner, "Grade (example: 10): ");   // whole numbers only
        String section = InputHelper.readLetters(scanner, "Section (example: Rizal): ", "Section");

        try {
            Participant participant = new Participant(studentId, fullName, grade + "-" + section);
            Registration registration = registrationManager.register(participant, event);
            System.out.println("Registration successful! Registration number: "
                    + registration.getRegNo());
        } catch (DuplicateRegistrationException | EventFullException | IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    // ================= Option 3: Remove Participant =================

    private static void removeParticipant(Scanner scanner, EventManager eventManager,
                                          RegistrationManager registrationManager) {
        Event event = chooseEvent(scanner, eventManager);
        if (event == null) {
            return;
        }
        List<Registration> registered = registrationManager.getForEvent(event.getEventID());
        if (registered.isEmpty()) {
            System.out.println("No participants are registered for " + event.getEventName() + ".");
            return;
        }
        System.out.println("--- Registered participants for " + event.getEventName() + " ---");
        for (Registration r : registered) {
            System.out.println(r);
        }
        String regNumber = InputHelper.readText(scanner, "Registration number to remove: ");
        Registration target = registrationManager.findByRegNo(regNumber);
        if (target == null || target.getEvent().getEventID() != event.getEventID()) {
            System.out.println("That registration number is not in this event.");
            return;
        }
        String answer = InputHelper.readText(scanner, "Remove " + target.getParticipant().getFullName()
                + " (" + target.getRegNo() + ")? Type yes or no: ");
        if (!answer.equalsIgnoreCase("yes")) {
            System.out.println("Removal cancelled.");
            return;
        }
        try {
            registrationManager.removeRegistration(target.getRegNo());
            System.out.println("Participant removed. The student may register again if needed.");
        } catch (RegistrationNotFoundException e) {
            System.out.println("Removal failed: " + e.getMessage());
        }
    }

    // ================= Option 4: Record Attendance =================

    private static void recordAttendance(Scanner scanner, RegistrationManager registrationManager) {
        String regNumber = InputHelper.readText(scanner, "Registration number: ");
        Registration reg = registrationManager.findByRegNo(regNumber);
        if (reg == null) {
            System.out.println("Attendance failed: Registration not found: " + regNumber);
            return;
        }
        System.out.println(reg);
        System.out.println("1. Mark PRESENT");
        System.out.println("2. Mark ABSENT");
        int choice = InputHelper.readInt(scanner, "Enter choice: ");
        try {
            if (choice == 1) {
                registrationManager.checkIn(regNumber);
                System.out.println(reg.getRegNo() + " marked PRESENT.");
            } else if (choice == 2) {
                registrationManager.markAbsent(regNumber);
                System.out.println(reg.getRegNo() + " marked ABSENT.");
            } else {
                System.out.println("Invalid choice. Please enter 1 or 2.");
            }
        } catch (RegistrationNotFoundException | DuplicateCheckInException e) {
            System.out.println("Attendance failed: " + e.getMessage());
        }
    }

    // ================= Option 5: View Participants =================

    private static void viewParticipants(Scanner scanner, EventManager eventManager,
                                         RegistrationManager registrationManager) {
        Event event = chooseEvent(scanner, eventManager);
        if (event == null) {
            return;
        }
        List<Registration> registered = registrationManager.getForEvent(event.getEventID());
        System.out.println("--- Registered participants for " + event.getEventName() + " ---");
        if (registered.isEmpty()) {
            System.out.println("(none)");
        } else {
            for (Registration r : registered) {
                System.out.println(r);
            }
        }

        List<Registration> present = registrationManager.getPresentForEvent(event.getEventID());
        System.out.println("--- Present participants for " + event.getEventName() + " ---");
        if (present.isEmpty()) {
            System.out.println("(none)");
        } else {
            for (Registration r : present) {
                System.out.println(r);
            }
        }
    }

    // ================= Option 6: Search Participant by Student ID =================

    private static void searchParticipant(Scanner scanner, RegistrationManager registrationManager) {
        String studentId = InputHelper.readText(scanner, "Student ID to search: ");
        List<Registration> found = registrationManager.findByStudentId(studentId);
        if (found.isEmpty()) {
            System.out.println("No registrations found for student ID: " + studentId.trim());
            return;
        }
        Participant p = found.get(0).getParticipant();
        System.out.println("--- Search result ---");
        System.out.println(p);
        System.out.println("Registered events: " + found.size());
        for (Registration r : found) {
            System.out.println("  " + r.getRegNo() + " | " + r.getEvent().getEventName()
                    + " (" + r.getEvent().getEventDate() + ") | "
                    + (r.isCheckedIn() ? "PRESENT" : "ABSENT"));
        }
    }

    // ================= Option 7: Attendance Summary =================

    private static void attendanceSummary(Scanner scanner, EventManager eventManager,
                                          RegistrationManager registrationManager) {
        Event event = chooseEvent(scanner, eventManager);
        if (event == null) {
            return;
        }
        String summary = SummaryGenerator.build(event, registrationManager);
        System.out.println(summary);
        try {
            FileHandler.writeSummary(event, summary);
            System.out.println("Summary saved to file.");
        } catch (IOException e) {
            System.out.println("Could not save summary: " + e.getMessage());
        }
    }

    // ================= Option 8 / 9: Save =================

    private static void saveRecords(EventManager eventManager, RegistrationManager registrationManager) {
        try {
            FileHandler.saveEvents(eventManager.getAll());
            FileHandler.saveRegistrations(registrationManager.getAll());
            System.out.println("Records saved.");
        } catch (IOException e) {
            System.out.println("Could not save records: " + e.getMessage());
        }
    }

    // ================= Shared helper =================

    /** Lists events, asks which one, returns it (or null with a message if not found). */
    private static Event chooseEvent(Scanner scanner, EventManager eventManager) {
        if (eventManager.getAll().isEmpty()) {
            System.out.println("No events yet. Please create an event first.");
            return null;
        }
        listEvents(eventManager);
        int eventId = InputHelper.readInt(scanner, "Enter the event ID: ");
        Event event = eventManager.findEventById(eventId);
        if (event == null) {
            System.out.println("Event not found.");
        }
        return event;
    }
}

// ==============================================================
// PART 2 - EXCEPTIONS
// ==============================================================

class DuplicateRegistrationException extends Exception {
    public DuplicateRegistrationException(String message) {
        super(message);
    }
}

class DuplicateCheckInException extends Exception {
    public DuplicateCheckInException(String message) {
        super(message);
    }
}

class EventFullException extends Exception {
    public EventFullException(String message) {
        super(message);
    }
}

class RegistrationNotFoundException extends Exception {
    public RegistrationNotFoundException(String message) {
        super(message);
    }
}

// ==============================================================
// PART 1 - OOP: Validation helper, Event, Participant, Registration
// ==============================================================

/** Shared text check. The "|" symbol is the file separator, so it is not allowed inside text. */
class Validation {
    static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty.");
        }
        if (value.contains("|")) {
            throw new IllegalArgumentException(label + " cannot contain the \"|\" character.");
        }
        return value.trim();
    }

    /**
     * Text that must be a whole number (student ID): digits 0-9 only, no letters, spaces, signs or symbols.
     * Anything else is rejected by throwing an InputMismatchException.
     */
    static String requireDigitsOnly(String value, String label) {
        String text = requireText(value, label);
        if (!text.matches("\\d+")) {
            throw new InputMismatchException(label
                    + " must be a whole number. Letters, spaces and symbols are not allowed.");
        }
        return text;
    }

    /**
     * Text that must be letters only (names, sections).
     * Digits and symbols are rejected by throwing an InputMismatchException.
     * Allowed: letters (including accents such as ñ), spaces, periods, apostrophes and hyphens.
     */
    static String requireLettersOnly(String value, String label) {
        String text = requireText(value, label);
        if (!text.matches("[\\p{L}][\\p{L} .'\\-]*")) {
            throw new InputMismatchException(label
                    + " must contain letters only. Numbers and symbols are not allowed.");
        }
        return text;
    }
}

class Event {

    private static int nextEventID = 1;

    private final int eventID;
    private String eventName;
    private String eventDate;
    private String venue;
    private int capacity;

    // Creates a new event with an automatically generated ID.
    public Event(String eventName, String eventDate, String venue, int capacity) {
        this(nextEventID, eventName, eventDate, venue, capacity);
    }

    // Creates an event using an existing ID when loading records.
    public Event(int eventID, String eventName, String eventDate, String venue, int capacity) {
        if (eventID <= 0) {
            throw new IllegalArgumentException("Invalid event ID.");
        }
        setEventName(eventName);
        setEventDate(eventDate);
        setVenue(venue);
        setCapacity(capacity);

        this.eventID = eventID;
        if (eventID >= nextEventID) {
            nextEventID = eventID + 1;
        }
    }

    public int getEventID() {
        return eventID;
    }

    public String getEventName() {
        return eventName;
    }

    public String getEventDate() {
        return eventDate;
    }

    public String getVenue() {
        return venue;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setEventName(String eventName) {
        this.eventName = Validation.requireText(eventName, "Event name");
    }

    public void setEventDate(String eventDate) {
        String text = Validation.requireText(eventDate, "Event date");
        if (!isRealDate(text)) {
            throw new IllegalArgumentException("Event date must be a real date in yyyy-MM-dd format (example: 2026-12-10).");
        }
        this.eventDate = text;
    }

    // Checks yyyy-MM-dd by hand (no date library): digits, month 1-12, day within that month, leap years.
    private static boolean isRealDate(String text) {
        if (!text.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return false;
        }
        int year = Integer.parseInt(text.substring(0, 4));
        int month = Integer.parseInt(text.substring(5, 7));
        int day = Integer.parseInt(text.substring(8, 10));
        if (year < 1 || month < 1 || month > 12 || day < 1) {
            return false;
        }
        int[] daysInMonth = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        boolean leap = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
        int maxDay = (month == 2 && leap) ? 29 : daysInMonth[month - 1];
        return day <= maxDay;
    }

    public void setVenue(String venue) {
        this.venue = Validation.requireText(venue, "Venue");
    }

    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }
        this.capacity = capacity;
    }

    // Format: eventID|eventName|eventDate|venue|capacity
    public String toFileString() {
        return eventID + "|" + eventName + "|" + eventDate + "|" + venue + "|" + capacity;
    }

    public static Event fromFileString(String line) {
        String[] data = line.split("\\|", -1);
        if (data.length != 5) {
            throw new IllegalArgumentException("Invalid event record.");
        }
        return new Event(Integer.parseInt(data[0].trim()), data[1], data[2], data[3],
                Integer.parseInt(data[4].trim()));
    }

    @Override
    public String toString() {
        return "Event ID: " + eventID
                + "\nEvent Name: " + eventName
                + "\nEvent Date: " + eventDate
                + "\nVenue: " + venue
                + "\nCapacity: " + capacity;
    }
}

class Participant {

    private String studentId;
    private String fullName;
    private String gradeSection;

    public Participant(String studentId, String fullName, String gradeSection) {
        setStudentId(studentId);
        setFullName(fullName);
        setGradeSection(gradeSection);
    }

    public String getStudentId() {
        return studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getGradeSection() {
        return gradeSection;
    }

    public void setStudentId(String studentId) {
        this.studentId = Validation.requireText(studentId, "Student ID");
    }

    public void setFullName(String fullName) {
        this.fullName = Validation.requireText(fullName, "Full name");
    }

    public void setGradeSection(String gradeSection) {
        this.gradeSection = Validation.requireText(gradeSection, "Grade and section");
    }

    @Override
    public String toString() {
        return "Student ID: " + studentId
                + "\nFull Name: " + fullName
                + "\nGrade and Section: " + gradeSection;
    }
}

// One Registration = ONE student signed up for ONE event (like a ticket).
class Registration {

    private String regNo;               // example: EVT01-0001
    private Participant participant;
    private Event event;
    private boolean checkedIn = false;  // false = absent (default), true = present

    public Registration(String regNo, Participant participant, Event event) {
        if (regNo == null || regNo.trim().isEmpty()) {
            throw new IllegalArgumentException("Registration number cannot be empty.");
        }
        if (participant == null || event == null) {
            throw new IllegalArgumentException("A registration needs a participant and an event.");
        }
        this.regNo = regNo.trim();
        this.participant = participant;
        this.event = event;
    }

    public String getRegNo() {
        return regNo;
    }

    public Participant getParticipant() {
        return participant;
    }

    public Event getEvent() {
        return event;
    }

    public boolean isCheckedIn() {
        return checkedIn;
    }

    public void markPresent() {
        this.checkedIn = true;
    }

    public void markAbsent() {
        this.checkedIn = false;
    }

    // Format: regNo|studentId|fullName|gradeSection|eventID|checkedIn
    public String toFileString() {
        return regNo + "|"
                + participant.getStudentId() + "|"
                + participant.getFullName() + "|"
                + participant.getGradeSection() + "|"
                + event.getEventID() + "|"
                + checkedIn;
    }

    // FileHandler reads the event ID from the line first, finds that Event, and passes it in.
    public static Registration fromFileString(String line, Event event) {
        String[] parts = line.split("\\|", -1);
        // 6 fields now; older saved files had a 7th field (check-in time), which is ignored.
        if (parts.length != 6 && parts.length != 7) {
            throw new IllegalArgumentException("Invalid registration record.");
        }
        Participant participant = new Participant(parts[1], parts[2], parts[3]);
        Registration registration = new Registration(parts[0], participant, event);
        if (parts[5].trim().equals("true")) {
            registration.markPresent();
        }
        return registration;
    }

    @Override
    public String toString() {
        String status = checkedIn ? "PRESENT" : "ABSENT";
        return regNo + " | " + participant.getStudentId() + " | " + participant.getFullName()
                + " (" + participant.getGradeSection() + ") | " + status;
    }
}

// ==============================================================
// PART 3 - COLLECTIONS: EventManager, RegistrationManager
// ==============================================================

class EventManager {
    private ArrayList<Event> events = new ArrayList<>();

    public synchronized void addEvent(Event event) {
        if (event != null) {
            events.add(event);
        }
    }

    public synchronized Event findEventById(int eventId) {
        for (Event e : events) {
            if (e.getEventID() == eventId) {
                return e;
            }
        }
        return null;
    }

    public synchronized boolean removeEvent(int eventId) {
        Event e = findEventById(eventId);
        return e != null && events.remove(e);
    }

    public synchronized ArrayList<Event> getAll() {
        return new ArrayList<>(events); // a copy, so outside code cannot change the list
    }
}

class RegistrationManager {
    private ArrayList<Registration> registrations = new ArrayList<>();
    private HashSet<String> uniqueKeys = new HashSet<>();   // "studentId-eventId" pairs
    private HashSet<String> regNumbers = new HashSet<>();   // every registration number in use
    private int counter = 1;

    public synchronized Registration register(Participant participant, Event event)
            throws DuplicateRegistrationException, EventFullException {
        String key = participant.getStudentId() + "-" + event.getEventID();

        // (a) pair already in the HashSet -> duplicate
        if (!uniqueKeys.add(key)) {
            throw new DuplicateRegistrationException("Student is already registered for this event.");
        }

        // (b) event already at capacity -> undo the pair and refuse
        if (countRegistered(event.getEventID()) >= event.getCapacity()) {
            uniqueKeys.remove(key);
            throw new EventFullException("Event has reached maximum capacity.");
        }

        // (c) make a unique number like EVT01-0001 (repeat until the HashSet accepts it)
        String regNo;
        do {
            regNo = String.format("EVT%02d-%04d", event.getEventID(), counter++);
        } while (!regNumbers.add(regNo));

        // (d) create, store, return
        Registration reg = new Registration(regNo, participant, event);
        registrations.add(reg);
        return reg;
    }

    public synchronized void checkIn(String regNo)
            throws RegistrationNotFoundException, DuplicateCheckInException {
        Registration reg = findByRegNo(regNo);
        if (reg == null) {
            throw new RegistrationNotFoundException("Registration not found: " + regNo);
        }
        if (reg.isCheckedIn()) {
            throw new DuplicateCheckInException("Registration already checked in: " + regNo);
        }
        reg.markPresent();
    }

    // Marks a registration ABSENT (also used to undo a wrong check-in).
    public synchronized void markAbsent(String regNo) throws RegistrationNotFoundException {
        Registration reg = findByRegNo(regNo);
        if (reg == null) {
            throw new RegistrationNotFoundException("Registration not found: " + regNo);
        }
        reg.markAbsent();
    }

    // Removes a registration so the student can register again. Registration numbers are never reused.
    public synchronized void removeRegistration(String regNo) throws RegistrationNotFoundException {
        Registration reg = findByRegNo(regNo);
        if (reg == null) {
            throw new RegistrationNotFoundException("Registration not found: " + regNo);
        }
        registrations.remove(reg);
        uniqueKeys.remove(reg.getParticipant().getStudentId() + "-" + reg.getEvent().getEventID());
    }

    public synchronized Registration findByRegNo(String regNo) {
        for (Registration r : registrations) {
            if (r.getRegNo().equalsIgnoreCase(regNo.trim())) {
                return r;
            }
        }
        return null;
    }

    // Finds every registration of one student ID (exact match, ignoring upper/lower case).
    public synchronized ArrayList<Registration> findByStudentId(String studentId) {
        ArrayList<Registration> result = new ArrayList<>();
        if (studentId == null) {
            return result;
        }
        String wanted = studentId.trim();
        for (Registration r : registrations) {
            if (r.getParticipant().getStudentId().equalsIgnoreCase(wanted)) {
                result.add(r);
            }
        }
        return result;
    }

    public synchronized int countRegistered(int eventId) {
        return getForEvent(eventId).size();
    }

    public synchronized int countPresent(int eventId) {
        return getPresentForEvent(eventId).size();
    }

    public synchronized ArrayList<Registration> getAll() {
        return new ArrayList<>(registrations);
    }

    public synchronized ArrayList<Registration> getForEvent(int eventId) {
        ArrayList<Registration> result = new ArrayList<>();
        for (Registration r : registrations) {
            if (r.getEvent().getEventID() == eventId) {
                result.add(r);
            }
        }
        return result;
    }

    public synchronized ArrayList<Registration> getPresentForEvent(int eventId) {
        ArrayList<Registration> result = new ArrayList<>();
        for (Registration r : registrations) {
            if (r.getEvent().getEventID() == eventId && r.isCheckedIn()) {
                result.add(r);
            }
        }
        return result;
    }

    // Used when loading from file: rebuilds the HashSets and skips duplicate lines.
    public synchronized void addLoaded(Registration registration) {
        if (registration == null) {
            return;
        }
        String key = registration.getParticipant().getStudentId() + "-" + registration.getEvent().getEventID();
        if (uniqueKeys.contains(key) || regNumbers.contains(registration.getRegNo())) {
            System.out.println("Skipped duplicate saved registration: " + registration.getRegNo());
            return;
        }
        uniqueKeys.add(key);
        regNumbers.add(registration.getRegNo());
        registrations.add(registration);
        // Keep the counter ahead of every saved number so numbers are never reused after a restart.
        try {
            String no = registration.getRegNo();
            int saved = Integer.parseInt(no.substring(no.lastIndexOf('-') + 1));
            if (saved >= counter) {
                counter = saved + 1;
            }
        } catch (NumberFormatException e) {
            // unusual number format: nothing to do, the HashSet still prevents duplicates
        }
    }
}

// ==============================================================
// PART 4 - FILE OPERATIONS: FileHandler (BufferedReader / BufferedWriter)
// ==============================================================

class FileHandler {

    private static final File DATA_DIR = new File("data");
    private static final File EVENTS_FILE = new File(DATA_DIR, "events.txt");
    private static final File REGISTRATIONS_FILE = new File(DATA_DIR, "registrations.txt");

    private static void ensureDataDir() {
        if (!DATA_DIR.exists()) {
            DATA_DIR.mkdirs();
        }
    }

    // All methods are synchronized: the AutoSaver thread and the menu must never write at the same time.

    public static synchronized void saveEvents(List<Event> list) throws IOException {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(EVENTS_FILE))) {
            for (Event e : list) {
                writer.write(e.toFileString());
                writer.newLine();
            }
        }
    }

    public static synchronized ArrayList<Event> loadEvents() {
        ArrayList<Event> list = new ArrayList<>();
        if (!EVENTS_FILE.exists()) {
            return list;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(EVENTS_FILE))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    list.add(Event.fromFileString(line));
                } catch (RuntimeException ex) {
                    System.out.println("Skipped broken event on line " + lineNum + ": " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading events: " + e.getMessage());
        }
        return list;
    }

    public static synchronized void saveRegistrations(List<Registration> list) throws IOException {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(REGISTRATIONS_FILE))) {
            for (Registration r : list) {
                writer.write(r.toFileString());
                writer.newLine();
            }
        }
    }

    public static synchronized ArrayList<Registration> loadRegistrations(EventManager eventManager) {
        ArrayList<Registration> list = new ArrayList<>();
        if (!REGISTRATIONS_FILE.exists()) {
            return list;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(REGISTRATIONS_FILE))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    String[] parts = line.split("\\|", -1);
                    if (parts.length != 6 && parts.length != 7) {
                        throw new IllegalArgumentException("wrong number of fields");
                    }
                    int eventId = Integer.parseInt(parts[4].trim());
                    Event event = eventManager.findEventById(eventId);
                    if (event == null) {
                        System.out.println("Skipped registration on line " + lineNum
                                + " (event ID " + eventId + " does not exist): " + line);
                        continue;
                    }
                    list.add(Registration.fromFileString(line, event));
                } catch (RuntimeException ex) {
                    System.out.println("Skipped broken registration on line " + lineNum + ": " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading registrations: " + e.getMessage());
        }
        return list;
    }

    public static synchronized void writeSummary(Event event, String text) throws IOException {
        ensureDataDir();
        File file = new File(DATA_DIR, "summary_event_" + event.getEventID() + ".txt");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(text);
        }
    }
}

// ==============================================================
// PART 5 - THREADS: AttendanceMonitor and AutoSaver (bonus)
// ==============================================================

class AttendanceMonitor implements Runnable {

    private volatile boolean running = true;

    private EventManager eventManager;
    private RegistrationManager registrationManager;

    // Remembers the last report per event ID, so we only print when something changed.
    private HashMap<Integer, String> lastReport = new HashMap<>();

    public AttendanceMonitor(EventManager eventManager, RegistrationManager registrationManager) {
        this.eventManager = eventManager;
        this.registrationManager = registrationManager;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {
            List<Event> events = eventManager.getAll();

            for (Event event : events) {
                int registered = registrationManager.countRegistered(event.getEventID());
                int present = registrationManager.countPresent(event.getEventID());

                String report = "Registered: " + registered + ", Present: " + present;
                if (registered >= event.getCapacity()) {
                    report += " - EVENT FULL!";
                }

                if (!report.equals(lastReport.get(event.getEventID()))) {
                    System.out.println("\n[Monitor] " + event.getEventName() + " -> " + report);
                    lastReport.put(event.getEventID(), report);
                }
            }

            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                running = false;
                Thread.currentThread().interrupt();
            }
        }
    }
}

class AutoSaver implements Runnable {

    private volatile boolean running = true;
    private Runnable saveAction;

    public AutoSaver(Runnable saveAction) {
        this.saveAction = saveAction;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(30000);
                if (running) {
                    saveAction.run();
                    System.out.println("\n[AutoSave] Records saved.");
                }
            } catch (InterruptedException e) {
                running = false;
                Thread.currentThread().interrupt();
            } catch (RuntimeException e) {
                System.out.println("\n[AutoSave] Error saving records: " + e.getMessage());
            }
        }
    }
}

// ==============================================================
// PART 6 - SUMMARY + INPUT HELPERS
// ==============================================================

class SummaryGenerator {
    public static String build(Event event, RegistrationManager registrationManager) {
        int eventId = event.getEventID();
        int total = registrationManager.countRegistered(eventId);
        int present = registrationManager.countPresent(eventId);
        int absent = total - present;

        StringBuilder sb = new StringBuilder();
        sb.append("========== ATTENDANCE SUMMARY ==========\n");
        sb.append("Event      : ").append(event.getEventName()).append("\n");
        sb.append("Date       : ").append(event.getEventDate()).append("\n");
        sb.append("Venue      : ").append(event.getVenue()).append("\n");
        sb.append("Registered : ").append(total).append(" / ").append(event.getCapacity()).append("\n");
        sb.append("Present    : ").append(present).append("\n");
        sb.append("Absent     : ").append(absent).append("\n");

        // Bonus: attendance percentage (zero-registered check avoids dividing by zero)
        if (total == 0) {
            sb.append("Attendance : 0.0% (no registered participants)\n");
        } else {
            double percent = (present * 100.0) / total;
            sb.append("Attendance : ").append(String.format("%.1f", percent)).append("%\n");
        }

        // Bonus: names of absent people
        sb.append("Absent participants:\n");
        boolean anyAbsent = false;
        for (Registration r : registrationManager.getForEvent(eventId)) {
            if (!r.isCheckedIn()) {
                sb.append("  - ").append(r.getParticipant().getFullName())
                  .append(" (").append(r.getRegNo()).append(")\n");
                anyAbsent = true;
            }
        }
        if (!anyAbsent) {
            sb.append("  (none)\n");
        }
        sb.append("========================================\n");
        return sb.toString();
    }
}

class InputHelper {

    public static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number. Try again.");
            }
        }
    }

    public static String readText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Please enter something. It cannot be empty.");
        }
    }

    /** Asks until the answer is a whole number. Anything else throws InputMismatchException, which is caught here. */
    public static String readDigits(Scanner scanner, String prompt, String label) {
        while (true) {
            String input = readText(scanner, prompt);
            try {
                return Validation.requireDigitsOnly(input, label);
            } catch (InputMismatchException | IllegalArgumentException e) {
                System.out.println(e.getMessage() + " Try again.");
            }
        }
    }

    //Asks until the answer is letters only. A number in the answer throws InputMismatchException, which is caught here.
    public static String readLetters(Scanner scanner, String prompt, String label) {
        while (true) {
            String input = readText(scanner, prompt);
            try {
                return Validation.requireLettersOnly(input, label);
            } catch (InputMismatchException | IllegalArgumentException e) {
                System.out.println(e.getMessage() + " Try again.");
            }
        }
    }

    public static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            int number = readInt(scanner, prompt);
            if (number > 0) {
                return number;
            }
            System.out.println("Number must be greater than zero. Try again.");
        }
    }
}