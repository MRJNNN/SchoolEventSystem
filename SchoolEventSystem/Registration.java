/**
 * Registration.java  (PART 1 - OOP)
 *
 * One Registration = ONE student signed up for ONE event.
 * Think of it as a ticket: it has a ticket number (regNo), the student,
 * the event, and a stamp that shows if the student has arrived yet.
 *
 * OOP ideas used here:
 *   - Class and object ........ Registration is the blueprint; each ticket is an object
 *   - Constructor ............. the form you fill in to create a ticket
 *   - Encapsulation (private) . fields are hidden; others use getters
 *   - Methods ................. markPresent, toFileString, fromFileString, toString
 */
public class Registration {

    // ---------- FIELDS (private = locked box) ----------
    private String regNo;               // example: EVT01-0001
    private Participant participant;    // who registered
    private Event event;                // which event they registered for
    private boolean checkedIn = false;  // false = not arrived yet (everyone starts here)
    private String checkInTime = "";    // example: 2025-02-14 08:15 (empty until check-in)

    // ---------- CONSTRUCTOR ----------
    // Creates a new, not-yet-checked-in registration.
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

    // ---------- GETTERS (windows to look inside the box) ----------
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

    public String getCheckInTime() {
        return checkInTime;
    }

    // ---------- ACTION ----------
    // Stamps the ticket: the student is now present, and we remember the time.
    public void markPresent(String time) {
        this.checkedIn = true;
        this.checkInTime = time;
    }

    // ---------- SAVING AND LOADING ----------
    // Turns this registration into ONE line of text for the file.
    // Format: regNo|studentId|fullName|gradeSection|eventID|checkedIn|checkInTime
    // Example: EVT01-0001|2024-001|Ana Cruz|10-Rizal|1|true|2025-02-14 08:15
    public String toFileString() {
        return regNo + "|"
                + participant.getStudentId() + "|"
                + participant.getFullName() + "|"
                + participant.getGradeSection() + "|"
                + event.getEventID() + "|"
                + checkedIn + "|"
                + checkInTime;
    }

    // Rebuilds a Registration from one saved line.
    // The caller (FileHandler) reads the event ID from the line first, finds that
    // Event, and passes it in here. That is why "event" is a parameter.
    public static Registration fromFileString(String line, Event event) {
        // The -1 keeps empty pieces (an empty check-in time at the end of the line).
        String[] parts = line.split("\\|", -1);

        Participant participant = new Participant(parts[1], parts[2], parts[3]);
        Registration registration = new Registration(parts[0], participant, event);

        if (parts[5].equals("true")) {
            registration.markPresent(parts[6]);
        }
        return registration;
    }

    // ---------- READABLE TEXT ----------
    // Used when we print a registration on the screen.
    // Example: EVT01-0001 | Ana Cruz (10-Rizal) | PRESENT (2025-02-14 08:15)
    @Override
    public String toString() {
        String status = checkedIn ? "PRESENT (" + checkInTime + ")" : "absent";
        return regNo + " | " + participant.getFullName()
                + " (" + participant.getGradeSection() + ") | " + status;
    }
}
