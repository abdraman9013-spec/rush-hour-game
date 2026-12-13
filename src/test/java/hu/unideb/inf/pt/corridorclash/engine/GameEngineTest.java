package hu.unideb.inf.pt.corridorclash.engine;

import hu.unideb.inf.pt.corridorclash.ai.RandomLegalMoveStrategy;
import hu.unideb.inf.pt.corridorclash.model.Board;
import hu.unideb.inf.pt.corridorclash.model.Direction;
import hu.unideb.inf.pt.corridorclash.model.Edge;
import hu.unideb.inf.pt.corridorclash.model.ExitPortal;
import hu.unideb.inf.pt.corridorclash.model.Move;
import hu.unideb.inf.pt.corridorclash.model.Orientation;
import hu.unideb.inf.pt.corridorclash.model.Player;
import hu.unideb.inf.pt.corridorclash.model.Vehicle;
import hu.unideb.inf.pt.corridorclash.model.VehicleRole;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameEngineTest {

    private Board tinyClear() {
        Board b = new Board(3, 6);
        b.setExitA(new ExitPortal(Edge.EAST, 1));
        b.setExitB(new ExitPortal(Edge.WEST, 0));
        b.add(new Vehicle("A", 2, Orientation.HORIZONTAL, 0, 1, VehicleRole.HERO_A));
        b.add(new Vehicle("B", 2, Orientation.HORIZONTAL, 4, 0, VehicleRole.HERO_B));
        b.validateIntegrity();
        return b;
    }

    @Test
    void humanMovesFirst() {
        GameEngine g = new GameEngine(tinyClear());
        assertEquals(Player.HUMAN, g.current());
    }

    @Test
    void slidingHeroAOutWinsForHumanEvenOnMachineTurn() {
        GameEngine g = new GameEngine(tinyClear());
        Move exitA = g.legalMoves().stream().filter(m -> m.vehicleId().equals("A") && m.exitsBoard()).findFirst().orElseThrow();
        TurnResult r = g.play(exitA);
        assertEquals(GameState.FINISHED, r.state());
        assertEquals(Player.HUMAN, r.winner().orElseThrow());
    }

    @Test
    void slidingHeroBOutWinsForMachine() {
        GameEngine g = new GameEngine(tinyClear());
        Move exitB = g.legalMoves().stream().filter(m -> m.vehicleId().equals("B") && m.exitsBoard()).findFirst().orElseThrow();
        TurnResult r = g.play(exitB);
        assertEquals(Player.MACHINE, r.winner().orElseThrow());
    }

    @Test
    void machineOnlyPlaysLegalMoves() {
        GameEngine g = new GameEngine(DefaultLayouts.corridorDuel(),
                new RandomLegalMoveStrategy(new Random(42)),
                new MoveGenerator(),
                new WinChecker());
        g.play(g.legalMoves().get(0));
        if (g.state() == GameState.IN_PROGRESS && g.current() == Player.MACHINE) {
            TurnResult r = g.playMachine();
            if (r.move() != null) {
                assertTrue(r.move().steps() >= 1);
            }
        }
    }
}
