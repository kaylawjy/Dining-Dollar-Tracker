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
            System.out.println("Select an option");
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

    public void showDashboard(User user) {
        while (true) {
            System.out.println("\n--- DASHBOARD ---");
            System.out.printf("Total balance: $%.2f%n", user.getBalance());
            System.out.printf("Weekly Budget: $%.2f%n", user.getWeeklyBudget());
            System.out.printf("Remaining for this week: $%.2f%n", user.getRemainingBudget());
            if (user.getRemainingBudget() < 0) {
                System.out.println("Over budget for the week!");
            }
            System.out.println("1. Log Expense");
            System.out.println("2. Log Out");
            System.out.println("Select an option");
            String choice = input.nextLine();

            if (choice.equals("1")) {
                logExpense(user);
            } else if (choice.equals("2")) {
                return;
            } else {
                System.out.println("Please choose a valid option.");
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

        double balance = askForBalance();
        LocalDate semEndDate = askForEndDate();

        User newUser = new User(username, password, balance, semEndDate);

        // input already checked above, this catches rare system issues
        // like no write permission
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
            // enter new balance and semester end date if semester is over
            // so that the user can keep using their account
            if (LocalDate.now().isAfter(user.getSemEndDate())) {
                System.out.println("Semester Over! Set up next semester.");
                double newBalance = askForBalance();
                LocalDate newEndDate = askForEndDate();
                user.startNewSemester(newBalance, newEndDate);
            }
            // save new login date right after login in case user doesnt log out
            user.updateWeeklyBudget();
            fileManager.saveUser(user);
            showDashboard(user);
        } catch (FileNotFoundException e) {
            System.out.println("ERROR: Incorrect username or password");
        }
    }

    public void logExpense(User user) {
        // check for if user has no dining dollars left
        // without this check user with $0 would get stuck in an error loop once they choose log expense
        if (user.getBalance() <= 0) {
            System.out.println("You have no dining dollars left.");
            return;
        }
        double expense = -1.0;
        while (expense <= 0 || expense > user.getBalance()) {
            System.out.print("Enter amount spent: $");
            try {
                expense = Double.parseDouble(input.nextLine());
                // checks against negative or 0 inputs and expenses greater than balance
                if (expense <= 0) {
                    System.out.println("ERROR: Amount must be greater than $0");
                } else if (expense > user.getBalance()) {
                    System.out.println("ERROR: Expense cannot be greater than balance");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number");
            }
        }

        user.trackSpending(expense);

        try {
            fileManager.saveUser(user);
        } catch (FileNotFoundException e) {
            System.out.println("ERROR: Could not save expense.");
        }
    }

    private double askForBalance() {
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
        return balance;
    }

    private LocalDate askForEndDate() {
        LocalDate semEndDate = null;
        while (semEndDate == null) {
            System.out.print("Semester End Date (yyyy-mm-dd): ");
            try {
                semEndDate = LocalDate.parse(input.nextLine());
                if (semEndDate.isBefore(LocalDate.now())) {
                    System.out.println("ERROR: Date entered has already passed");
                    // reset back to null so the loop still doesnt register a valid date and asks again
                    semEndDate = null;
                }
            } catch (DateTimeParseException e) {
                System.out.println("Please enter a date in the correct format");
            }
        }
        return semEndDate;
    }
}
