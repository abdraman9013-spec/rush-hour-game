package hu.unideb.inf.pt.corridorclash.model;

import java.util.Objects;

/**
 * One legal slide of a named vehicle. Winning exits set {@link #exitsBoard()} to true.
 */
public final class Move {
    private final String vehicleId;
    private final Direction direction;
    private final int steps;
    private final boolean exitsBoard;

    /**
     * Creates a slide that stays on the board.
     *
     * @param vehicleId vehicle
     * @param direction axis direction
     * @param steps     positive distance
     */
    public Move(String vehicleId, Direction direction, int steps) {
        this(vehicleId, direction, steps, false);
    }

    /**
     * Creates a slide, optionally a winning exit.
     *
     * @param vehicleId  vehicle
     * @param direction  axis direction
     * @param steps      positive distance
     * @param exitsBoard true if the hero fully leaves the grid
     */
    public Move(String vehicleId, Direction direction, int steps, boolean exitsBoard) {
        if (vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException("vehicleId");
        }
        if (steps < 1) {
            throw new IllegalArgumentException("steps must be >= 1");
        }
        this.vehicleId = vehicleId.trim().toUpperCase();
        this.direction = Objects.requireNonNull(direction);
        this.steps = steps;
        this.exitsBoard = exitsBoard;
    }

    /**
     * @return vehicle id
     */
    public String vehicleId() {
        return vehicleId;
    }

    /**
     * @return direction
     */
    public Direction direction() {
        return direction;
    }

    /**
     * @return step count
     */
    public int steps() {
        return steps;
    }

    /**
     * @return true if this move takes a hero completely off the board
     */
    public boolean exitsBoard() {
        return exitsBoard;
    }

    /**
     * Command-line form, for example {@code A RIGHT 2} or {@code A RIGHT 4 EXIT}.
     *
     * @return compact text
     */
    public String toCommand() {
        return vehicleId + " " + direction.name() + " " + steps + (exitsBoard ? " EXIT" : "");
    }

    @Override
    public String toString() {
        return toCommand();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Move move)) {
            return false;
        }
        return steps == move.steps && exitsBoard == move.exitsBoard
                && vehicleId.equals(move.vehicleId) && direction == move.direction;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicleId, direction, steps, exitsBoard);
    }
}
