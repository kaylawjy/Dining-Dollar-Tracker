import java.io.FileNotFoundException;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) throws FileNotFoundException {
        User testUser = new User("kayla", "dining123", 180.0,
                LocalDate.of(2026, 12, 20));

        FileManager fileManager = new FileManager();
        fileManager.saveUser(testUser);
        User loaded = fileManager.loadUser("kayla");
        System.out.println(loaded.getBalance());
        System.out.println(loaded.getLastLogin());

    }


}

