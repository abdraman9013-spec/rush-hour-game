package hu.unideb.inf.pt.corridorclash.log;

import hu.unideb.inf.pt.corridorclash.model.Move;
import hu.unideb.inf.pt.corridorclash.model.Player;

import java.time.Instant;

/**
 * Immutable fact recorded during a duel (Observer payload).
 *
 * @param at      timestamp
 * @param player  actor, or {@code null} for system notes
 * @param move    slide, or {@code null} for non-move events
 * @param message human readable line
 */
public record GameEvent(Instant at, Player player, Move move, String message) {
}
