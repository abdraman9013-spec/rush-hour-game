package hu.unideb.inf.pt.corridorclash.editor;

import hu.unideb.inf.pt.corridorclash.engine.DefaultLayouts;
import hu.unideb.inf.pt.corridorclash.model.Coordinate;
import hu.unideb.inf.pt.corridorclash.model.Orientation;
import hu.unideb.inf.pt.corridorclash.model.Vehicle;
import hu.unideb.inf.pt.corridorclash.model.VehicleRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardEditorTest {

    @Test
    void addRemoveUndo() {
        BoardEditor editor = new BoardEditor(DefaultLayouts.corridorDuel());
        editor.addVehicle(new Vehicle("Z", 2, Orientation.HORIZONTAL, 0, 0, VehicleRole.OBSTACLE));
        assertTrue(editor.board().find("Z").isPresent());
        editor.removeVehicle("Z");
        assertTrue(editor.board().find("Z").isEmpty());
        editor.undo();
        assertTrue(editor.board().find("Z").isPresent());
    }

    @Test
    void rejectsOverlap() {
        BoardEditor editor = new BoardEditor(DefaultLayouts.corridorDuel());
        assertThrows(IllegalArgumentException.class,
                () -> editor.addVehicle(new Vehicle("Z", 2, Orientation.HORIZONTAL, 0, 2, VehicleRole.OBSTACLE)));
    }

    @Test
    void relocate() {
        BoardEditor editor = new BoardEditor(DefaultLayouts.corridorDuel());
        editor.moveVehicle("H", Coordinate.parse("a6"));
        assertEquals(0, editor.board().require("H").startCol());
    }
}
