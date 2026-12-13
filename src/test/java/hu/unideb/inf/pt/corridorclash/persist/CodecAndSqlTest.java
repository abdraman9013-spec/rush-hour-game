package hu.unideb.inf.pt.corridorclash.persist;

import hu.unideb.inf.pt.corridorclash.engine.DefaultLayouts;
import hu.unideb.inf.pt.corridorclash.model.Board;
import hu.unideb.inf.pt.corridorclash.model.Vehicle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodecAndSqlTest {
    private final BoardFormatFactory factory = new BoardFormatFactory();

    @ParameterizedTest
    @ValueSource(strings = {"txt", "xml", "json"})
    void roundTripDefaultLayout(String format) {
        Board original = DefaultLayouts.corridorDuel();
        BoardCodec codec = factory.codec(format);
        String doc = codec.write(original);
        Board restored = codec.read(doc);
        restored.validateIntegrity();
        assertEquals(original.rows(), restored.rows());
        assertEquals(original.cols(), restored.cols());
        assertEquals(original.exitA(), restored.exitA());
        assertEquals(original.exitB(), restored.exitB());
        assertEquals(original.vehicles().size(), restored.vehicles().size());
        for (Vehicle v : original.vehicles()) {
            Vehicle w = restored.require(v.id());
            assertEquals(v.length(), w.length());
            assertEquals(v.orientation(), w.orientation());
            assertEquals(v.startCol(), w.startCol());
            assertEquals(v.startRow(), w.startRow());
            assertEquals(v.role(), w.role());
        }
    }

    @Test
    void h2RepositoryPersistsAndReloads() {
        JdbcBoardRepository repo = JdbcBoardRepository.inMemory("codec-sql-test");
        Board original = DefaultLayouts.corridorDuel();
        SavedBoard row = repo.save("corridor", original, "json");
        assertTrue(row.id() > 0);
        Board loaded = repo.toBoard(repo.findByName("corridor").orElseThrow());
        loaded.validateIntegrity();
        assertEquals(original.vehicles().size(), loaded.vehicles().size());
        assertEquals(1, repo.list().size());
        assertTrue(repo.delete(row.id()));
        assertTrue(repo.list().isEmpty());
    }
}
