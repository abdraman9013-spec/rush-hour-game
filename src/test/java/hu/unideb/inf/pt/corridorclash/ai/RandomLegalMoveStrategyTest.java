package hu.unideb.inf.pt.corridorclash.ai;

import hu.unideb.inf.pt.corridorclash.engine.DefaultLayouts;
import hu.unideb.inf.pt.corridorclash.engine.MoveGenerator;
import hu.unideb.inf.pt.corridorclash.model.Move;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomLegalMoveStrategyTest {

    @Test
    void neverLeavesTheLegalSet() {
        var board = DefaultLayouts.corridorDuel();
        List<Move> legal = new MoveGenerator().allLegal(board);
        RandomLegalMoveStrategy strategy = new RandomLegalMoveStrategy(new Random(7));
        Set<Move> seen = new HashSet<>();
        for (int i = 0; i < 80; i++) {
            Optional<Move> m = strategy.choose(board, legal);
            assertTrue(m.isPresent());
            assertTrue(legal.contains(m.get()));
            seen.add(m.get());
        }
        assertTrue(seen.size() > 1, "uniform random should not collapse to a single move");
    }

    @Test
    void emptyListYieldsEmpty() {
        assertTrue(new RandomLegalMoveStrategy().choose(DefaultLayouts.corridorDuel(), List.of()).isEmpty());
    }
}
