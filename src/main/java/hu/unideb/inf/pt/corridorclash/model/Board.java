package hu.unideb.inf.pt.corridorclash.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Static N×M rectangular grid holding vehicles and two hero exit portals.
 * Core engine logic is independent of algebraic labels (a1, b2, …).
 */
public final class Board {
    private final int rows;
    private final int cols;
    private final Map<String, Vehicle> vehicles = new LinkedHashMap<>();
    private ExitPortal exitA;
    private ExitPortal exitB;

    /**
     * Creates an empty board.
     *
     * @param rows number of rows N (typically 6)
     * @param cols number of columns M (typically 12)
     */
    public Board(int rows, int cols) {
        if (rows < 1 || cols < 1) {
            throw new IllegalArgumentException("Board must be at least 1×1");
        }
        this.rows = rows;
        this.cols = cols;
        this.exitA = new ExitPortal(Edge.EAST, rows / 2);
        this.exitB = new ExitPortal(Edge.WEST, rows / 2);
    }

    /**
     * Deep-copies size, exits and every vehicle.
     *
     * @return independent board
     */
    public Board copy() {
        Board copy = new Board(rows, cols);
        copy.exitA = exitA;
        copy.exitB = exitB;
        for (Vehicle v : vehicles.values()) {
            copy.vehicles.put(v.id(), v.copy());
        }
        return copy;
    }

    /**
     * @return N
     */
    public int rows() {
        return rows;
    }

    /**
     * @return M
     */
    public int cols() {
        return cols;
    }

    /**
     * @return human hero exit
     */
    public ExitPortal exitA() {
        return exitA;
    }

    /**
     * @return machine hero exit
     */
    public ExitPortal exitB() {
        return exitB;
    }

    /**
     * Assigns hero A's exit.
     *
     * @param exitA portal
     */
    public void setExitA(ExitPortal exitA) {
        this.exitA = Objects.requireNonNull(exitA);
        assertExitFits(exitA);
    }

    /**
     * Assigns hero B's exit.
     *
     * @param exitB portal
     */
    public void setExitB(ExitPortal exitB) {
        this.exitB = Objects.requireNonNull(exitB);
        assertExitFits(exitB);
    }

    /**
     * @return unmodifiable view of vehicles in insertion order
     */
    public List<Vehicle> vehicles() {
        return Collections.unmodifiableList(new ArrayList<>(vehicles.values()));
    }

    /**
     * Looks up a vehicle by id (case-insensitive).
     *
     * @param id identifier
     * @return vehicle if present
     */
    public Optional<Vehicle> find(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(vehicles.get(id.trim().toUpperCase()));
    }

    /**
     * @param id vehicle id
     * @return vehicle
     * @throws IllegalArgumentException if missing
     */
    public Vehicle require(String id) {
        return find(id).orElseThrow(() -> new IllegalArgumentException("No vehicle '" + id + "'"));
    }

    /**
     * Places a vehicle if it fits and does not overlap.
     *
     * @param vehicle candidate
     */
    public void add(Vehicle vehicle) {
        Objects.requireNonNull(vehicle);
        if (vehicles.containsKey(vehicle.id())) {
            throw new IllegalArgumentException("Duplicate vehicle id: " + vehicle.id());
        }
        assertFullyOnBoard(vehicle);
        assertNoOverlap(vehicle, null);
        vehicles.put(vehicle.id(), vehicle);
    }

    /**
     * Removes a vehicle.
     *
     * @param id identifier
     * @return removed vehicle
     */
    public Vehicle remove(String id) {
        Vehicle v = vehicles.remove(id.trim().toUpperCase());
        if (v == null) {
            throw new IllegalArgumentException("No vehicle '" + id + "'");
        }
        return v;
    }

    /**
     * Relocates a vehicle in the editor after validating occupancy.
     *
     * @param id  vehicle
     * @param col 0-based column
     * @param row 0-based row
     */
    public void relocate(String id, int col, int row) {
        Vehicle v = require(id);
        Vehicle ghost = new Vehicle(v.id(), v.length(), v.orientation(), col, row, v.role());
        assertFullyOnBoard(ghost);
        assertNoOverlap(ghost, v.id());
        v.relocate(col, row);
    }

    /**
     * Builds the occupancy map of on-board cells to vehicle ids.
     *
     * @return map from algebraic square to vehicle id
     */
    public Map<Coordinate, String> occupancy() {
        Map<Coordinate, String> map = new LinkedHashMap<>();
        for (Vehicle v : vehicles.values()) {
            for (Coordinate c : v.occupiedCells()) {
                if (onBoard(c.col(), c.row())) {
                    map.put(c, v.id());
                }
            }
        }
        return map;
    }

    /**
     * Tells whether a cell is inside the rectangle.
     *
     * @param col 0-based column
     * @param row 0-based row
     * @return true if inside
     */
    public boolean onBoard(int col, int row) {
        return col >= 0 && col < cols && row >= 0 && row < rows;
    }

    /**
     * Finds which vehicle occupies a cell.
     *
     * @param col 0-based column
     * @param row 0-based row
     * @return occupant id
     */
    public Optional<String> occupant(int col, int row) {
        if (!onBoard(col, row)) {
            return Optional.empty();
        }
        for (Vehicle v : vehicles.values()) {
            for (Coordinate c : v.occupiedCells()) {
                if (c.col() == col && c.row() == row) {
                    return Optional.of(v.id());
                }
            }
        }
        return Optional.empty();
    }

    /**
     * @param role role
     * @return first vehicle of that role
     */
    public Optional<Vehicle> findRole(VehicleRole role) {
        return vehicles.values().stream().filter(v -> v.role() == role).findFirst();
    }

    /**
     * Ensures every vehicle is fully on the board (used after load).
     */
    public void validateIntegrity() {
        assertExitFits(exitA);
        assertExitFits(exitB);
        long heroesA = vehicles.values().stream().filter(v -> v.role() == VehicleRole.HERO_A).count();
        long heroesB = vehicles.values().stream().filter(v -> v.role() == VehicleRole.HERO_B).count();
        if (heroesA != 1 || heroesB != 1) {
            throw new IllegalStateException("Board must contain exactly one HERO_A and one HERO_B");
        }
        for (Vehicle v : vehicles.values()) {
            assertFullyOnBoard(v);
        }
        Map<Coordinate, String> seen = new LinkedHashMap<>();
        for (Vehicle v : vehicles.values()) {
            for (Coordinate c : v.occupiedCells()) {
                if (seen.put(c, v.id()) != null) {
                    throw new IllegalStateException("Overlap at " + c);
                }
            }
        }
    }

    /**
     * Throws if the vehicle is not fully inside the rectangle.
     *
     * @param vehicle candidate
     */
    public void assertFullyOnBoard(Vehicle vehicle) {
        for (Coordinate c : vehicle.occupiedCells()) {
            if (!onBoard(c.col(), c.row())) {
                throw new IllegalArgumentException(vehicle.id() + " would leave the board at " + c);
            }
        }
    }

    /**
     * Throws if {@code vehicle} overlaps another piece.
     *
     * @param vehicle   candidate
     * @param ignoreId  id that may occupy the same cells (self when relocating)
     */
    public void assertNoOverlap(Vehicle vehicle, String ignoreId) {
        for (Coordinate c : vehicle.occupiedCells()) {
            Optional<String> who = occupant(c.col(), c.row());
            if (who.isPresent() && (ignoreId == null || !who.get().equalsIgnoreCase(ignoreId))) {
                throw new IllegalArgumentException("Cell " + c + " already occupied by " + who.get());
            }
        }
    }

    /**
     * Throws if the portal index is outside the matching dimension.
     *
     * @param exit portal
     */
    public void assertExitFits(ExitPortal exit) {
        int max = (exit.edge() == Edge.EAST || exit.edge() == Edge.WEST) ? rows : cols;
        if (exit.index() >= max) {
            throw new IllegalArgumentException("Exit " + exit + " does not fit " + rows + "x" + cols);
        }
    }

    @Override
    public String toString() {
        return rows + "x" + cols + " vehicles=" + vehicles.size();
    }
}
