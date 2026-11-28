import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.Scanner;

public class FileManager {

    private static final String USER_FOLDER = "data/users";

    private String getFilePath(String username) {
        File folder = new File(USER_FOLDER);
        String filepath = folder + "/" + username + ".txt";
        return filepath;
    }

    // throws instead of catching exception so the UI class can decide how to show the error message
    public void saveUser(User user) throws FileNotFoundException {
        File folder = new File(USER_FOLDER);
        // Create the users folder if it doesnt exist yet because data/ is
        // gitignored so it wont exist on a fresh clone
        folder.mkdirs();
        String filepath = getFilePath(user.getUsername());
        PrintWriter writer = new PrintWriter(filepath);
        // data must be in this exact order because thats the order loadUser uses
        writer.println(user.getUsername());
        writer.println(user.getPassword());
        writer.println(user.getBalance());
        writer.println(user.getWeeklyBudget());
        writer.println(user.getRemainingBudget());
        writer.println(user.getLastLogin());
        writer.println(user.getSemEndDate());
        writer.close();
    }


    public User loadUser(String username) throws FileNotFoundException {
        String filepath = getFilePath(username);
        Scanner reader = new Scanner(new File(filepath));
        // skip username line without storing in variable because the
        // input is the username so we already know the username
        reader.nextLine();
        String password = reader.nextLine();
        double balance = Double.parseDouble(reader.nextLine());
        double weeklyBudget = Double.parseDouble(reader.nextLine());
        double remainingBudget = Double.parseDouble(reader.nextLine());
        LocalDate lastLogin = LocalDate.parse(reader.nextLine());
        LocalDate semEndDate = LocalDate.parse(reader.nextLine());
        reader.close();
        User user = new User(username, password, balance, weeklyBudget, remainingBudget, lastLogin, semEndDate);
        return user;

    }

    // used to check for existing usernames in sign up
    public boolean userExists(String username) {
        String filepath = getFilePath(username);
        File userFile = new File(filepath);
        return userFile.exists();
    }
}
