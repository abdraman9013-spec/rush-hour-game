package hu.unideb.inf.pt.corridorclash.command;

/**
 * Undoable action (Design pattern: Command) used by the board editor.
 */
public interface GameCommand {

    /**
     * Applies the action.
     */
    void execute();

    /**
     * Restores the previous editor state.
     */
    void undo();

    /**
     * @return short label for the history list
     */
    String label();
}
