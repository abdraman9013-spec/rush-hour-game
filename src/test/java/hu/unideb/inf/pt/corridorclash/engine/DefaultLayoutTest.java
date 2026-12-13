package hu.unideb.inf.pt.corridorclash.engine;

import hu.unideb.inf.pt.corridorclash.model.VehicleRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultLayoutTest {

    @Test
    void defaultBoardMatchesSyllabusSizeAndPieceCount() {
        var board = DefaultLayouts.corridorDuel();
        assertEquals(6, board.rows());
        assertEquals(12, board.cols());
        assertEquals(10, board.vehicles().size());
        assertTrue(board.vehicles().stream().anyMatch(v -> v.role() == VehicleRole.HERO_A));
        assertTrue(board.vehicles().stream().anyMatch(v -> v.role() == VehicleRole.HERO_B));
    }

    @Test
    void defaultDuelHasManyLegalSlides() {
        GameEngine engine = new GameEngine(DefaultLayouts.corridorDuel());
        assertFalse(engine.legalMoves().isEmpty());
        assertTrue(engine.legalMoves().size() >= 20);
    }

    @Test
    void defaultPuzzleAllowsSomeHeroToExit() {
        assertTrue(HeroExitReachability.someHeroCanExit(DefaultLayouts.corridorDuel()));
    }
}