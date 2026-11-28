import java.io.FileNotFoundException;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class TerminalUI {
    private Scanner input = new Scanner(System.in);
    private FileManager fileManager = new FileManager();

    public void startMenu() {
        while (true) {
            System.out.println("\nWelcome to Dining Dollar Tracker!");
            System.out.println("1. Log in");
            System.out.println("2. Sign up");
            System.out.println("3. Exit");
            System.out.println("Please choose a menu option");
            String choice = input.nextLine();

            if (choice.equals("1")) {
                logIn();
            } else if (choice.equals("2")) {
                signUp();
            } else if (choice.equals("3")) {
                return;
            } else {
                System.out.println("Invalid. Please choose a menu option.");
            }
        }
    }

    public void signUp() {
        System.out.print("Enter Username: ");
        String username = input.nextLine();
        if (fileManager.userExists(username)) {
            System.out.println("ERROR: User already exist. Please Login");
            return;
        }

        System.out.print("Enter Password: ");
        String password = input.nextLine();

        double balance = -1.0;
        while (balance < 0) {
            System.out.print("Enter Dining Dollar Balance: $");
            try {
                balance = Double.parseDouble(input.nextLine());
                if (balance < 0) {
                    System.out.println("ERROR: Balance cannot be negative");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number");
            }
        }

        LocalDate semEndDate = null;
        while (semEndDate == null) {
            System.out.print("Semester End Date (yyyy-mm-dd): ");
            try {
                semEndDate = LocalDate.parse(input.nextLine());
                if (semEndDate.isBefore(LocalDate.now())) {
                    System.out.println("ERROR: Date entered has already passed");
                    // reset so the loop can ask again
                    semEndDate = null;
                }
            } catch (DateTimeParseException e) {
                System.out.println("Please enter a date in the correct format");
            }
        }


        User newUser = new User(username, password, balance, semEndDate);

        try {
            fileManager.saveUser(newUser);
            System.out.println("User Saved!");
        } catch (FileNotFoundException e) {
            System.out.println("ERROR: Could not create account. Please try again.");
        }

    }

    public void logIn() {
        System.out.print("Enter Username: ");
        String username = input.nextLine();
        System.out.print("Enter Password: ");
        String password = input.nextLine();

        try {
            User user = fileManager.loadUser(username);
            if (!password.equals(user.getPassword())) {
                System.out.println("ERROR: Incorrect username or password");
                return;
            }
            System.out.println("Welcome back " + username + "!");
            user.updateWeeklyBudget();
            fileManager.saveUser(user);
        } catch (FileNotFoundException e) {
            System.out.println("ERROR: Incorrect username or password");
        }
    }


}
