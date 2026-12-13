package hu.unideb.inf.pt.corridorclash.persist;

import hu.unideb.inf.pt.corridorclash.model.Board;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads and writes one level format (txt, xml or json).
 */
public interface BoardCodec {

    /**
     * @return {@code txt}, {@code xml} or {@code json}
     */
    String format();

    /**
     * Parses a document.
     *
     * @param text file contents
     * @return board
     */
    Board read(String text);

    /**
     * Serializes a board.
     *
     * @param board position
     * @return document
     */
    String write(Board board);

    /**
     * Loads a path.
     *
     * @param path file
     * @return board
     * @throws IOException on I/O error
     */
    default Board load(Path path) {
        try {
            return read(Files.readString(path));
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot read " + path, e);
        }
    }

    /**
     * Saves a path, creating parent folders as needed.
     *
     * @param board position
     * @param path  file
     */
    default void save(Board board, Path path) {
        try {
            Path abs = path.toAbsolutePath();
            if (abs.getParent() != null) {
                Files.createDirectories(abs.getParent());
            }
            Files.writeString(path, write(board));
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot write " + path, e);
        }
    }
}
