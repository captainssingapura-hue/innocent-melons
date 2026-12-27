package melons.innocent.extended.engine;

import melons.innocent.parts.core.Made;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * What a piston is made to, in centimetres.
 *
 * @param pin    how far under its crown its pin is
 * @param crown  its crown
 * @param rings  its rings, the top one first
 * @param apart  whether its rings are parts of their own, or made on it
 * @param skirt  its skirt
 * @param bosses what holds its pin
 * @param round  how many flat sides it is round in
 * @param made   what it is made of
 * @param ringed what its rings are made of, where they are apart
 */
public record PistonFigures(double pin, Crown crown, List<Ring> rings, boolean apart, Skirt skirt, Bosses bosses,
                            int round, Made made, Made ringed) {

    public PistonFigures {
        rings = List.copyOf(rings);
    }

    /**
     * A ring.
     *
     * @param called what it is called
     * @param down   how far under the crown its middle is
     * @param high   how high it is
     * @param outer  how far round it is outside
     * @param inner  how far round it is inside
     */
    public record Ring(String called, double down, double high, double outer, double inner) {
    }

    /**
     * Its skirt, a slipper's: only on the two sides its rod pushes it against, cut away fore and aft where the crank's
     * webs pass under it.
     *
     * @param from  how far under the crown it begins
     * @param high  how tall it is
     * @param outer how far round it is outside
     * @param inner how far round it is inside
     * @param share how far along the crank it reaches either side, as a share of how far round it is
     * @param steps how many flat sides each side of it is in
     * @param sharp whether its edges are sharp to the light, or softened
     */
    public record Skirt(double from, double high, double outer, double inner, double share, int steps,
                        boolean sharp) {
    }

    /**
     * What holds its pin, either side of its rod: a ring each, or a wall each, holed for the pin, that holds the skirt.
     *
     * @param out   how far along the crank the middle of each is
     * @param thick how thick each is
     * @param outer how far round a ring is
     * @param inner how far round the hole for the pin is
     * @param wall  a wall's outline, across and up from the pin; none, if they are rings
     */
    public record Bosses(double out, double thick, double outer, double inner, List<Spot> wall) {
        public Bosses {
            wall = List.copyOf(wall);
        }
    }

    /** How far under its crown its foot is. */
    public double tall() {
        return skirt.from() + skirt.high();
    }
}
