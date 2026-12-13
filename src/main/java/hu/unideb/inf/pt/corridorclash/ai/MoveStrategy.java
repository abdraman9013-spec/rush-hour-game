package hu.unideb.inf.pt.corridorclash.ai;

import hu.unideb.inf.pt.corridorclash.model.Board;
import hu.unideb.inf.pt.corridorclash.model.Move;

import java.util.List;
import java.util.Optional;

/**
 * Strategy for choosing the machine's slide among legal successors
 * (Design pattern: Strategy).
 */
public interface MoveStrategy {

    /**
     * Picks one move.
     *
     * @param board current position
     * @param legal precomputed legal moves
     * @return chosen move, empty if {@code legal} is empty
     */
    Optional<Move> choose(Board board, List<Move> legal);
}
