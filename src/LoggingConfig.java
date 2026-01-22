import java.io.IOException;
import java.nio.file.Path;
import java.util.logging.*;

public final class LoggingConfig {
    private static boolean initialized = false;

    private LoggingConfig() {}

    public static synchronized void init(Path logFile) {
        if (initialized) return;

        Logger root = Logger.getLogger("");
        root.setLevel(Level.FINE);

        for (Handler h : root.getHandlers()) {
            root.removeHandler(h);
        }

        ConsoleHandler console = new ConsoleHandler();
        console.setLevel(Level.INFO);
        console.setFormatter(new SimpleFormatter());
        root.addHandler(console);

        try {
            FileHandler file = new FileHandler(logFile.toString(), true);
            file.setLevel(Level.FINE);
            file.setFormatter(new SimpleFormatter());
            root.addHandler(file);
        } catch (IOException e) {
            root.log(Level.SEVERE, "Cannot create log file: " + logFile, e);
        }

        initialized = true;
    }
}
