package de.pdzierzon.reissbrett.site;

/** Result of comparing one position of a site with the world. */
public enum BlockStatus {
    /** A block is planned, the world has air or something replaceable. */
    MISSING,
    /** The planned block is there, and all properties named in the blueprint match. */
    CORRECT,
    /**
     * The planned block is there, but at least one property named in the blueprint differs. Or the world has the
     * material that only needs to be worked on, for example dirt for a dirt path.
     */
    WRONG_STATE,
    /** A block is planned, the world has a different one that is not replaceable. */
    WRONG_BLOCK,
    /** Nothing is planned, but the world has a block that is not replaceable. */
    OBSTRUCTED,
    /** Nothing is planned, and the world has air, something replaceable or the ground that the site stands in. */
    EMPTY;

    /** Whether the blueprint has a block here. */
    public boolean isPlanned() {
        return this != OBSTRUCTED && this != EMPTY;
    }

    /** Whether the world has a block here that must be removed or changed. */
    public boolean isDeviation() {
        return this == WRONG_STATE || this == WRONG_BLOCK || this == OBSTRUCTED;
    }
}
