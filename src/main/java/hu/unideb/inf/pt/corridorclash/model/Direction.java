package hu.unideb.inf.pt.corridorclash.model;

/**
 * Slide direction along a vehicle's fixed axis.
 */
public enum Direction {
    LEFT(-1, 0),
    RIGHT(1, 0),
    UP(0, -1),
    DOWN(0, 1);

    private final int dCol;
    private final int dRow;

    /**
     * Creates a unit vector for this direction.
     *
     * @param dCol column delta
     * @param dRow row delta
     */
    Direction(int dCol, int dRow) {
        this.dCol = dCol;
        this.dRow = dRow;
    }

    /**
     * @return column change of one step
     */
    public int dCol() {
        return dCol;
    }

    /**
     * @return row change of one step
     */
    public int dRow() {
        return dRow;
    }

    /**
     * Tells whether this direction is legal for the given orientation.
     *
     * @param orientation vehicle axis
     * @return true if the direction follows the axis
     */
    public boolean matches(Orientation orientation) {
        if (orientation == Orientation.HORIZONTAL) {
            return this == LEFT || this == RIGHT;
        }
        return this == UP || this == DOWN;
    }

    /**
     * Parses a direction token from the command line.
     *
     * @param token left/right/up/down or L/R/U/D
     * @return parsed direction
     * @throws IllegalArgumentException if the token is unknown
     */
    public static Direction parse(String token) {
        String t = token.trim().toLowerCase();
        return switch (t) {
            case "left", "l", "west", "w" -> LEFT;
            case "right", "r", "east", "e" -> RIGHT;
            case "up", "u", "north", "n" -> UP;
            case "down", "d", "south", "s" -> DOWN;
            default -> throw new IllegalArgumentException("Unknown direction: " + token);
        };
    }
}
