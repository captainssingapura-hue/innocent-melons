package melons.innocent.extended.running;

/** Where an automatic gearbox's lever is. */
public enum Lever {

    /** Its last shaft held still. */
    P("Park"),
    R("Reverse"),
    N("Neutral"),

    /** It changes by itself. */
    D("Drive"),

    /** It changes when it is told to. */
    M("Manual");

    private final String title;

    Lever(final String title) {
        this.title = title;
    }

    /** What it is called. */
    public String title() {
        return title;
    }

    /** Whether nothing is turned through it. */
    public boolean out() {
        return this == P || this == N;
    }

    /** Whether it goes ahead. */
    public boolean ahead() {
        return this == D || this == M;
    }
}
