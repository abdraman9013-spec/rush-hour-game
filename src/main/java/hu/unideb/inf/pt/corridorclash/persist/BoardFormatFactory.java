package hu.unideb.inf.pt.corridorclash.persist;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

/**
 * Picks a {@link BoardCodec} from a file extension or format name
 * (Design pattern: Factory Method / Simple Factory).
 */
public final class BoardFormatFactory {
    private final Map<String, BoardCodec> codecs = Map.of(
            "txt", new TxtBoardCodec(),
            "json", new JsonBoardCodec(),
            "xml", new XmlBoardCodec()
    );

    /**
     * Creates the factory with txt, xml, and json codecs.
     */
    public BoardFormatFactory() {
        // codecs registered above
    }

    /**
     * Resolves a codec.
     *
     * @param formatOrPath {@code json} / {@code xml} / {@code txt} or a filename
     * @return codec
     */
    public BoardCodec codec(String formatOrPath) {
        String key = formatOrPath.trim().toLowerCase(Locale.ROOT);
        if (key.contains(".")) {
            int dot = key.lastIndexOf('.') + 1;
            key = key.substring(dot);
        }
        BoardCodec codec = codecs.get(key);
        if (codec == null) {
            throw new IllegalArgumentException("Supported formats: txt, xml, json — not " + formatOrPath);
        }
        return codec;
    }

    /**
     * Resolves a codec from a path.
     *
     * @param path file
     * @return codec
     */
    public BoardCodec codec(Path path) {
        return codec(path.getFileName().toString());
    }
}
