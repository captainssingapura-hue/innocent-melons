package melons.innocent.grounds.walk;

/**
 * How far off what is of a land is drawn as it is, and not as something simpler or not at all. As a map has it unless a
 * run says: {@code -Dland.growth.trees=} metres for trees, where they are not baked, {@code -Dland.growth.shadows=} for
 * the trees that cast shadows, {@code -Dland.growth.low=} for what grows low, beyond which the land's own cover is what
 * is seen; and {@code -Dland.lens=} how many times nearer than it is the land is taken to be, whose blocks open by how
 * near they are: for a film through a long lens, until a block opens by what the camera itself sees.
 *
 * @param trees   how far off every tree is drawn, in metres
 * @param shadows how near a tree must be for its shadow
 * @param low     how far off what grows low is drawn
 * @param nearer  how many times nearer the land is taken to be, one at the least
 * @param ground  whether the land's own ground is drawn: not, where something else draws it
 */
public record Reach(double trees, double shadows, double low, double nearer, boolean ground) {

    public Reach {
        nearer = Math.max(1, nearer);
    }

    /** As the run says. */
    public Reach() {
        this(new Said().number("land.growth.trees", "winter".equals(System
                .getProperty("land.growth.woods")) ? 9_000 : 4_000), new Said().number("land.growth.shadows", 300),
                        new Said()
                .number("land.growth.low", 700), new Said().number("land.lens", 1));
    }

    /**
     * All of it as it truly is, looked at from no further than {@code metres}: every tree with its shadow, all that
     * grows low, and the land as fine as it is walked. For a thing to hold others to, and dear.
     */
    public Reach(final double metres) {
        this(metres, metres, metres, metres);
    }

    private Reach(final double trees, final double shadows, final double low, final double nearer) {
        this(trees, shadows, low, nearer, true);
    }

    /** The same, of all that is on the land and not of its ground. */
    public Reach groundless() {
        return new Reach(trees, shadows, low, nearer, false);
    }

    private record Said() {

        private double number(final String option, final double otherwise) {
            return Double.parseDouble(System.getProperty(option, Double.toString(otherwise)));
        }
    }
}
