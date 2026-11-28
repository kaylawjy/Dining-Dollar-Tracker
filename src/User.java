import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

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

    public void updateWeeklyBudget() {
        // compare the mondays of this and last week to check if a new week has passed since log in
        // logic is that if this week's Monday is later than last's, that means a new week has started since last log in
        LocalDate thisMonday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate lastMonday = lastLoginTime.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        if (thisMonday.isAfter(lastMonday)) {
            // count calendar weeks left, including current one
            int weeksLeft = 0;
            LocalDate current = thisMonday;
            while (!current.isAfter(semEndDate)) {
                weeksLeft++;
                current = current.plusWeeks(1);
            }
            // only recalculate while the semester is still running
            // this avoids dividing by 0 when semester is over
            if (weeksLeft > 0) {
                weeklyBudget = balance / weeksLeft;
                remainingBudget = weeklyBudget;
            }
        }
        lastLoginTime = LocalDate.now();
    }

    public void trackSpending(double expense) {
        balance = balance - expense;
        remainingBudget = remainingBudget - expense;
    }

    // resets the account for a new semester
    public void startNewSemester(double newBalance, LocalDate newEndDate) {
        balance = newBalance;
        semEndDate = newEndDate;
        weeklyBudget = 0.0;
        remainingBudget = 0.0;
        // lastLoginTime is set a week back like in sign-up constructor so updateWeeklyBudget recalculates right away
        lastLoginTime = LocalDate.now().minusWeeks(1);
    }

}
