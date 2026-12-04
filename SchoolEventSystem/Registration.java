import java.util.*;

public class Registration {

    static class Member {
        private final String id;
        private final String name;

        public Member(String id, String name) {
            this.id = id;
            this.name = name;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }
    }

    private static final List<Member> registeredMembers = new ArrayList<>();
    private static final Set<String> registeredIds = new HashSet<>();
    private static final List<String> attendanceLog = new ArrayList<>();
    private static final Set<String> attendedTodayIds = new HashSet<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMainMenu();
            System.out.print("Enter your choice: ");
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1":
                    registerMember(scanner);
                    break;
                case "2":
                    recordAttendance(scanner);
                    break;
                case "3":
                    viewRegisteredMembers();
                    break;
                case "4":
                    viewAttendance();
                    break;
                case "5":
                    running = false;
                    System.out.println("Exiting application. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number from 1 to 5.");
                    break;
            }
            System.out.println();
        }

        scanner.close();
    }

    private static void printMainMenu() {
        System.out.println("===============================");
        System.out.println("          MAIN MENU            ");
        System.out.println("===============================");
        System.out.println("1. Register Member");
        System.out.println("2. Record Attendance");
        System.out.println("3. View Registered Members");
        System.out.println("4. View Attendance Log");
        System.out.println("5. Exit");
        System.out.println("===============================");
    }

    private static void registerMember(Scanner scanner) {
        System.out.print("Enter ID: ");
        String id = scanner.nextLine().trim();

        if (id.isEmpty()) {
            System.out.println("ID cannot be empty.");
            return;
        }

        if (registeredIds.contains(id)) {
            System.out.println("Error: ID '" + id + "' is already registered.");
            return;
        }

        System.out.print("Enter Name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        registeredIds.add(id);
        registeredMembers.add(new Member(id, name));
        System.out.println("Registered '" + name + "' (ID: " + id + ").");
    }

    private static void recordAttendance(Scanner scanner) {
        System.out.print("Enter ID to mark attendance: ");
        String id = scanner.nextLine().trim();

        if (!registeredIds.contains(id)) {
            System.out.println("ID not found. Please register first.");
            return;
        }

        if (attendedTodayIds.contains(id)) {
            System.out.println("Attendance already recorded for ID '" + id + "'.");
            return;
        }

        Member matchedMember = null;
        for (Member member : registeredMembers) {
            if (member.getId().equals(id)) {
                matchedMember = member;
                break;
            }
        }

        attendedTodayIds.add(id);
        String entry = id + " - " + (matchedMember != null ? matchedMember.getName() : "Unknown");
        attendanceLog.add(entry);
        System.out.println("Attendance recorded: " + entry);
    }

    private static void viewRegisteredMembers() {
        System.out.println("--- Registered Members (" + registeredMembers.size() + ") ---");
        if (registeredMembers.isEmpty()) {
            System.out.println("No members registered yet.");
            return;
        }
        for (int i = 0; i < registeredMembers.size(); i++) {
            Member m = registeredMembers.get(i);
            System.out.println((i + 1) + ". [" + m.getId() + "] " + m.getName());
        }
    }

    private static void viewAttendance() {
        System.out.println("--- Attendance Log (" + attendanceLog.size() + ") ---");
        if (attendanceLog.isEmpty()) {
            System.out.println("No attendance recorded yet.");
            return;
        }
        for (int i = 0; i < attendanceLog.size(); i++) {
            System.out.println((i + 1) + ". " + attendanceLog.get(i));
        }
    }
}
