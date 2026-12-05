import java.util.*;
import java.io.*;

class Event {
    private String eventName;
    private int capacity;

    public Event(String eventName, int capacity) {
        this.eventName = eventName;
        this.capacity = capacity;
    }

    public String getEventName() {
        return eventName;
    }

    public int getCapacity() {
        return capacity;
    }
}

class EventManager {
    private List<Event> events = new ArrayList<>();

    public void addEvent(Event event) {
        events.add(event);
    }

    public List<Event> getAll() {
        return new ArrayList<>(events);
    }
}

class RegistrationManager {
    private Map<String, Set<String>> registered = new HashMap<>();
    private Map<String, Set<String>> present = new HashMap<>();

    public void register(Event event, String name) {
        registered.computeIfAbsent(
            event.getEventName(), k -> new HashSet<>()
        ).add(name);
    }

    public void markPresent(Event event, String name) {
        present.computeIfAbsent(
            event.getEventName(), k -> new HashSet<>()
        ).add(name);
    }

    public int countRegistered(Event event) {
        return registered.getOrDefault(
            event.getEventName(), Collections.emptySet()
        ).size();
    }

    public int countPresent(Event event) {
        return present.getOrDefault(
            event.getEventName(), Collections.emptySet()
        ).size();
    }
}

class AttendanceMonitor implements Runnable {

    private volatile boolean running = true;

    private EventManager eventManager;
    private RegistrationManager registrationManager;

    private HashMap<String, String> lastReport = new HashMap<>();

    public AttendanceMonitor(EventManager eventManager,
                             RegistrationManager registrationManager) {
        this.eventManager = eventManager;
        this.registrationManager = registrationManager;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {

        while (running) {

            List<Event> events;

            synchronized (eventManager) {
                events = new ArrayList<>(eventManager.getAll());
            }

            for (Event event : events) {

                int registered;
                int present;

                synchronized (registrationManager) {
                    registered = registrationManager.countRegistered(event);
                    present = registrationManager.countPresent(event);
                }

                String report = "Registered: " + registered
                        + ", Present: " + present;

                if (registered >= event.getCapacity()) {
                    report += " - EVENT FULL!";
                }

                String eventName = event.getEventName();

                if (!report.equals(lastReport.get(eventName))) {
                    System.out.println(eventName + ": " + report);
                    lastReport.put(eventName, report);
                }
            }

            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                running = false;
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("Attendance Monitor stopped.");
    }
}

public class Main {

    public static void main(String[] args) {

        EventManager eventManager = new EventManager();
        RegistrationManager registrationManager = new RegistrationManager();

        Event event = new Event("ICT Seminar", 3);

        eventManager.addEvent(event);

        registrationManager.register(event, "Mark");
        registrationManager.register(event, "John");

        registrationManager.markPresent(event, "Mark");

        AttendanceMonitor monitor =
            new AttendanceMonitor(eventManager, registrationManager);

        Thread thread = new Thread(monitor);
        thread.start();

        try {
            Thread.sleep(7000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        monitor.stop();
        thread.interrupt();

        try {
            thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
