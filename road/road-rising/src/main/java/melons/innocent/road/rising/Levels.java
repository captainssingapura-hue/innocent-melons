package melons.innocent.road.rising;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How high roads are to lie where nothing is in their way, and where something is. In metres.
 *
 * @param clear  how much higher a road passing over another is, its deck and the headroom under it
 * @param raised how high over the ground a road lies of itself, on the earth made up under it
 * @param portal how far under the ground a road is, at least, where it goes into a tunnel: its box, roof and all
 * @param deep   how far under it comes to be, at least, well inside one that the road goes right through
 */
public record Levels(double clear, double raised, double portal, double deep) implements Scalar {

    /** A tunnel's box and its roof; and what is usual under a city, its tunnels dug from above and covered over. */
    private static final double PORTAL = 6;
    /** The least headroom left under a deck, and the deck: where there is no room for more. */
    private static final double TIGHT = 5.7;
    private static final double DEEP = 10;

    public Levels {
        if (!(clear > 0 && raised >= 0 && portal > 0 && deep >= portal)) {
            throw new IllegalArgumentException("roads clear by " + clear + ", raised by " + raised
                    + ", and in tunnels from " + portal + " down to " + deep);
        }
    }

    /** How much higher than another a road passes over it at least, where it cannot by as much as is wished. */
    double tight() {
        return Math.min(clear, TIGHT);
    }

    /** Roads that lie on the ground, {@code clear} over one another, tunnels as deep as is usual. */
    public Levels(final double clear) {
        this(clear, 0);
    }

    /** The same, {@code raised} over the ground. */
    public Levels(final double clear, final double raised) {
        this(clear, raised, PORTAL, DEEP);
    }
}
