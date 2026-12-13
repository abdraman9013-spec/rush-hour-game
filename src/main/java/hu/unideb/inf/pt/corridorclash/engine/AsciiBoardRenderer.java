package hu.unideb.inf.pt.corridorclash.engine;

import hu.unideb.inf.pt.corridorclash.model.Board;
import hu.unideb.inf.pt.corridorclash.model.Coordinate;
import hu.unideb.inf.pt.corridorclash.model.Edge;
import hu.unideb.inf.pt.corridorclash.model.ExitPortal;
import hu.unideb.inf.pt.corridorclash.model.Vehicle;

import java.util.Map;

/**
 * Distinctive terminal map: lettered columns, numbered rows, portal arrows.
 */
public final class AsciiBoardRenderer {

    /**
     * Creates the renderer.
     */
    public AsciiBoardRenderer() {
        // stateless
    }

    /**
     * Renders a board.
     *
     * @param board position
     * @return multi-line map
     */
    public String render(Board board) {
        Map<Coordinate, String> occ = board.occupancy();
        StringBuilder sb = new StringBuilder();
        sb.append("     ");
        for (int c = 0; c < board.cols(); c++) {
            sb.append(String.format("%2s ", Coordinate.columnLabel(c)));
        }
        sb.append('\n');
        sb.append("    +");
        sb.append("---+".repeat(Math.max(0, board.cols())));
        sb.append('\n');
        for (int r = 0; r < board.rows(); r++) {
            sb.append(westTag(board, r));
            sb.append(String.format("%2d |", r + 1));
            for (int c = 0; c < board.cols(); c++) {
                String id = occ.get(new Coordinate(c, r));
                char ch = id == null ? '.' : id.charAt(0);
                sb.append(' ').append(ch).append(" |");
            }
            sb.append(eastTag(board, r));
            sb.append('\n');
            sb.append("    +");
            sb.append("---+".repeat(Math.max(0, board.cols())));
            sb.append('\n');
        }
        sb.append("Exits:  A=").append(board.exitA()).append("   B=").append(board.exitB()).append('\n');
        sb.append("Pieces:");
        for (Vehicle v : board.vehicles()) {
            sb.append("\n  ").append(v);
        }
        sb.append('\n');
        return sb.toString();
    }

    private String westTag(Board board, int row) {
        if (matches(board.exitB(), Edge.WEST, row)) {
            return "B<<";
        }
        if (matches(board.exitA(), Edge.WEST, row)) {
            return "A<<";
        }
        return "   ";
    }

    private String eastTag(Board board, int row) {
        if (matches(board.exitA(), Edge.EAST, row)) {
            return " >>A";
        }
        if (matches(board.exitB(), Edge.EAST, row)) {
            return " >>B";
        }
        return "";
    }

    private boolean matches(ExitPortal portal, Edge edge, int row) {
        return portal.edge() == edge && portal.index() == row;
    }
}
