package hu.unideb.inf.pt.corridorclash.engine;

import hu.unideb.inf.pt.corridorclash.model.Player;

/**
 * Lifecycle of a duel.
 */
public enum GameState {
    /** Waiting for the next command. */
    IN_PROGRESS,
    /** A hero left through its portal. */
    FINISHED,
    /** No legal slides remain. */
    DRAW
}
