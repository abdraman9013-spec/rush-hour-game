package hu.unideb.inf.pt.corridorclash.log;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Writes every game event to java.util.logging and an in-memory transcript.
 */
public final class GameLogger implements GameEventListener {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss")
            .withZone(ZoneId.systemDefault());

    private final Logger jul;
    private final List<String> transcript = new ArrayList<>();

    /**
     * Configures a logger that also mirrors into {@code logs/corridor-clash.log}.
     *
     * @param name logger name
     */
    public GameLogger(String name) {
        this.jul = Logger.getLogger(name);
        this.jul.setUseParentHandlers(true);
        try {
            Path dir = Path.of("logs");
            Files.createDirectories(dir);
            FileHandler fh = new FileHandler(dir.resolve("corridor-clash.log").toString(), true);
            fh.setFormatter(new SimpleFormatter());
            fh.setLevel(Level.INFO);
            this.jul.addHandler(fh);
        } catch (IOException ignored) {
            // console logging still works
        }
    }

    @Override
    public void onEvent(GameEvent event) {
        String line = FMT.format(event.at()) + "  " + event.message();
        transcript.add(line);
        jul.info(event.message());
        try {
            Files.writeString(Path.of("logs", "games-journal.txt"),
                    line + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
            // best-effort journal
        }
    }

    /**
     * @return copy of recorded lines
     */
    public List<String> transcript() {
        return List.copyOf(transcript);
    }
}
