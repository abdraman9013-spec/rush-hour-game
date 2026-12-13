package hu.unideb.inf.pt.corridorclash.engine;

import hu.unideb.inf.pt.corridorclash.model.Board;
import hu.unideb.inf.pt.corridorclash.model.Direction;
import hu.unideb.inf.pt.corridorclash.model.ExitPortal;
import hu.unideb.inf.pt.corridorclash.model.Move;
import hu.unideb.inf.pt.corridorclash.model.Orientation;
import hu.unideb.inf.pt.corridorclash.model.Vehicle;
import hu.unideb.inf.pt.corridorclash.model.VehicleRole;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Enumerates every legal one-turn successor: any number of contiguous empty cells
 * along a vehicle's axis, plus a full-exit slide for a matching hero.
 */
public final class MoveGenerator {

    /**
     * Creates the generator.
     */
    public MoveGenerator() {
        // stateless
    }

    /**
     * Lists every legal move on {@code board}.
     *
     * @param board current position
     * @return moves (may be empty)
     */
    public List<Move> allLegal(Board board) {
        List<Move> moves = new ArrayList<>();
        for (Vehicle v : board.vehicles()) {
            for (Direction dir : Direction.values()) {
                if (!dir.matches(v.orientation())) {
                    continue;
                }
                int maxStay = maxStaySteps(board, v, dir);
                for (int k = 1; k <= maxStay; k++) {
                    moves.add(new Move(v.id(), dir, k, false));
                }
                exitSteps(board, v, dir).ifPresent(moves::add);
            }
        }
        return moves;
    }

    /**
     * Counts how far the vehicle can slide while remaining fully on the board
     * without jumping, overlapping, rotating or crossing the margin.
     *
     * @param board board
     * @param v     vehicle
     * @param dir   direction
     * @return maximum staying steps
     */
    public int maxStaySteps(Board board, Vehicle v, Direction dir) {
        if (!dir.matches(v.orientation())) {
            return 0;
        }
        int steps = 0;
        while (cellAheadIsFree(board, v, dir, steps + 1)) {
            steps++;
        }
        return steps;
    }

    /**
     * Builds the unique winning exit move if the path to the portal is clear.
     *
     * @param board board
     * @param v     vehicle
     * @param dir   attempted direction
     * @return exit move
     */
    public Optional<Move> exitSteps(Board board, Vehicle v, Direction dir) {
        ExitPortal portal = portalFor(board, v);
        if (portal == null) {
            return Optional.empty();
        }
        if (dir != portal.leaveDirection()) {
            return Optional.empty();
        }
        if (v.orientation() != portal.requiredOrientation()) {
            return Optional.empty();
        }
        if (!heroAlignedWithPortal(v, portal)) {
            return Optional.empty();
        }
        int stay = maxStaySteps(board, v, dir);
        int needed = stepsToFullyLeave(board, v, dir);
        if (needed <= stay) {
            return Optional.empty();
        }
        if (stay != needed - v.length()) {
            return Optional.empty();
        }
        if (!corridorToMarginClear(board, v, dir, stay)) {
            return Optional.empty();
        }
        return Optional.of(new Move(v.id(), dir, needed, true));
    }

    /**
     * Applies a previously generated move. Exit moves remove the hero from the board.
     *
     * @param board board (mutated)
     * @param move  legal move
     */
    public void apply(Board board, Move move) {
        if (!isLegal(board, move)) {
            throw new IllegalArgumentException("Illegal slide: " + move);
        }
        Vehicle v = board.require(move.vehicleId());
        if (move.exitsBoard()) {
            board.remove(v.id());
            return;
        }
        v.translate(move.direction(), move.steps());
    }

    /**
     * Tells whether {@code move} is currently legal.
     *
     * @param board board
     * @param move  candidate
     * @return true if listed by {@link #allLegal(Board)}
     */
    public boolean isLegal(Board board, Move move) {
        return allLegal(board).contains(move);
    }

    private boolean cellAheadIsFree(Board board, Vehicle v, Direction dir, int stepsFromNow) {
        int col = v.startCol() + dir.dCol() * stepsFromNow;
        int row = v.startRow() + dir.dRow() * stepsFromNow;
        if (v.orientation() == Orientation.HORIZONTAL) {
            if (dir == Direction.RIGHT) {
                col = v.startCol() + v.length() - 1 + stepsFromNow;
                row = v.startRow();
            } else if (dir == Direction.LEFT) {
                col = v.startCol() - stepsFromNow;
                row = v.startRow();
            }
        } else {
            if (dir == Direction.DOWN) {
                col = v.startCol();
                row = v.startRow() + v.length() - 1 + stepsFromNow;
            } else if (dir == Direction.UP) {
                col = v.startCol();
                row = v.startRow() - stepsFromNow;
            }
        }
        if (!board.onBoard(col, row)) {
            return false;
        }
        Optional<String> who = board.occupant(col, row);
        return who.isEmpty() || who.get().equals(v.id());
    }

    private boolean corridorToMarginClear(Board board, Vehicle v, Direction dir, int stay) {
        for (int k = 1; k <= stay; k++) {
            if (!cellAheadIsFree(board, v, dir, k)) {
                return false;
            }
        }
        return true;
    }

    private int stepsToFullyLeave(Board board, Vehicle v, Direction dir) {
        return switch (dir) {
            case RIGHT -> board.cols() - v.startCol();
            case LEFT -> v.startCol() + v.length();
            case DOWN -> board.rows() - v.startRow();
            case UP -> v.startRow() + v.length();
        };
    }

    private boolean heroAlignedWithPortal(Vehicle v, ExitPortal portal) {
        return switch (portal.edge()) {
            case EAST, WEST -> v.startRow() == portal.index();
            case NORTH, SOUTH -> v.startCol() == portal.index();
        };
    }

    private ExitPortal portalFor(Board board, Vehicle v) {
        if (v.role() == VehicleRole.HERO_A) {
            return board.exitA();
        }
        if (v.role() == VehicleRole.HERO_B) {
            return board.exitB();
        }
        return null;
    }
}
