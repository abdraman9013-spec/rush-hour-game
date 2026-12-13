package hu.unideb.inf.pt.corridorclash.model;

/**
 * Immutable axis of a vehicle. A vehicle never rotates.
 */
public enum Orientation {
    /** Occupies consecutive columns in one row. */
    HORIZONTAL,
    /** Occupies consecutive rows in one column. */
    VERTICAL
}
