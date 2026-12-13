package hu.unideb.inf.pt.corridorclash.persist;

import hu.unideb.inf.pt.corridorclash.model.Board;

import java.util.List;
import java.util.Optional;

/**
 * Persistence port for edited boards (Design pattern: Repository).
 */
public interface BoardRepository {

    /**
     * Inserts or replaces a named board.
     *
     * @param name   unique name
     * @param board  position
     * @param format storage format
     * @return stored row
     */
    SavedBoard save(String name, Board board, String format);

    /**
     * @param id primary key
     * @return row
     */
    Optional<SavedBoard> findById(long id);

    /**
     * @param name unique name
     * @return row
     */
    Optional<SavedBoard> findByName(String name);

    /**
     * @return all rows, newest first
     */
    List<SavedBoard> list();

    /**
     * Deletes a row.
     *
     * @param id primary key
     * @return true if a row was deleted
     */
    boolean delete(long id);
}
