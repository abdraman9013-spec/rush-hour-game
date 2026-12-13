package hu.unideb.inf.pt.corridorclash.engine;

import hu.unideb.inf.pt.corridorclash.model.Board;
import hu.unideb.inf.pt.corridorclash.model.Edge;
import hu.unideb.inf.pt.corridorclash.model.ExitPortal;
import hu.unideb.inf.pt.corridorclash.model.Orientation;
import hu.unideb.inf.pt.corridorclash.model.Vehicle;
import hu.unideb.inf.pt.corridorclash.model.VehicleRole;

/**
 * Hardcoded 6×12 default board (matches {@code levels/default.*}).
 */
public final class DefaultLayouts {

    private DefaultLayouts() {
    }

    /**
     * Default 6×12 opening per syllabus: two heroes on <em>different</em> rows with
     * separate east/west exits, plus eight obstacle cars/trucks (length 2–3).
     * Matches {@code levels/default.txt}, {@code default.json}, {@code default.xml}.
     *
     * @return playable board
     */
    public static Board corridorDuel() {
        Board board = new Board(6, 12);
        board.setExitA(new ExitPortal(Edge.EAST, 2)); // row 3 — Hero A
        board.setExitB(new ExitPortal(Edge.WEST, 3)); // row 4 — Hero B

        board.add(new Vehicle("A", 2, Orientation.HORIZONTAL, 0, 2, VehicleRole.HERO_A)); // a3
        board.add(new Vehicle("B", 2, Orientation.HORIZONTAL, 10, 3, VehicleRole.HERO_B)); // k4

        board.add(new Vehicle("C", 3, Orientation.VERTICAL, 3, 0, VehicleRole.OBSTACLE)); // d1
        board.add(new Vehicle("D", 2, Orientation.VERTICAL, 6, 1, VehicleRole.OBSTACLE)); // g2
        board.add(new Vehicle("E", 3, Orientation.HORIZONTAL, 4, 0, VehicleRole.OBSTACLE)); // e1
        board.add(new Vehicle("F", 2, Orientation.HORIZONTAL, 8, 4, VehicleRole.OBSTACLE)); // i5
        board.add(new Vehicle("G", 3, Orientation.VERTICAL, 9, 0, VehicleRole.OBSTACLE)); // j1
        board.add(new Vehicle("H", 2, Orientation.HORIZONTAL, 1, 5, VehicleRole.OBSTACLE)); // b6
        board.add(new Vehicle("I", 2, Orientation.VERTICAL, 7, 3, VehicleRole.OBSTACLE)); // h4
        board.add(new Vehicle("J", 3, Orientation.HORIZONTAL, 5, 5, VehicleRole.OBSTACLE)); // f6

        board.validateIntegrity();
        return board;
    }
}