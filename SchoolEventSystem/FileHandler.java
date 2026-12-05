import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

// ===================== Event =====================
class Event {
    private String id;
    private String name;
    private String date;

    public Event() {}

    public Event(String id, String name, String date) {
        this.id = id;
        this.name = name;
        this.date = date;
    }

    public String getId() {
        return id;
    }

    public static Event fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 3) return null;
        return new Event(parts[0].trim(), parts[1].trim(), parts[2].trim());
    }

    public String toFileString() {
        return id + "|" + name + "|" + date;
    }

    @Override
    public String toString() {
        return "Event{id='" + id + "', name='" + name + "', date='" + date + "'}";
    }
}

// ===================== Registration =====================
class Registration {
    private String studentId;
    private String studentName;
    private String eventId;

    public Registration() {}

    public Registration(String studentId, String studentName, String eventId) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.eventId = eventId;
    }

    public static Registration fromFileString(String line, Event event) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 5) return null;
        return new Registration(parts[0].trim(), parts[1].trim(), parts[4].trim());
    }

    public String toFileString() {
        return studentId + "|" + studentName + "|||" + eventId;
    }

    @Override
    public String toString() {
        return "Registration{student='" + studentName + "', eventId='" + eventId + "'}";
    }
}

// ===================== EventManager =====================
class EventManager {
    private ArrayList<Event> events = new ArrayList<>();

    public void setEvents(ArrayList<Event> events) {
        this.events = (events != null) ? events : new ArrayList<>();
    }

    public Event findEventById(String id) {
        if (id == null) return null;
        for (Event e : events) {
            if (e != null && id.equals(e.getId())) {
                return e;
            }
        }
        return null;
    }
}

// ===================== FileHandler =====================
public class FileHandler {

    private static final File DATA_DIR = new File("data");
    private static final File EVENTS_FILE = new File(DATA_DIR, "events.txt");
    private static final File REGISTRATIONS_FILE = new File(DATA_DIR, "registrations.txt");
    private static final File SUMMARY_FILE = new File(DATA_DIR, "summary.txt");

    private static void ensureDataDir() {
        if (!DATA_DIR.exists()) {
            DATA_DIR.mkdirs();
        }
    }

    // SAVE EVENTS
    public static void saveEvents(ArrayList<Event> list) {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(EVENTS_FILE))) {
            if (list != null) {
                for (Event e : list) {
                    if (e == null) continue;
                    writer.write(e.toFileString());
                    writer.newLine();
                }
            }
            System.out.println("Events saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving events: " + e.getMessage());
        }
    }

    // LOAD EVENTS
    public static ArrayList<Event> loadEvents() {
        ArrayList<Event> list = new ArrayList<>();
        if (!EVENTS_FILE.exists()) return list;

        try (BufferedReader reader = new BufferedReader(new FileReader(EVENTS_FILE))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) continue;
                try {
                    Event e = Event.fromFileString(line);
                    if (e != null) {
                        list.add(e);
                    } else {
                        System.out.println("Skipped invalid event on line " + lineNum + ": " + line);
                    }
                } catch (Exception ex) {
                    System.out.println("Skipped broken event on line " + lineNum + ": " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading events: " + e.getMessage());
        }
        return list;
    }

    // SAVE REGISTRATIONS
    public static void saveRegistrations(ArrayList<Registration> list) {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(REGISTRATIONS_FILE))) {
            if (list != null) {
                for (Registration r : list) {
                    if (r == null) continue;
                    writer.write(r.toFileString());
                    writer.newLine();
                }
            }
            System.out.println("Registrations saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving registrations: " + e.getMessage());
        }
    }

    // LOAD REGISTRATIONS
    public static ArrayList<Registration> loadRegistrations(EventManager eventManager) {
        ArrayList<Registration> list = new ArrayList<>();
        if (!REGISTRATIONS_FILE.exists()) return list;
        if (eventManager == null) {
            System.out.println("EventManager is null.");
            return list;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(REGISTRATIONS_FILE))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) continue;

                try {
                    // Format is studentId|studentName|||eventId -> index 4 is eventId
                    String[] parts = line.split("\\|", -1);
                    if (parts.length < 5) {
                        System.out.println("Skipped broken registration on line " + lineNum + ": " + line);
                        continue;
                    }

                    String eventId = parts[4].trim();
                    Event matchingEvent = eventManager.findEventById(eventId);
                    if (matchingEvent == null) {
                        System.out.println("Skipped registration on line " + lineNum + " (missing event ID '" + eventId + "'): " + line);
                        continue;
                    }

                    Registration r = Registration.fromFileString(line, matchingEvent);
                    if (r != null) {
                        list.add(r);
                    } else {
                        System.out.println("Skipped invalid registration on line " + lineNum + ": " + line);
                    }
                } catch (Exception ex) {
                    System.out.println("Skipped broken registration on line " + lineNum + ": " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading registrations: " + e.getMessage());
        }

        return list;
    }

    // WRITE SUMMARY
    public static void writeSummary(String text) {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SUMMARY_FILE))) {
            if (text != null) {
                writer.write(text);
            }
            System.out.println("Summary written successfully.");
        } catch (IOException e) {
            System.out.println("Error writing summary: " + e.getMessage());
        }
    }

    // Quick test method to verify saving, loading, broken lines, and summary writing
    public static void main(String[] args) {
        ArrayList<Event> sampleEvents = new ArrayList<>();
        sampleEvents.add(new Event("EV01", "Science Fair", "2026-12-10"));
        sampleEvents.add(new Event("EV02", "Sports Day", "2026-12-15"));

        saveEvents(sampleEvents);
        ArrayList<Event> loadedEvents = loadEvents();

        EventManager manager = new EventManager();
        manager.setEvents(loadedEvents);

        ArrayList<Registration> sampleRegs = new ArrayList<>();
        sampleRegs.add(new Registration("S101", "Alex Cruz", "EV01"));
        sampleRegs.add(new Registration("S102", "Mia Santos", "EV999")); // Missing event -> skipped on load

        saveRegistrations(sampleRegs);
        ArrayList<Registration> loadedRegs = loadRegistrations(manager);

        writeSummary("Total Events: " + loadedEvents.size() + "\nValid Registrations: " + loadedRegs.size());

        System.out.println("Loaded Events: " + loadedEvents);
        System.out.println("Loaded Registrations: " + loadedRegs);
    }
}
