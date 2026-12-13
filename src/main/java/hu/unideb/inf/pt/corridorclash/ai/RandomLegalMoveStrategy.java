package hu.unideb.inf.pt.corridorclash.ai;

import hu.unideb.inf.pt.corridorclash.model.Board;
import hu.unideb.inf.pt.corridorclash.model.Move;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * Machine player: receive the legal move list and pick one with uniform probability.
 */
public final class RandomLegalMoveStrategy implements MoveStrategy {
    private final Random random;

    /**
     * Uses a non-deterministic generator for live play.
     */
    public RandomLegalMoveStrategy() {
        this(new Random());
    }

    /**
     * Uses a seeded generator so tests are repeatable.
     *
     * @param random RNG
     */
    public RandomLegalMoveStrategy(Random random) {
        this.random = Objects.requireNonNull(random);
    }

    @Override
    public Optional<Move> choose(Board board, List<Move> legal) {
        if (legal == null || legal.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(legal.get(random.nextInt(legal.size())));
    }
}
