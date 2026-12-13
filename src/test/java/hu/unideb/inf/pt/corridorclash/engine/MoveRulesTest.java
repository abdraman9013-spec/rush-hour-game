package hu.unideb.inf.pt.corridorclash.engine;

import hu.unideb.inf.pt.corridorclash.model.Board;
import hu.unideb.inf.pt.corridorclash.model.Direction;
import hu.unideb.inf.pt.corridorclash.model.Edge;
import hu.unideb.inf.pt.corridorclash.model.ExitPortal;
import hu.unideb.inf.pt.corridorclash.model.Move;
import hu.unideb.inf.pt.corridorclash.model.Orientation;
import hu.unideb.inf.pt.corridorclash.model.Vehicle;
import hu.unideb.inf.pt.corridorclash.model.VehicleRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoveRulesTest {
    private final MoveGenerator gen = new MoveGenerator();
    private Board board;

    @BeforeEach
    void openCorridor() {
        board = new Board(3, 8);
        board.setExitA(new ExitPortal(Edge.EAST, 1));
        board.setExitB(new ExitPortal(Edge.WEST, 1));
        board.add(new Vehicle("A", 2, Orientation.HORIZONTAL, 0, 1, VehicleRole.HERO_A));
        board.add(new Vehicle("B", 2, Orientation.HORIZONTAL, 6, 1, VehicleRole.HERO_B));
        board.add(new Vehicle("T", 2, Orientation.VERTICAL, 3, 0, VehicleRole.OBSTACLE));
        board.validateIntegrity();
    }

    @Test
    void cannotRotateOrLeaveAxis() {
        Vehicle a = board.require("A");
        assertEquals(0, gen.maxStaySteps(board, a, Direction.UP));
        assertEquals(0, gen.maxStaySteps(board, a, Direction.DOWN));
    }

    @Test
    void cannotJumpOverTruck() {
        Vehicle a = board.require("A");
        int right = gen.maxStaySteps(board, a, Direction.RIGHT);
        assertEquals(1, right);
        List<Move> legal = gen.allLegal(board);
        assertFalse(legal.contains(new Move("A", Direction.RIGHT, 2)));
    }

    @Test
    void cannotOverlapOrLeaveBoundsWithObstacle() {
        Vehicle t = board.require("T");
        assertEquals(0, gen.maxStaySteps(board, t, Direction.UP));
        assertEquals(1, gen.maxStaySteps(board, t, Direction.DOWN));
    }

    @Test
    void applyingIllegalMoveIsRejectedByOverlapCheck() {
        Move jump = new Move("A", Direction.RIGHT, 4);
        assertFalse(gen.isLegal(board, jump));
        assertThrows(IllegalArgumentException.class, () -> gen.apply(board, jump));
    }

    @Test
    void heroesMayFullyExitWhenPathIsClear() {
        board.remove("T");
        board.remove("B");
        board.add(new Vehicle("B", 2, Orientation.HORIZONTAL, 6, 0, VehicleRole.HERO_B));
        board.setExitB(new ExitPortal(Edge.WEST, 0));
        board.validateIntegrity();
        List<Move> legal = gen.allLegal(board);
        assertTrue(legal.stream().anyMatch(m -> m.vehicleId().equals("A") && m.exitsBoard()));
        assertTrue(legal.stream().anyMatch(m -> m.vehicleId().equals("B") && m.exitsBoard()));
    }

    @Test
    void obstacleCannotExit() {
        assertTrue(gen.exitSteps(board, board.require("T"), Direction.DOWN).isEmpty());
    }
}
