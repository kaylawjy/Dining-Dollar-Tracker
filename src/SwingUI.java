import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.GridLayout;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Window version of TerminalUI. Each screen is a panel in one JFrame
// User and FileManager are shared
public class SwingUI {
    private FileManager fileManager = new FileManager();
    private JFrame frame = new JFrame("Dining Dollar Tracker");

    public void startMenu() {
        frame.setSize(450, 300);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        showWelcome();
        frame.setVisible(true);
    }

    private void showWelcome() {
        JPanel panel = new JPanel(new GridLayout(0, 1));
        JButton login = new JButton("Log in");
        JButton signUp = new JButton("Sign up");
        JButton exit = new JButton("Exit");

        signUp.addActionListener(e -> showSignUp());
        exit.addActionListener(e -> frame.dispose());
        login.addActionListener(e -> showLogin());

        panel.add(new JLabel("Welcome to Dining Dollar Tracker!", JLabel.CENTER));
        panel.add(login);
        panel.add(signUp);
        panel.add(exit);
        showScreen(panel);
    }

    //swaps whatever is in the window for a new screen
    private void showScreen(JPanel panel) {
        frame.getContentPane().removeAll();
        frame.add(panel);
        frame.revalidate();
        frame.repaint();
    }

    private void showSignUp() {
        JPanel panel = new JPanel(new GridLayout(0, 2));
        JTextField usernameField = new JTextField();
        JTextField passwordField = new JTextField();
        JTextField balanceField = new JTextField();
        JTextField endDateField = new JTextField();
        JButton signUp = new JButton("Sign Up");
        JButton back = new JButton("Back");
        JLabel status = new JLabel("");

        signUp.addActionListener(e -> {
           if (fileManager.userExists(usernameField.getText())) {
               status.setText("User already exists. Please log in");
               return;
           }
           Double balance = readBalance(balanceField, status);
           if (balance == null) return;
           LocalDate date = readEndDate(endDateField, status);
           if (date == null) return;

           User newUser = new User(usernameField.getText(), passwordField.getText(), balance, date);
           try {
               fileManager.saveUser(newUser);
               JOptionPane.showMessageDialog(frame, "User Saved!");
               showWelcome();
           } catch (FileNotFoundException ex) {
               status.setText("Could not create account.");
           }
        });
        back.addActionListener(e -> showWelcome());

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Balance: $"));
        panel.add(balanceField);
        panel.add(new JLabel("Semester End Date (yyyy-mm-dd):"));
        panel.add(endDateField);
        panel.add(signUp);
        panel.add(back);
        panel.add(status);
        showScreen(panel);
    }

    // returns the balance, or null if the field is invalid
    private Double readBalance(JTextField field, JLabel status) {
        try {
            double balance = Double.parseDouble(field.getText());
            if (balance < 0) {
                status.setText("Balance cannot be negative");
                return null;
            }
            return balance;
        } catch (NumberFormatException ex) {
            status.setText("Balance must be a number");
            return null;
        }
    }

    // returns the end date, or null if the field is invalid
    private LocalDate readEndDate(JTextField field, JLabel status) {
        try {
            LocalDate date = LocalDate.parse(field.getText());
            if (date.isBefore(LocalDate.now())) {
                status.setText("Date entered has already passed");
                return null;
            }
            return date;
        } catch (DateTimeParseException ex) {
            status.setText("Enter a date in the correct format");
            return null;
        }
    }

    private void showLogin() {
        JPanel panel = new JPanel(new GridLayout(0, 2));
        JTextField usernameField = new JTextField();
        JTextField passwordField = new JTextField();
        JButton login = new JButton("Log in");
        JButton back = new JButton("Back");
        JLabel status = new JLabel("");

        login.addActionListener(e -> {
            try {
                User user = fileManager.loadUser(usernameField.getText());
                if (!passwordField.getText().equals(user.getPassword())) {
                    status.setText("Incorrect username or password");
                    return;
                }
                // set up new semester if current semester is over
                if (LocalDate.now().isAfter(user.getSemEndDate())) {
                    showNewSemester(user);
                    return;
                }
                // save new login date right away in case user closes window
                user.updateWeeklyBudget();
                fileManager.saveUser(user);
                showDashboard(user);
            } catch (FileNotFoundException ex) {
                status.setText("Incorrect username or password");
            }
        });
        back.addActionListener(e -> showWelcome());

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(login);
        panel.add(back);
        panel.add(status);
        showScreen(panel);
    }

    private void showDashboard(User user) {
        JPanel panel = new JPanel(new GridLayout(0, 1));
        JTextField expenseField = new JTextField();
        JButton logExpense = new JButton("Log Expense");
        JButton logOut = new JButton("Log Out");
        JLabel status = new JLabel("");

        logExpense.addActionListener(e -> {
            double expense;
            try {
                expense = Double.parseDouble(expenseField.getText());
            } catch (NumberFormatException ex) {
                status.setText("Please enter a number");
                return;
            }
            if (expense <= 0) {
                status.setText("Amount must be greater than $0");
                return;
            }
            if (expense > user.getBalance()) {
                status.setText("Expense cannot be greater than balance");
                return;
            }
            // subtract expense and save
            user.trackSpending(expense);
            try {
                fileManager.saveUser(user);
            } catch (FileNotFoundException ex) {
                status.setText("Could not save expense");
                return;
            }
            // rebuild screen so the new numbers show
            showDashboard(user);
        });
        logOut.addActionListener(e -> showWelcome());

        panel.add(new JLabel(String.format("Total balance: $%.2f", user.getBalance())));
        panel.add(new JLabel(String.format("Weekly budget: $%.2f", user.getWeeklyBudget())));
        panel.add(new JLabel(String.format("Remaining this week: $%.2f", user.getRemainingBudget())));
        if (user.getRemainingBudget() < 0) {
            panel.add(new JLabel("Over budget for the week!"));
        }
        panel.add(new JLabel("Amount spent: $"));
        panel.add(expenseField);
        panel.add(logExpense);
        panel.add(logOut);
        panel.add(status);
        showScreen(panel);
    }

    private void showNewSemester(User user){
        JPanel panel = new JPanel(new GridLayout(0, 2));
        JTextField balanceField = new JTextField();
        JTextField endDateField = new JTextField();
        JButton start = new JButton("Start Semester");
        JLabel status = new JLabel("");

        start.addActionListener(e -> {
            Double balance = readBalance(balanceField, status);
            if (balance == null) return;
            LocalDate endDate = readEndDate(endDateField, status);
            if (endDate == null) return;

            user.startNewSemester(balance, endDate);
            user.updateWeeklyBudget();
            try {
                fileManager.saveUser(user);
                showDashboard(user);
            } catch (FileNotFoundException ex) {
                status.setText("Could not save new semester");
            }
        });

        panel.add(new JLabel("Semester over! Set up new semester"));
        panel.add(new JLabel(""));
        panel.add(new JLabel("Balance: $"));
        panel.add(balanceField);
        panel.add(new JLabel("Semester end date (yyyy-mm-dd):"));
        panel.add(endDateField);
        panel.add(start);
        panel.add(status);
        showScreen(panel);
    }
}
