import java.util.ArrayList;

public class EventManager {
    private ArrayList<Event> events = new ArrayList<>();

    public synchronized void addEvent(Event event) {
        events.add(event);
    }

    public synchronized Event findEventById(String eventId) {
        for (Event e : events) {
            if (e.getEventId().equals(eventId)) {
                return e;
            }
        }
        return null;
    }

    public synchronized ArrayList<Event> getAll() {
        return new ArrayList<>(events); // Return a copy to prevent external modification
    }
}
