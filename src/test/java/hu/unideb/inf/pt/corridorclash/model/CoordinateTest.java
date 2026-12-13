package hu.unideb.inf.pt.corridorclash.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CoordinateTest {

    @ParameterizedTest
    @CsvSource({"a,0", "b,1", "l,11", "z,25"})
    void columnLabelsRoundTrip(String label, int index) {
        assertEquals(index, Coordinate.parseColumn(label));
        assertEquals(label, Coordinate.columnLabel(index));
    }

    @Test
    void algebraicParse() {
        Coordinate c = Coordinate.parse("c3");
        assertEquals(2, c.col());
        assertEquals(2, c.row());
        assertEquals("c3", c.toAlgebraic());
    }

    @Test
    void rejectsJunk() {
        assertThrows(IllegalArgumentException.class, () -> Coordinate.parse("33"));
        assertThrows(IllegalArgumentException.class, () -> Coordinate.parse("c"));
    }
}
