package hu.unideb.inf.pt.corridorclash.log;

/**
 * Observer of game-journal events (Design pattern: Observer).
 */
public interface GameEventListener {

    /**
     * Receives one journal entry.
     *
     * @param event payload
     */
    void onEvent(GameEvent event);
}
