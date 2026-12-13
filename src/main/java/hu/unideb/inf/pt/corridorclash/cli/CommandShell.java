package hu.unideb.inf.pt.corridorclash.cli;

import hu.unideb.inf.pt.corridorclash.editor.BoardEditor;
import hu.unideb.inf.pt.corridorclash.engine.AsciiBoardRenderer;
import hu.unideb.inf.pt.corridorclash.engine.DefaultLayouts;
import hu.unideb.inf.pt.corridorclash.engine.GameEngine;
import hu.unideb.inf.pt.corridorclash.engine.GameState;
import hu.unideb.inf.pt.corridorclash.engine.TurnResult;
import hu.unideb.inf.pt.corridorclash.log.GameLogger;
import hu.unideb.inf.pt.corridorclash.model.Coordinate;
import hu.unideb.inf.pt.corridorclash.model.Direction;
import hu.unideb.inf.pt.corridorclash.model.ExitPortal;
import hu.unideb.inf.pt.corridorclash.model.Move;
import hu.unideb.inf.pt.corridorclash.model.Player;
import hu.unideb.inf.pt.corridorclash.model.Vehicle;
import hu.unideb.inf.pt.corridorclash.persist.BoardFormatFactory;
import hu.unideb.inf.pt.corridorclash.persist.JdbcBoardRepository;
import hu.unideb.inf.pt.corridorclash.persist.SavedBoard;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Command-line board editor and duel loop.
 */
public final class CommandShell {
    private final BoardEditor editor;
    private final AsciiBoardRenderer renderer = new AsciiBoardRenderer();
    private final BoardFormatFactory formats = new BoardFormatFactory();
    private final JdbcBoardRepository repository;
    private GameEngine game;
    private final GameLogger gameLogger = new GameLogger("corridorclash");

    /**
     * Builds the shell with an H2 file database.
     *
     * @param dbFile H2 file without suffix
     */
    public CommandShell(Path dbFile) {
        this.editor = new BoardEditor(DefaultLayouts.corridorDuel());
        this.repository = new JdbcBoardRepository(dbFile);
    }

    /**
     * Reads commands until {@code quit}.
     *
     * @param in  input
     * @param out output
     * @throws IOException on read error
     */
    public void run(InputStream in, PrintStream out) throws IOException {
        banner(out);
        out.println(renderer.render(editor.board()));
        out.println("Type 'help' for commands. Human always starts when you 'play'.");
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        while (true) {
            out.print(prompt());
            out.flush();
            String line = reader.readLine();
            if (line == null) {
                break;
            }
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            try {
                if (!dispatch(line, out)) {
                    break;
                }
            } catch (RuntimeException ex) {
                out.println("! " + ex.getMessage());
            }
        }
    }

    /**
     * Executes one command line (used by tests).
     *
     * @param line command
     * @param out  output
     * @return false when the session should end
     */
    public boolean dispatch(String line, PrintStream out) {
        String[] p = line.trim().split("\\s+");
        String cmd = p[0].toLowerCase(Locale.ROOT);
        return switch (cmd) {
            case "help", "?" -> {
                help(out);
                yield true;
            }
            case "show", "print", "board" -> {
                out.println(renderer.render(currentBoard()));
                yield true;
            }
            case "new" -> {
                int rows = p.length >= 3 ? Integer.parseInt(p[1]) : 6;
                int cols = p.length >= 3 ? Integer.parseInt(p[2]) : 12;
                editor.resize(rows, cols);
                game = null;
                out.println("Empty " + rows + "x" + cols + " board. Add HERO_A and HERO_B before play.");
                yield true;
            }
            case "default" -> {
                editor.replace(DefaultLayouts.corridorDuel());
                game = null;
                out.println("Loaded built-in corridor duel.");
                out.println(renderer.render(editor.board()));
                yield true;
            }
            case "load" -> {
                require(p, 2, "load <file.txt|xml|json>");
                editor.replace(formats.codec(p[1]).load(Path.of(p[1])));
                game = null;
                out.println("Loaded " + p[1]);
                out.println(renderer.render(editor.board()));
                yield true;
            }
            case "save" -> {
                require(p, 2, "save <file.txt|xml|json>");
                formats.codec(p[1]).save(editor.board(), Path.of(p[1]));
                out.println("Wrote " + p[1]);
                yield true;
            }
            case "savedb", "save-db" -> {
                require(p, 2, "savedb <name> [txt|xml|json]");
                String fmt = p.length >= 3 ? p[2] : "json";
                SavedBoard row = repository.save(p[1], editor.board(), fmt);
                out.println("Stored in H2 id=" + row.id() + " name=" + row.name() + " format=" + row.format());
                yield true;
            }
            case "listdb", "list-db" -> {
                List<SavedBoard> rows = repository.list();
                if (rows.isEmpty()) {
                    out.println("(no boards in SQL yet)");
                }
                for (SavedBoard row : rows) {
                    out.printf("  #%d  %s  %dx%d  %s  %s%n",
                            row.id(), row.name(), row.rows(), row.cols(), row.format(), row.createdAt());
                }
                yield true;
            }
            case "loaddb", "load-db" -> {
                require(p, 2, "loaddb <id-or-name>");
                SavedBoard row = parseId(p[1])
                        .flatMap(repository::findById)
                        .or(() -> repository.findByName(p[1]))
                        .orElseThrow(() -> new IllegalArgumentException("No SQL board " + p[1]));
                editor.replace(repository.toBoard(row));
                game = null;
                out.println("Loaded SQL board #" + row.id() + " " + row.name());
                out.println(renderer.render(editor.board()));
                yield true;
            }
            case "deletedb" -> {
                require(p, 2, "deletedb <id>");
                boolean ok = repository.delete(Long.parseLong(p[1]));
                out.println(ok ? "Deleted." : "No such id.");
                yield true;
            }
            case "add" -> {
                require(p, 5, "add <id> <H|V> <length> <square> [HERO_A|HERO_B|OBSTACLE]");
                Vehicle v = new Vehicle(
                        p[1],
                        Integer.parseInt(p[3]),
                        BoardEditor.parseOrientation(p[2]),
                        Coordinate.parse(p[4]).col(),
                        Coordinate.parse(p[4]).row(),
                        BoardEditor.parseRole(p.length >= 6 ? p[5] : "OBSTACLE")
                );
                editor.addVehicle(v);
                out.println("Added " + v);
                yield true;
            }
            case "remove", "rm" -> {
                require(p, 2, "remove <id>");
                editor.removeVehicle(p[1]);
                out.println("Removed " + p[1]);
                yield true;
            }
            case "put" -> {
                require(p, 3, "put <id> <square>");
                editor.moveVehicle(p[1], Coordinate.parse(p[2]));
                out.println("Moved " + p[1] + " to " + p[2]);
                yield true;
            }
            case "exit-a", "exita" -> {
                require(p, 2, "exit-a EAST@3");
                editor.setExit(true, ExitPortal.parse(p[1]));
                out.println("Hero A exit " + p[1]);
                yield true;
            }
            case "exit-b", "exitb" -> {
                require(p, 2, "exit-b WEST@4");
                editor.setExit(false, ExitPortal.parse(p[1]));
                out.println("Hero B exit " + p[1]);
                yield true;
            }
            case "undo" -> {
                String lab = editor.undo();
                out.println(lab == null ? "Nothing to undo." : "Undo " + lab);
                yield true;
            }
            case "redo" -> {
                String lab = editor.redo();
                out.println(lab == null ? "Nothing to redo." : "Redo " + lab);
                yield true;
            }
            case "play" -> {
                startGame(out);
                yield true;
            }
            case "moves" -> {
                listMoves(out);
                yield true;
            }
            case "move" -> {
                require(p, 4, "move <id> <dir> <steps>");
                humanMove(p, out);
                yield true;
            }
            case "machine", "ai" -> {
                machineMove(out);
                yield true;
            }
            case "auto" -> {
                int n = p.length >= 2 ? Integer.parseInt(p[1]) : 1;
                for (int i = 0; i < n && game != null && game.state() == GameState.IN_PROGRESS; i++) {
                    if (game.current() == Player.MACHINE) {
                        machineMove(out);
                    } else {
                        out.println("Human to move — use 'move'.");
                        break;
                    }
                }
                yield true;
            }
            case "quit", "exit" -> {
                out.println("Bye.");
                yield false;
            }
            default -> throw new IllegalArgumentException("Unknown command '" + cmd + "'. Try help.");
        };
    }

    private void startGame(PrintStream out) {
        editor.board().validateIntegrity();
        game = new GameEngine(editor.board());
        game.addListener(gameLogger);
        out.println("=== DUEL START — Human (A) vs Machine (B, random legal move) ===");
        out.println(renderer.render(game.board()));
        listMoves(out);
    }

    private void humanMove(String[] p, PrintStream out) {
        if (game == null || game.state() != GameState.IN_PROGRESS) {
            throw new IllegalStateException("Type 'play' first.");
        }
        if (game.current() != Player.HUMAN) {
            throw new IllegalStateException("Machine to move — type 'machine'.");
        }
        boolean exit = Arrays.stream(p).anyMatch(s -> s.equalsIgnoreCase("exit"));
        Move move = new Move(p[1], Direction.parse(p[2]), Integer.parseInt(p[3]), exit);
        if (!exit) {
            move = game.legalMoves().stream()
                    .filter(m -> m.vehicleId().equalsIgnoreCase(p[1])
                            && m.direction() == Direction.parse(p[2])
                            && m.steps() == Integer.parseInt(p[3]))
                    .findFirst()
                    .orElse(move);
        }
        TurnResult r = game.play(move);
        afterTurn(out, r);
    }

    private void machineMove(PrintStream out) {
        if (game == null || game.state() != GameState.IN_PROGRESS) {
            throw new IllegalStateException("Type 'play' first.");
        }
        if (game.current() != Player.MACHINE) {
            throw new IllegalStateException("Human to move — type 'move'.");
        }
        TurnResult r = game.playMachine();
        afterTurn(out, r);
    }

    private void afterTurn(PrintStream out, TurnResult r) {
        if (r.move() != null) {
            out.println(r.player() + " -> " + r.move().toCommand());
        }
        out.println(renderer.render(currentBoard()));
        if (r.state() == GameState.FINISHED) {
            out.println("*** WINNER: " + r.winner().orElse(null) + " ***");
        } else if (r.state() == GameState.DRAW) {
            out.println("*** DRAW ***");
        } else if (game.current() == Player.MACHINE) {
            out.println("Machine to move — type 'machine' (or 'auto').");
        } else {
            out.println("Human to move — type 'move <id> <dir> <steps>'.");
            listMoves(out);
        }
    }

    private void listMoves(PrintStream out) {
        if (game == null) {
            out.println("Start a duel with 'play' to list legal slides.");
            return;
        }
        var legal = game.legalMoves();
        out.println("Legal slides (" + legal.size() + "):");
        int i = 1;
        for (Move m : legal) {
            out.printf("  %2d. %s%n", i++, m.toCommand());
        }
    }

    private hu.unideb.inf.pt.corridorclash.model.Board currentBoard() {
        return game == null ? editor.board() : game.board();
    }

    private String prompt() {
        if (game != null && game.state() == GameState.IN_PROGRESS) {
            return game.current() == Player.HUMAN ? "human> " : "machine> ";
        }
        return "editor> ";
    }

    private void banner(PrintStream out) {
        out.println("""
                ==========================================================
                  CORRIDOR CLASH  —  Two-player Rush Hour
                  BPI1116  |  Abdramane Abakar Goudja  |  Neptun QDYO46
                  Human Hero A (>> east) vs Machine Hero B (west <<)
                ==========================================================
                """);
    }

    private void help(PrintStream out) {
        out.println("""
                EDITOR
                  show                         draw the grid
                  default                      6x12 built-in puzzle
                  new <rows> <cols>            empty board
                  load <file.txt|xml|json>
                  save <file.txt|xml|json>
                  savedb <name> [json|xml|txt] store in local H2 SQL
                  listdb                       list SQL boards
                  loaddb <id-or-name>
                  add <id> H|V <len> <sq> [HERO_A|HERO_B|OBSTACLE]
                  remove <id>
                  put <id> <square>            relocate origin (e.g. put C d2)
                  exit-a EAST@3
                  exit-b WEST@4
                  undo / redo

                DUEL  (human first; machine picks a uniformly random legal slide)
                  play
                  moves
                  move <id> <left|right|up|down> <steps>
                  machine                      let the AI play one turn
                  auto                         machine plays if it is its turn

                quit
                """);
    }

    private void require(String[] p, int n, String usage) {
        if (p.length < n) {
            throw new IllegalArgumentException("Usage: " + usage);
        }
    }

    private java.util.Optional<Long> parseId(String raw) {
        try {
            return java.util.Optional.of(Long.parseLong(raw));
        } catch (NumberFormatException e) {
            return java.util.Optional.empty();
        }
    }
}
