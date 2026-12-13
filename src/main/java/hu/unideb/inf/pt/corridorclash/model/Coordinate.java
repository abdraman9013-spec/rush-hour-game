package hu.unideb.inf.pt.corridorclash.model;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Human-facing square on an N×M board: columns {@code a, b, c, ...} and rows {@code 1, 2, 3, ...}.
 * Internally the engine uses 0-based indices. Row 1 is the top printed row.
 */
public final class Coordinate {
    private static final Pattern TOKEN = Pattern.compile("^([a-zA-Z]+)(\\d+)$");

    private final int col; // 0-based
    private final int row; // 0-based

    /**
     * Creates a coordinate from 0-based indices.
     *
     * @param col 0-based column
     * @param row 0-based row
     */
    public Coordinate(int col, int row) {
        if (col < 0 || row < 0) {
            throw new IllegalArgumentException("Column and row must be >= 0");
        }
        this.col = col;
        this.row = row;
    }

    /**
     * @return 0-based column
     */
    public int col() {
        return col;
    }

    /**
     * @return 0-based row
     */
    public int row() {
        return row;
    }

    /**
     * Converts a 0-based column to letters ({@code 0 -> a}, {@code 26 -> aa}).
     *
     * @param col 0-based column
     * @return letter label
     */
    public static String columnLabel(int col) {
        if (col < 0) {
            throw new IllegalArgumentException("col");
        }
        StringBuilder sb = new StringBuilder();
        int n = col + 1;
        while (n > 0) {
            n--;
            sb.append((char) ('a' + (n % 26)));
            n /= 26;
        }
        return sb.reverse().toString();
    }

    /**
     * Parses a column label such as {@code a} or {@code c}.
     *
     * @param label letters
     * @return 0-based column
     */
    public static int parseColumn(String label) {
        String s = label.trim().toLowerCase(Locale.ROOT);
        if (s.isEmpty() || !s.chars().allMatch(ch -> ch >= 'a' && ch <= 'z')) {
            throw new IllegalArgumentException("Bad column: " + label);
        }
        int n = 0;
        for (int i = 0; i < s.length(); i++) {
            n = n * 26 + (s.charAt(i) - 'a' + 1);
        }
        return n - 1;
    }

    /**
     * Parses tokens like {@code c3} (column c, row 3).
     *
     * @param token coordinate text
     * @return coordinate
     */
    public static Coordinate parse(String token) {
        Matcher m = TOKEN.matcher(token.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException("Coordinate must look like c3, got: " + token);
        }
        int col = parseColumn(m.group(1));
        int row = Integer.parseInt(m.group(2)) - 1;
        if (row < 0) {
            throw new IllegalArgumentException("Row must be >= 1");
        }
        return new Coordinate(col, row);
    }

    /**
     * @return algebraic notation, for example {@code c3}
     */
    public String toAlgebraic() {
        return columnLabel(col) + (row + 1);
    }

    @Override
    public String toString() {
        return toAlgebraic();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Coordinate that)) {
            return false;
        }
        return col == that.col && row == that.row;
    }

    @Override
    public int hashCode() {
        return Objects.hash(col, row);
    }
}
