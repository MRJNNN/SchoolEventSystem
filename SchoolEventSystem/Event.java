
package schooleventsystem;

public class Event {

    private static int nextEventID = 1;

    private final int eventID;
    private String eventName;
    private String eventDate;
    private String venue;
    private int capacity;

    // Creates a new event with an automatically generated ID.
    public Event(String eventName, String eventDate,
                 String venue, int capacity) {

        this(nextEventID, eventName, eventDate, venue, capacity);
    }

    // Creates an event using an existing ID when loading records.
    public Event(int eventID, String eventName, String eventDate,
                 String venue, int capacity) {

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

    // Returns the event ID.
    public int getEventID() {
        return eventID;
    }

    // Returns the event name.
    public String getEventName() {
        return eventName;
    }

    // Returns the event date.
    public String getEventDate() {
        return eventDate;
    }

    // Returns the event venue.
    public String getVenue() {
        return venue;
    }

    // Returns the event capacity.
    public int getCapacity() {
        return capacity;
    }

    // Updates the event name after validation.
    public void setEventName(String eventName) {
        if (eventName == null || eventName.trim().isEmpty()) {
            throw new IllegalArgumentException("Event name cannot be empty.");
        }
        this.eventName = eventName.trim();
    }

    // Updates the event date after validation.
    public void setEventDate(String eventDate) {
        if (eventDate == null || eventDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Event date cannot be empty.");
        }
        this.eventDate = eventDate.trim();
    }

    // Updates the venue after validation.
    public void setVenue(String venue) {
        if (venue == null || venue.trim().isEmpty()) {
            throw new IllegalArgumentException("Venue cannot be empty.");
        }
        this.venue = venue.trim();
    }

    // Updates the event capacity after validation.
    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }
        this.capacity = capacity;
    }

    // Converts the event into a line for file storage.
    public String toFileString() {
        return eventID + "|" + eventName + "|" + eventDate
                + "|" + venue + "|" + capacity;
    }

    // Rebuilds an event from a saved text line.
    public static Event fromFileString(String line) {
        String[] data = line.split("\\|", -1);

        if (data.length != 5) {
            throw new IllegalArgumentException("Invalid event record.");
        }

        return new Event(
                Integer.parseInt(data[0]),
                data[1],
                data[2],
                data[3],
                Integer.parseInt(data[4])
        );
    }

    // Returns readable event information.
    @Override
    public String toString() {
        return "Event ID: " + eventID
                + "\nEvent Name: " + eventName
                + "\nEvent Date: " + eventDate
                + "\nVenue: " + venue
                + "\nCapacity: " + capacity;
    }
}

