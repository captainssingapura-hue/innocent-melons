package melons.innocent.frame.running;

/** The heavy pickup's axles, by how many times its propeller shaft turns to its wheels' once. */
public enum HeavyAxles {
    /** As it comes: 41 teeth to 11, as they are drawn. */
    STANDARD("3.73", 41.0 / 11),
    /** For pulling, or for tall tyres. */
    PULLING("4.30", 4.30);

    private final String title;
    private final double turns;

    HeavyAxles(final String title, final double turns) {
        this.title = title;
        this.turns = turns;
    }

    /** What they are called. */
    public String title() {
        return title;
    }

    /** How many times the shaft turns to a wheel's once. */
    public double turns() {
        return turns;
    }
}
