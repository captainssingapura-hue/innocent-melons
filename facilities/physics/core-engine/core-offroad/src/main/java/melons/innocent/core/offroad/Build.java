package melons.innocent.core.offroad;

import melons.innocent.core.free.Body;
import melons.innocent.core.free.Bulk;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Leaning;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Rotary;

import java.util.List;
import java.util.Optional;

/**
 * All the engine goes by of a vehicle, worked out once from its sheet ({@link FromSheet}): in metres, kilograms,
 * newtons and seconds.
 *
 * @param mass    how heavy it is
 * @param middle  where its middle of mass is from its own nought, which is on the ground under its front axle
 * @param turning how heavy it is to turn about its middle: about the way across, the way up and the way along
 * @param corners its wheels, the front ones first
 * @param fills   its bodywork as the core's collision engine has it: boxes about its middle of mass, in centimetres
 * @param feelers the spots of its bodywork that feel the land, from its middle of mass
 * @param grip    how much its tyres hold on dry asphalt, as a share of what each carries
 * @param power   what drives it
 * @param low     whether it has a low range, and its driven wheels made to turn as one in it
 * @param reach   how far from its middle anything of it reaches
 * @param leaning how whoever rides it leans it, if its wheels are in one line
 * @param steadied whether its engine is held back as soon as the wheels it turns slide any way at all
 * @param rotary  what it flies by, if it flies too
 */
public record Build(double mass, Spot middle, Spot turning, List<Corner> corners,
                    melons.innocent.core.collision.Body fills, List<Spot> feelers, double grip, Power power,
                    boolean low, double reach, Optional<Leaning> leaning, boolean steadied, Optional<Rotary> rotary) {

    /** The density of the air, in kilograms a cubic metre. */
    static final double AIR = 1.2;
    /** How much faster than its fastest its wheels turn when its engine turns them no faster. */
    private static final double PAST = 1.1;

    public Build {
        corners = List.copyOf(corners);
        feelers = List.copyOf(feelers);
    }

    /** What of it comes to things. */
    public Bulk bulk() {
        return new Bulk(fills, feelers);
    }

    /** How many of its wheels are driven. */
    int driven() {
        return (int) corners.stream().filter(Corner::driven).count();
    }

    /**
     * How fast its engine turns its wheels at the most, in metres a second: a little faster than it goes on the level
     * with all its power spent on the air; and no faster than it is let go.
     */
    double top() {
        return Math.min(PAST * Math.cbrt(2 * power.watts() / (AIR * power.drag())), power.fastest());
    }

    /** How far its steered wheels turn at most, in radians. */
    public double lock() {
        return corners.stream().mapToDouble(Corner::lock).max().orElse(0);
    }

    /** How far its front axle is before its back one. */
    public double wheelbase() {
        return corners.getFirst().at().along() - corners.getLast().at().along();
    }
}
