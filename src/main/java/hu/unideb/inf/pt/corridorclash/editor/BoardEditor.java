package hu.unideb.inf.pt.corridorclash.editor;

import hu.unideb.inf.pt.corridorclash.command.GameCommand;
import hu.unideb.inf.pt.corridorclash.engine.DefaultLayouts;
import hu.unideb.inf.pt.corridorclash.model.Board;
import hu.unideb.inf.pt.corridorclash.model.Coordinate;
import hu.unideb.inf.pt.corridorclash.model.ExitPortal;
import hu.unideb.inf.pt.corridorclash.model.Orientation;
import hu.unideb.inf.pt.corridorclash.model.Vehicle;
import hu.unideb.inf.pt.corridorclash.model.VehicleRole;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

/**
 * Mutates a board through undoable commands.
 */
public final class BoardEditor {
    private Board board;
    private final Deque<GameCommand> undo = new ArrayDeque<>();
    private final Deque<GameCommand> redo = new ArrayDeque<>();

    /**
     * Starts from the default 6×12 duel.
     */
    public BoardEditor() {
        this(DefaultLayouts.corridorDuel());
    }

    /**
     * Starts from an existing board (copied).
     *
     * @param board seed
     */
    public BoardEditor(Board board) {
        this.board = Objects.requireNonNull(board).copy();
    }

    /**
     * @return live board
     */
    public Board board() {
        return board;
    }

    /**
     * Replaces the working board and clears history.
     *
     * @param board new position
     */
    public void replace(Board board) {
        this.board = board.copy();
        undo.clear();
        redo.clear();
    }

    /**
     * Runs a command and records it for undo.
     *
     * @param command action
     */
    public void execute(GameCommand command) {
        command.execute();
        undo.push(command);
        redo.clear();
    }

    /**
     * Undoes the last editor command.
     *
     * @return label, if anything was undone
     */
    public String undo() {
        if (undo.isEmpty()) {
            return null;
        }
        GameCommand c = undo.pop();
        c.undo();
        redo.push(c);
        return c.label();
    }

    /**
     * Redoes the last undone command.
     *
     * @return label
     */
    public String redo() {
        if (redo.isEmpty()) {
            return null;
        }
        GameCommand c = redo.pop();
        c.execute();
        undo.push(c);
        return c.label();
    }

    /**
     * Adds a vehicle.
     *
     * @param vehicle piece
     */
    public void addVehicle(Vehicle vehicle) {
        Board snapshot = board.copy();
        execute(new SnapshotCommand("add " + vehicle.id(), snapshot, () -> board.add(vehicle)));
    }

    /**
     * Removes a vehicle.
     *
     * @param id identifier
     */
    public void removeVehicle(String id) {
        Board snapshot = board.copy();
        execute(new SnapshotCommand("remove " + id, snapshot, () -> board.remove(id)));
    }

    /**
     * Relocates a vehicle.
     *
     * @param id  identifier
     * @param at  algebraic square of the new origin
     */
    public void moveVehicle(String id, Coordinate at) {
        Board snapshot = board.copy();
        execute(new SnapshotCommand("move " + id, snapshot, () -> board.relocate(id, at.col(), at.row())));
    }

    /**
     * Changes an exit portal.
     *
     * @param heroA true for A
     * @param exit  portal
     */
    public void setExit(boolean heroA, ExitPortal exit) {
        Board snapshot = board.copy();
        execute(new SnapshotCommand("exit", snapshot, () -> {
            if (heroA) {
                board.setExitA(exit);
            } else {
                board.setExitB(exit);
            }
        }));
    }

    /**
     * Rebuilds an empty grid of a new size (history reset because heroes must be re-added).
     *
     * @param rows N
     * @param cols M
     */
    public void resize(int rows, int cols) {
        this.board = new Board(rows, cols);
        undo.clear();
        redo.clear();
    }

    /**
     * Parses orientation tokens.
     *
     * @param token H or V
     * @return orientation
     */
    public static Orientation parseOrientation(String token) {
        String t = token.trim().toUpperCase();
        if (t.startsWith("H")) {
            return Orientation.HORIZONTAL;
        }
        if (t.startsWith("V")) {
            return Orientation.VERTICAL;
        }
        throw new IllegalArgumentException("Orientation must be H or V");
    }

    /**
     * Parses a role token, defaulting to obstacle.
     *
     * @param token role
     * @return role
     */
    public static VehicleRole parseRole(String token) {
        if (token == null || token.isBlank()) {
            return VehicleRole.OBSTACLE;
        }
        return VehicleRole.valueOf(token.trim().toUpperCase());
    }

    /**
     * Command that restores a whole board snapshot on undo (simple and safe).
     */
    private final class SnapshotCommand implements GameCommand {
        private final String label;
        private final Board before;
        private final Runnable forward;
        private Board after;

        private SnapshotCommand(String label, Board before, Runnable forward) {
            this.label = label;
            this.before = before;
            this.forward = forward;
        }

        @Override
        public void execute() {
            forward.run();
            after = board.copy();
        }

        @Override
        public void undo() {
            board = before.copy();
        }

        @Override
        public String label() {
            return label;
        }
    }
}
