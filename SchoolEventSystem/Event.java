/**
 * Represents one school event.
 */
public class Event {
    private static int nextEventID = 1;   // auto-increment counter

    private final int eventID;            // never changes after creation
    private String eventName;
    private String eventDate;
    private String venue;
    private int capacity;

    // Used when creating a NEW event: the ID is assigned automatically
    public Event(String eventName, String eventDate, String venue, int capacity) {
        this(nextEventID++, eventName, eventDate, venue, capacity);
    }

    // Used when LOADING from a file: the ID already exists
    public Event(int eventID, String eventName, String eventDate,
                 String venue, int capacity) {
        setEventName(eventName);
        setEventDate(eventDate);
        setVenue(venue);
        setCapacity(capacity);
        this.eventID = eventID;
        // keep the counter ahead of any loaded ID so IDs stay unique
        if (eventID >= nextEventID) {
            nextEventID = eventID + 1;
        }
    }

    // Getters
    public int getEventID()       { return eventID; }
    public String getEventName()  { return eventName; }
    public String getEventDate()  { return eventDate; }
    public String getVenue()      { return venue; }
    public int getCapacity()      { return capacity; }

    // Setters with validation
    public void setEventName(String eventName) {
        if (eventName == null || eventName.trim().isEmpty()) {
            throw new IllegalArgumentException("Event name cannot be empty.");
        }
        this.eventName = eventName.trim();
    }

    public void setEventDate(String eventDate) {
        if (eventDate == null || eventDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Event date cannot be empty.");
        }
        this.eventDate = eventDate.trim();
    }

    public void setVenue(String venue) {
        if (venue == null || venue.trim().isEmpty()) {
            throw new IllegalArgumentException("Venue cannot be empty.");
        }
        this.venue = venue.trim();
    }

    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0.");
        }
        this.capacity = capacity;
    }

    // For saving to events.txt
    public String toFileString() {
        return eventID + "|" + eventName + "|" + eventDate + "|" + venue + "|" + capacity;
    }

    // For loading from events.txt
    public static Event fromFileString(String line) {
        String[] p = line.split("\\|");
        return new Event(Integer.parseInt(p[0]), p[1], p[2], p[3],
                         Integer.parseInt(p[4]));
    }

    @Override
    public String toString() {
        return "Event ID: " + eventID + "\n"
             + "Event Name: " + eventName + "\n"
             + "Event Date: " + eventDate + "\n"
             + "Venue: " + venue + "\n"
             + "Capacity: " + capacity;
    }
}
