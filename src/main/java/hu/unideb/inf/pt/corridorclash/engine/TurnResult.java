package hu.unideb.inf.pt.corridorclash.engine;

import hu.unideb.inf.pt.corridorclash.model.Move;
import hu.unideb.inf.pt.corridorclash.model.Player;

import java.util.Optional;

/**
 * Outcome of applying one slide.
 *
 * @param move     the slide
 * @param player   who played it
 * @param state    game status afterwards
 * @param winner   present when {@code state} is {@link GameState#FINISHED}
 */
public record TurnResult(Move move, Player player, GameState state, Optional<Player> winner) {
}
