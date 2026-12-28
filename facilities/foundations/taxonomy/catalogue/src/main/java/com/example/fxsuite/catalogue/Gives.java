package com.example.fxsuite.catalogue;

/** What a design may give of itself, each for whoever has need of it; none has to give them all. */
public enum Gives {

    /** The figures an engine goes by, where they differ from its kind's. */
    SHEET("its sheet of figures"),
    /** What it is put together of, and how. */
    PARTS("its parts"),
    /** Its sheet made something to be looked at: boxes and cylinders where that has them. */
    MOCK("its mock"),
    /** It made as finely as asked, for near and for further off. */
    LEVELS("its levels"),
    /** Pictures of it from all sides, for far off. */
    IMPOSTOR("its impostor"),
    /** What is run into and stood on. */
    SOLID("its solid"),
    /** What of it moves or changes: a door open, a wheel turned. */
    STATES("its states");

    private final String said;

    Gives(final String said) {
        this.said = said;
    }

    /** What it is, in words. */
    public String said() {
        return said;
    }
}
