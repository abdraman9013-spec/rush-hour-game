package hu.unideb.inf.pt.corridorclash.persist;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import hu.unideb.inf.pt.corridorclash.model.Board;
import hu.unideb.inf.pt.corridorclash.model.Coordinate;
import hu.unideb.inf.pt.corridorclash.model.ExitPortal;
import hu.unideb.inf.pt.corridorclash.model.Orientation;
import hu.unideb.inf.pt.corridorclash.model.Vehicle;
import hu.unideb.inf.pt.corridorclash.model.VehicleRole;

import java.io.UncheckedIOException;
import java.util.Locale;

/**
 * JSON level codec using Jackson.
 */
public final class JsonBoardCodec implements BoardCodec {
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Creates the codec.
     */
    public JsonBoardCodec() {
        // Jackson ObjectMapper is thread-safe after configuration
    }

    @Override
    public String format() {
        return "json";
    }

    @Override
    public Board read(String text) {
        try {
            JsonNode root = mapper.readTree(text);
            Board board = new Board(root.get("rows").asInt(), root.get("cols").asInt());
            board.setExitA(ExitPortal.parse(root.get("exitA").asText()));
            board.setExitB(ExitPortal.parse(root.get("exitB").asText()));
            JsonNode vehicles = root.get("vehicles");
            if (vehicles == null || !vehicles.isArray()) {
                throw new IllegalArgumentException("JSON level needs vehicles[]");
            }
            for (JsonNode n : vehicles) {
                String id = n.get("id").asText();
                int length = n.get("length").asInt();
                Orientation o = Orientation.valueOf(n.get("orientation").asText().toUpperCase(Locale.ROOT));
                Coordinate at = Coordinate.parse(n.get("at").asText());
                VehicleRole role = VehicleRole.valueOf(n.get("role").asText().toUpperCase(Locale.ROOT));
                board.add(new Vehicle(id, length, o, at.col(), at.row(), role));
            }
            board.validateIntegrity();
            return board;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JSON level: " + e.getMessage(), e);
        }
    }

    @Override
    public String write(Board board) {
        try {
            ObjectNode root = mapper.createObjectNode();
            root.put("rows", board.rows());
            root.put("cols", board.cols());
            root.put("exitA", board.exitA().toSpec());
            root.put("exitB", board.exitB().toSpec());
            ArrayNode arr = root.putArray("vehicles");
            for (Vehicle v : board.vehicles()) {
                ObjectNode n = arr.addObject();
                n.put("id", v.id());
                n.put("length", v.length());
                n.put("orientation", v.orientation().name());
                n.put("at", new Coordinate(v.startCol(), v.startRow()).toAlgebraic());
                n.put("role", v.role().name());
            }
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);
        } catch (Exception e) {
            throw new UncheckedIOException(new java.io.IOException(e));
        }
    }
}
