import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;

public class RegistrationManager {
    private ArrayList<Registration> registrations = new ArrayList<>();
    private HashSet<String> uniqueKeys = new HashSet<>();
    private HashSet<String> regNumbers = new HashSet<>();
    private int counter = 1;

    public synchronized Registration register(Participant participant, Event event)
            throws DuplicateRegistrationException, EventFullException {
        String key = participant.getId() + "-" + event.getId();

        // (a) If the pair is already in the HashSet, throw DuplicateRegistrationException
        if (!uniqueKeys.add(key)) {
            throw new DuplicateRegistrationException("Student is already registered for this event.");
        }

        // (b) If the event already has as many registrations as its capacity, remove the pair and throw EventFullException
        if (countRegistered(event) >= event.getCapacity()) {
            uniqueKeys.remove(key);
            throw new EventFullException("Event has reached maximum capacity.");
        }

        // (c) Make a new unique number in the style EVT01-0001 (repeat until the HashSet accepts it)
        String regNo;
        do {
            regNo = String.format("%s-%04d", event.getId(), counter++);
        } while (!regNumbers.add(regNo));

        // (d) Create the Registration, add it to the list, and return it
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
        if (reg.isPresent()) {
            throw new DuplicateCheckInException("Registration already checked in: " + regNo);
        }
        reg.markPresent(LocalDateTime.now());
    }

    public synchronized Registration findByRegNo(String regNo) {
        for (Registration r : registrations) {
            if (r.getRegNo().equals(regNo)) {
                return r;
            }
        }
        return null;
    }

    public synchronized int countRegistered(Event event) {
        int count = 0;
        for (Registration r : registrations) {
            if (r.getEvent().getId().equals(event.getId())) {
                count++;
            }
        }
        return count;
    }

    public synchronized int countPresent(Event event) {
        int count = 0;
        for (Registration r : registrations) {
            if (r.getEvent().getId().equals(event.getId()) && r.isPresent()) {
                count++;
            }
        }
        return count;
    }

    public synchronized ArrayList<Registration> getAll() {
        return new ArrayList<>(registrations);
    }

    public synchronized ArrayList<Registration> getForEvent(Event event) {
        ArrayList<Registration> result = new ArrayList<>();
        for (Registration r : registrations) {
            if (r.getEvent().getId().equals(event.getId())) {
                result.add(r);
            }
        }
        return result;
    }

    public synchronized ArrayList<Registration> getPresentForEvent(Event event) {
        ArrayList<Registration> result = new ArrayList<>();
        for (Registration r : registrations) {
            if (r.getEvent().getId().equals(event.getId()) && r.isPresent()) {
                result.add(r);
            }
        }
        return result;
    }

    public synchronized void addLoaded(Registration registration) {
        if (registration != null) {
            registrations.add(registration);
            String key = registration.getParticipant().getId() + "-" + registration.getEvent().getId();
            uniqueKeys.add(key);
            regNumbers.add(registration.getRegNo());
        }
    }
}
