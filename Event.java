public class Event {
    private static int nextEventID = 1;


    private int eventID;
    private String eventName;
    private String eventDate;
    private String venue;

    public Event(int eventID, String eventName,
                 String eventDate, String venue) {
        this.eventID = eventID;
        this.eventName = eventName;
        this.eventDate = eventDate;
        this.venue = venue;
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

    public void displayEvent() {
        System.out.println("Event ID: " + eventID);
        System.out.println("Event Name: " + eventName);
        System.out.println("Event Date: " + eventDate);
        System.out.println("Venue: " + venue);

    }
    public void setEventID(int eventID) {
        this.eventID = eventID;
    }
}