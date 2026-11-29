import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // no argument runs the Swing window
        // "terminal" runs the terminal version
        if (args.length > 0 && args[0].equals("terminal")) {
            new TerminalUI().startMenu();
        } else {
            SwingUtilities.invokeLater(() -> new SwingUI().startMenu());
        }
    }
}

