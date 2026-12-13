package hu.unideb.inf.pt.corridorclash.engine;

import hu.unideb.inf.pt.corridorclash.model.Board;
import hu.unideb.inf.pt.corridorclash.model.Move;
import hu.unideb.inf.pt.corridorclash.model.Vehicle;
import hu.unideb.inf.pt.corridorclash.model.VehicleRole;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Test helper: whether some hero can exit through a legal slide sequence
 * (any vehicle may move each step — puzzle solvability, not optimal play).
 */
final class HeroExitReachability {

    private static final int MAX_STATES = 80_000;

    private HeroExitReachability() {
    }

    static boolean someHeroCanExit(Board start) {
        MoveGenerator gen = new MoveGenerator();
        ArrayDeque<Board> queue = new ArrayDeque<>();
        Set<String> seen = new HashSet<>();
        queue.add(start.copy());
        while (!queue.isEmpty() && seen.size() < MAX_STATES) {
            Board board = queue.poll();
            String key = fingerprint(board);
            if (!seen.add(key)) {
                continue;
            }
            List<Move> legal = gen.allLegal(board);
            for (Move move : legal) {
                if (move.exitsBoard()) {
                    Vehicle v = board.require(move.vehicleId());
                    if (v.role() == VehicleRole.HERO_A || v.role() == VehicleRole.HERO_B) {
                        return true;
                    }
                }
                Board next = board.copy();
                gen.apply(next, move);
                queue.add(next);
            }
        }
        return false;
    }

    private static String fingerprint(Board board) {
        return board.vehicles().stream()
                .sorted((a, b) -> a.id().compareToIgnoreCase(b.id()))
                .map(v -> v.id() + "@" + v.startCol() + "," + v.startRow())
                .collect(Collectors.joining("|"));
    }
}