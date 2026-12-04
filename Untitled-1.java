import java.util.*;

class Main_Menu {
    private Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Main_Menu menu = new Main_Menu();
        menu.showMenu();
    }

    public void showMenu() {
        int choice;

        do {
            // Main menu
            System.out.println("Welcome to the School Event Registration and Attendance System");
            System.out.println("Please select an option:");
            System.out.println("1. Register participant");
            System.out.println("2. Record Attendance");
            System.out.println("3. View Participants");
            System.out.println("4. Attendance Summary");
            System.out.println("5. Save Records");
            System.out.println("6. Exit");

            choice = scanner.nextInt();
            scanner.nextLine();
        } while (choice != 6);
    }
}
