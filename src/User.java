import java.time.LocalDate;

public class User {
    private String username;
    private String password;
    private double balance;
    private double weeklyBudget;
    private double remainingBudget;
    private LocalDate lastLoginTime;
    private LocalDate semEndDate;

    // Constructor for new users
    public User(String username, String password, double balance, LocalDate semEndDate) {
        this.username = username;
        this.password = password;
        this.balance = balance;
        this.weeklyBudget = 0.0;
        this.remainingBudget = 0.0;
        // starting last login time is set to one week ago so that a Monday always falls
        // between the last login and today, which makes the first login calculate the weekly budget
        this.lastLoginTime = LocalDate.now().minusWeeks(1);
        this.semEndDate = semEndDate;
    }

    // Constructor for returning users (get data from their file)
    public User(String username, String password, double balance, double weeklyBudget, double remainingBudget,
                LocalDate lastLoginTime, LocalDate semEndDate) {
        this.username = username;
        this.password = password;
        this.balance = balance;
        this.weeklyBudget = weeklyBudget;
        this.remainingBudget = remainingBudget;
        this.lastLoginTime = lastLoginTime;
        this.semEndDate = semEndDate;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public double getBalance() {
        return balance;
    }

    public double getWeeklyBudget() {
        return weeklyBudget;
    }

    public double getRemainingBudget() {
        return remainingBudget;
    }

    public LocalDate getLastLogin() {
        return lastLoginTime;
    }

    public LocalDate getSemEndDate() {
        return semEndDate;
    }

}
