# Dining-Dollar-Tracker

Program to track and budget your weekly dining dollar spendings

## The problem
Budgeting your dining dollars so that you know how much you can spend without burning through it all mid-semester. This is a problem I want to solve because I find myself mindlessly spending and having to manually calculate if I'm on track in spending my dining dollars.

## How It Works

- Users sign up with a username, password, starting dining dollar balance, and semester end date
- The weekly budget is the balance divided by the number of calendar weeks left in the semester
- The budget is recalculated on the first login after each Monday, so it stays the same all week
- Users log expenses each time they spend, the balance and remaining weekly budget go down, and the dashboard warns when they're over budget for the week
- When the semester ends, the user is asked for a new balance and end date on their next login
- All data is saved to the user's file after every change

![System Diagram](docs/system-diagram.jpg)

## Tech Stack

- **Language:** Java
- **Data Storage:** Local text file storage (`.txt`) stored under `./data/users/`
- **Libraries:**
  - `java.time.LocalDate`, `java.time.DayOfWeek`, `java.time.temporal.TemporalAdjusters` (dates and weekly budget calculations)
  - `java.io.File`, `java.io.PrintWriter`, `java.util.Scanner` (read and writing user files)
  - `javax.swing` (GUI for Swing version)
- **Tools:** IntelliJ IDEA (editor)

## Setup

### Requirements
- Java JDK 17 or newer
- Git

### Install and run
Clone and compile the repository:
```bash
git clone https://github.com/kaylawjy/Dining-Dollar-Tracker.git
cd Dining-Dollar-Tracker
javac -d bin src/*.java
```
A. Run the swing GUI version (Schedule feature)
```bash
java -cp bin Main
```
B. Run the terminal version (MVP)
```bash
java -cp bin Main terminal
```

## Usage

Example terminal session:

```bash
java -cp bin Main terminal

Welcome to Dining Dollar Tracker!
1. Log in
2. Sign up
3. Exit
Select an option
2
Enter Username: kayla
Enter Password: password123
Enter Dining Dollar Balance: $200
Semester End Date (yyyy-mm-dd): 2026-12-20
User Saved!

Welcome to Dining Dollar Tracker!
1. Log in
2. Sign up
3. Exit
Select an option
1
Enter Username: kayla
Enter Password: password123
Welcome back kayla!

--- DASHBOARD ---
Total balance: $200.00
Weekly Budget: $50.00
Remaining for this week: $50.00
1. Log Expense
2. Log Out
Select an option
1
Enter amount spent: $12.50

--- DASHBOARD ---
Total balance: $187.50
Weekly Budget: $50.00
Remaining for this week: $37.50
1. Log Expense
2. Log Out
Select an option
2

Welcome to Dining Dollar Tracker!
1. Log in
2. Sign up
3. Exit
Select an option
3
```

Swing version:

<p>
  <img src="docs/swing-welcome.png" width="30%" />
  <img src="docs/swing-signup.png" width="30%" />
  <img src="docs/swing-dashboard.png" width="30%" />
</p>

### Testing a new week or the end of the semester
Each user's data is stored in `data/users/<username>.txt`, one value per line:

```
username
password
balance
weekly budget
remaining weekly budget
last login date (yyyy-mm-dd)
semester end date (yyyy-mm-dd)
```

- **Simulate a new week:** exit the program, change line 6 to a date in an earlier week, then log in again. The weekly budget is recalculated.
  - To also simulate one fewer week left, also move line 7 one week earlier. This splits the balance over one fewer week.
- **Simulate the semester ending:** change line 7 to a past date, then log in. You'll be asked for a new balance and end date.


## Roadmap
### MVP
- [x] Create User class and implement file saving and reading with error handling
- [x] Write code for user login and registration
- [x] Implement date arithmetic and weekly budget calculations
- [x] Implement expense deduction and update the balance
- [x] Build dashboard that shows account balance and weekly budget
- [x] Menu loop to log expenses
- [x] New semester setup when semester ends
### (Schedule features)
- [x] Make graphical front end in java using Java Swing 
- [ ] Allow users to set certain weeks where they want to allocate more or less dining dollars
- [ ] User preference setting to show warning when more than a certain amount of the weekly budget has been spent too early in the week
- [ ] Undo or edit logged expenses
- [ ] Show spending history

## Demo
[Video walkthrough](https://youtu.be/bAtHvujoHiw)

## Author

Kayla Wijaya, https://github.com/kaylawjy 
