package hu.unideb.inf.pt.corridorclash.model;

/**
 * Role of a sliding block on the board.
 */
public enum VehicleRole {
    /** Human player's designated hero (exit A). */
    HERO_A,
    /** Machine player's designated hero (exit B). */
    HERO_B,
    /** Neutral obstacle that either player may slide. */
    OBSTACLE
}
