package hu.unideb.inf.pt.corridorclash;

import hu.unideb.inf.pt.corridorclash.cli.CommandShell;

import java.nio.file.Path;

/**
 * Entry point of Corridor Clash (BPI1116 project work).
 * Author: Abdramane Abakar Goudja, Neptun QDYO46.
 */
public final class App {

    private App() {
    }

    /**
     * Starts the command shell. Optional first argument is a level file to load.
     *
     * @param args optional {@code path/to/level.json}
     * @throws Exception on I/O error
     */
    public static void main(String[] args) throws Exception {
        Path db = Path.of("data", "corridorclash");
        CommandShell shell = new CommandShell(db);
        if (args.length >= 1) {
            shell.dispatch("load " + args[0], System.out);
        }
        shell.run(System.in, System.out);
    }
}
