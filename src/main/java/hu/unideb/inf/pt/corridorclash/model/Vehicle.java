package hu.unideb.inf.pt.corridorclash.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * One-dimensional sliding block of fixed length and immutable orientation.
 */
public final class Vehicle {
    private final String id;
    private final int length;
    private final Orientation orientation;
    private int startCol;
    private int startRow;
    private final VehicleRole role;

    /**
     * Creates a vehicle.
     *
     * @param id          unique identifier (single letter recommended for the ASCII map)
     * @param length      typically 2 or 3
     * @param orientation axis that never changes
     * @param startCol    0-based leftmost / only column
     * @param startRow    0-based topmost / only row
     * @param role        hero or obstacle
     */
    public Vehicle(String id, int length, Orientation orientation, int startCol, int startRow, VehicleRole role) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Vehicle id is required");
        }
        if (length < 2) {
            throw new IllegalArgumentException("Length must be at least 2");
        }
        this.id = id.trim().toUpperCase(Locale.ROOT);
        this.length = length;
        this.orientation = Objects.requireNonNull(orientation);
        this.startCol = startCol;
        this.startRow = startRow;
        this.role = Objects.requireNonNull(role);
    }

    /**
     * Deep copy used when cloning a board.
     *
     * @return independent copy
     */
    public Vehicle copy() {
        return new Vehicle(id, length, orientation, startCol, startRow, role);
    }

    /**
     * @return unique id
     */
    public String id() {
        return id;
    }

    /**
     * @return number of occupied cells
     */
    public int length() {
        return length;
    }

    /**
     * @return axis
     */
    public Orientation orientation() {
        return orientation;
    }

    /**
     * @return 0-based start column
     */
    public int startCol() {
        return startCol;
    }

    /**
     * @return 0-based start row
     */
    public int startRow() {
        return startRow;
    }

    /**
     * @return hero or obstacle
     */
    public VehicleRole role() {
        return role;
    }

    /**
     * Moves the origin by a number of unit steps in a direction (no validation).
     *
     * @param direction slide direction
     * @param steps     positive step count
     */
    public void translate(Direction direction, int steps) {
        startCol += direction.dCol() * steps;
        startRow += direction.dRow() * steps;
    }

    /**
     * Relocates the origin (editor use).
     *
     * @param col 0-based column
     * @param row 0-based row
     */
    public void relocate(int col, int row) {
        this.startCol = col;
        this.startRow = row;
    }

    /**
     * Lists every cell currently occupied, even if some lie outside the board (exit animation).
     *
     * @return occupied coordinates
     */
    public List<Coordinate> occupiedCells() {
        List<Coordinate> cells = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            if (orientation == Orientation.HORIZONTAL) {
                cells.add(new Coordinate(startCol + i, startRow));
            } else {
                cells.add(new Coordinate(startCol, startRow + i));
            }
        }
        return cells;
    }

    /**
     * Character printed on the ASCII map.
     *
     * @return first character of the id
     */
    public char mapChar() {
        return id.charAt(0);
    }

    @Override
    public String toString() {
        return id + "[" + orientation + " L=" + length + " @" + Coordinate.columnLabel(startCol) + (startRow + 1)
                + " " + role + "]";
    }
}
