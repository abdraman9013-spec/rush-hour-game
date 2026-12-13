package hu.unideb.inf.pt.corridorclash.persist;

import hu.unideb.inf.pt.corridorclash.model.Board;
import hu.unideb.inf.pt.corridorclash.model.Coordinate;
import hu.unideb.inf.pt.corridorclash.model.ExitPortal;
import hu.unideb.inf.pt.corridorclash.model.Orientation;
import hu.unideb.inf.pt.corridorclash.model.Vehicle;
import hu.unideb.inf.pt.corridorclash.model.VehicleRole;

import java.util.Locale;

/**
 * Line-oriented level format:
 * <pre>
 * 6 12
 * EXIT_A EAST@3
 * EXIT_B WEST@3
 * A H 2 a3 HERO_A
 * B H 2 k3 HERO_B
 * C V 3 d2
 * </pre>
 */
public final class TxtBoardCodec implements BoardCodec {

    /**
     * Creates the codec.
     */
    public TxtBoardCodec() {
        // stateless
    }

    @Override
    public String format() {
        return "txt";
    }

    @Override
    public Board read(String text) {
        String[] lines = text.replace("\r\n", "\n").split("\n");
        Board board = null;
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] p = line.split("\\s+");
            if (board == null) {
                board = new Board(Integer.parseInt(p[0]), Integer.parseInt(p[1]));
                continue;
            }
            String head = p[0].toUpperCase(Locale.ROOT);
            if (head.equals("EXIT_A") || head.equals("EXITA")) {
                board.setExitA(ExitPortal.parse(p[1]));
            } else if (head.equals("EXIT_B") || head.equals("EXITB")) {
                board.setExitB(ExitPortal.parse(p[1]));
            } else {
                String id = p[0];
                Orientation o = p[1].toUpperCase(Locale.ROOT).startsWith("H")
                        ? Orientation.HORIZONTAL : Orientation.VERTICAL;
                int length = Integer.parseInt(p[2]);
                Coordinate at = Coordinate.parse(p[3]);
                VehicleRole role = VehicleRole.OBSTACLE;
                if (p.length >= 5) {
                    role = VehicleRole.valueOf(p[4].toUpperCase(Locale.ROOT));
                }
                board.add(new Vehicle(id, length, o, at.col(), at.row(), role));
            }
        }
        if (board == null) {
            throw new IllegalArgumentException("Empty txt level");
        }
        board.validateIntegrity();
        return board;
    }

    @Override
    public String write(Board board) {
        StringBuilder sb = new StringBuilder();
        sb.append(board.rows()).append(' ').append(board.cols()).append('\n');
        sb.append("EXIT_A ").append(board.exitA().toSpec()).append('\n');
        sb.append("EXIT_B ").append(board.exitB().toSpec()).append('\n');
        for (Vehicle v : board.vehicles()) {
            sb.append(v.id()).append(' ')
                    .append(v.orientation() == Orientation.HORIZONTAL ? 'H' : 'V').append(' ')
                    .append(v.length()).append(' ')
                    .append(new Coordinate(v.startCol(), v.startRow()).toAlgebraic()).append(' ')
                    .append(v.role()).append('\n');
        }
        return sb.toString();
    }
}
