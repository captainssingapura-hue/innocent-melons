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
 */
public record Fitting(Sort sort, String wired, String label, double across, double up, double wide, double high) {

    /** How much room what is written under it takes, in centimetres. */
    static final double UNDER = 1.5;

    /** What there is to fit, each a kind of its own by how a hand works it or an eye reads it. */
    public enum Sort {
        BUTTON(new Things.Button()),
        SWITCH(new Things.Switch()),
        KNOB(new Things.Knob()),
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
