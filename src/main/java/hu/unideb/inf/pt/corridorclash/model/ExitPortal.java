package hu.unideb.inf.pt.corridorclash.model;

import java.util.Objects;

/**
 * Assigned exit through which a hero car must leave the grid.
 * For EAST/WEST the {@code index} is the 0-based row of the portal.
 * For NORTH/SOUTH the {@code index} is the 0-based column of the portal.
 */
public final class ExitPortal {
    private final Edge edge;
    private final int index;

    /**
     * Creates an exit on a board margin.
     *
     * @param edge  which margin
     * @param index row (EAST/WEST) or column (NORTH/SOUTH), 0-based
     */
    public ExitPortal(Edge edge, int index) {
        this.edge = Objects.requireNonNull(edge, "edge");
        if (index < 0) {
            throw new IllegalArgumentException("Exit index must be >= 0");
        }
        this.index = index;
    }

    /**
     * @return margin
     */
    public Edge edge() {
        return edge;
    }

    /**
     * @return 0-based row or column of the portal
     */
    public int index() {
        return index;
    }

    /**
     * Direction a hero must slide to leave through this portal.
     *
     * @return leaving direction
     */
    public Direction leaveDirection() {
        return switch (edge) {
            case EAST -> Direction.RIGHT;
            case WEST -> Direction.LEFT;
            case NORTH -> Direction.UP;
            case SOUTH -> Direction.DOWN;
        };
    }

    /**
     * Orientation a hero must have to use this portal.
     *
     * @return required axis
     */
    public Orientation requiredOrientation() {
        return (edge == Edge.EAST || edge == Edge.WEST)
                ? Orientation.HORIZONTAL
                : Orientation.VERTICAL;
    }

    /**
     * Algebraic description used in files, for example {@code EAST@3} (1-based index).
     *
     * @return compact text
     */
    public String toSpec() {
        return edge.name() + "@" + (index + 1);
    }

    /**
     * Parses {@code EAST@3} style specifications (1-based index).
     *
     * @param spec text
     * @return portal
     */
    public static ExitPortal parse(String spec) {
        String[] parts = spec.trim().split("@");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Exit must look like EAST@3, got: " + spec);
        }
        Edge edge = Edge.valueOf(parts[0].trim().toUpperCase());
        int oneBased = Integer.parseInt(parts[1].trim());
        return new ExitPortal(edge, oneBased - 1);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ExitPortal that)) {
            return false;
        }
        return index == that.index && edge == that.edge;
    }

    @Override
    public int hashCode() {
        return Objects.hash(edge, index);
    }

    @Override
    public String toString() {
        return toSpec();
    }
}
