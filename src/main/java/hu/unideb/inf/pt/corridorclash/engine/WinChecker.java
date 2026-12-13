package hu.unideb.inf.pt.corridorclash.engine;

import hu.unideb.inf.pt.corridorclash.model.Board;
import hu.unideb.inf.pt.corridorclash.model.Move;
import hu.unideb.inf.pt.corridorclash.model.Player;
import hu.unideb.inf.pt.corridorclash.model.Vehicle;
import hu.unideb.inf.pt.corridorclash.model.VehicleRole;

import java.util.Optional;

/**
 * Detects the terminal condition: a hero has left through its assigned exit.
 */
public final class WinChecker {

    /**
     * Creates the checker.
     */
    public WinChecker() {
        // stateless
    }

    /**
     * After a legal move, decides if a player has won.
     * Sliding the opponent's hero out awards the win to that hero's owner.
     *
     * @param boardAfter board after the move (hero already removed on exit)
     * @param move       the move just played
     * @return winner, if any
     */
    public Optional<Player> winnerAfter(Board boardAfter, Move move) {
        if (!move.exitsBoard()) {
            return Optional.empty();
        }
        boolean aGone = boardAfter.findRole(VehicleRole.HERO_A).isEmpty();
        boolean bGone = boardAfter.findRole(VehicleRole.HERO_B).isEmpty();
        if (aGone && "A".equalsIgnoreCase(move.vehicleId()) || aGone && wasHero(boardAfter, move, VehicleRole.HERO_A)) {
            return Optional.of(Player.HUMAN);
        }
        if (bGone) {
            return Optional.of(Player.MACHINE);
        }
        if (aGone) {
            return Optional.of(Player.HUMAN);
        }
        return Optional.empty();
    }

    /**
     * Winner from the id of the vehicle that left.
     *
     * @param role role of the exiting hero
     * @return owner
     */
    public Player ownerOf(VehicleRole role) {
        return role == VehicleRole.HERO_A ? Player.HUMAN : Player.MACHINE;
    }

    /**
     * Interprets an exit move using the vehicle that was on the board before removal.
     *
     * @param vehicleBefore hero that left
     * @return winner
     */
    public Player winnerForExiting(Vehicle vehicleBefore) {
        return ownerOf(vehicleBefore.role());
    }

    private boolean wasHero(Board boardAfter, Move move, VehicleRole role) {
        return boardAfter.findRole(role).isEmpty();
    }
}
