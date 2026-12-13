package hu.unideb.inf.pt.corridorclash.persist;

import java.time.Instant;

/**
 * Row stored in the relational {@code boards} table.
 *
 * @param id        generated key
 * @param name      unique label
 * @param rows      N
 * @param cols      M
 * @param format    txt/xml/json
 * @param payload   document
 * @param createdAt insert time
 */
public record SavedBoard(long id, String name, int rows, int cols, String format, String payload, Instant createdAt) {
}
