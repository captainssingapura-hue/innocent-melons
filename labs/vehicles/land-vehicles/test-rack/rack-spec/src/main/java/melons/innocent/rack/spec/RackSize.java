package melons.innocent.rack.spec;

/**
 * The sizes a test rack comes in. Every figure is chosen here, for what is to stand on it: no maker's rack is copied.
 */
public enum RackSize {

    /** For cars and pickups: a post for each wheel, 40 cm of movement, a belt under each, tyres to 36 cm wide. */
    LIGHT(new RackFigures(new Bed(290, 620, 20, 6, 22),
            new Post(40, 5, 4, 1.6, 21, new Saddle(60, 56, 4), new Pan(46, 52, 2, 6))
            .with(new Belt(36, 0.1, 5, 40)),
            new Stand(15, 70, 5.5, 0.8, new Saddle(54, 34, 3)))),

    /** For trucks: longer, pans and belts wide enough for twin tyres side by side, each post for some ten tonnes. */
    HEAVY(new RackFigures(new Bed(330, 1_100, 24, 7, 22),
            new Post(50, 8.5, 6.5, 2.4, 21, new Saddle(74, 66, 5), new Pan(74, 52, 3, 7))
            .with(new Belt(68, 0.15, 6, 38)),
            new Stand(40, 105, 8, 1.2, new Saddle(54, 40, 4))));

    private final RackFigures figures;

    RackSize(final RackFigures figures) {
        this.figures = figures;
    }

    /** Its figures. */
    public RackFigures figures() {
        return figures;
    }
}
