package melons.innocent.parts.panels;

import com.example.fxsuite.existence.Things;
import com.example.fxsuite.taxonomy.Leaf;

/**
 * One control or instrument on a panel, in centimetres from the panel's middle, seen from before it.
 *
 * @param sort   what sort it is
 * @param wired  the name of what it is wired to; two wired to one thing go together, a knob and the screen over it
 * @param label  what is written under it; nothing, where nothing is
 * @param across how far to the right its middle is
 * @param up     and how far up
 * @param wide   how wide it is
 * @param high   and how high
 * @param places how many places a lever clicks into, from its top to its foot; nought, of what is none
 */
public record Fitting(Sort sort, String wired, String label, double across, double up, double wide, double high,
                      int places) {

    /** How much room what is written under it takes, in centimetres. */
    static final double UNDER = 1.5;
    /** How far a lever's handle goes to either side of its middle, of how high the lever is. */
    private static final double SLIDES = 0.38;

    /** What there is to fit, each a kind of its own by how a hand works it or an eye reads it. */
    public enum Sort {
        BUTTON(new Things.Button()),
        SWITCH(new Things.Switch()),
        KNOB(new Things.Knob()),
        LEVER(new Things.Lever()),
        GAUGE(new Things.Gauge()),
        LAMP(new Things.Lamp()),
        SCREEN(new Things.Screen());

        private final Leaf<?> kind;

        Sort(final Leaf<?> kind) {
            this.kind = kind;
        }

        public Leaf<?> kind() {
            return kind;
        }

        /** Whether a hand works it. */
        public boolean worked() {
            return kind.parent().equals(new Things.Control());
        }
    }

    public Fitting {
        if (sort == Sort.LEVER != places > 1) {
            throw new IllegalArgumentException("a lever, and nothing else, clicks into places: " + wired);
        }
    }

    /** One that is no lever. */
    public Fitting(final Sort sort, final String wired, final String label, final double across, final double up,
                   final double wide, final double high) {
        this(sort, wired, label, across, up, wide, high, 0);
    }

    /** How far over its middle a lever's handle is, slid down so much of its way, from nought to one. */
    public double slid(final double share) {
        return SLIDES * high * (1 - 2 * share);
    }

    /** Whether ({@code x}, {@code y}) is on it, or on what is written under it. */
    boolean holds(final double x, final double y) {
        return Math.abs(x - across) <= wide / 2 && y <= up + high / 2 && y >= foot();
    }

    /** How low it reaches, with what is written under it. */
    double foot() {
        return up - high / 2 - (label.isEmpty() ? 0 : UNDER);
    }

    boolean meets(final Fitting other) {
        return Math.abs(across - other.across) < (wide + other.wide) / 2 && foot() < other.up + other.high / 2
                && other.foot() < up + high / 2;
    }
}
