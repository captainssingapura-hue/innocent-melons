package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;

/**
 * A wheel of a vehicle and how it is held, worked out once from the vehicle's sheet: in metres, kilograms, newtons and
 * seconds, in a frame whose middle is the vehicle's middle of mass, right across, up, and ahead along.
 *
 * @param at      where its middle is, the vehicle standing on level ground
 * @param radius  how far it reaches from there to the ground
 * @param width   how wide its tyre is
 * @param heavy   how heavy it is, with what goes up and down with it
 * @param usual   what it carries standing
 * @param rate    how stiff its spring is
 * @param tilting how much less stiff that is to one wheel going up as the other goes down, as a share: one, held apart
 * @param bar     how hard the anti-roll bar pushes for each metre it is higher than the wheel opposite
 * @param damped  how it is damped
 * @param up      how far it can rise
 * @param down    how far it can fall
 * @param lock    how far it is steered at most
 * @param driven  whether what drives the vehicle turns it
 * @param braked  how hard its brake holds, full on, in newton metres
 * @param held    and the handbrake
 * @param other   which wheel is opposite; its own number, where none is
 * @param beam    how heavy its share is of the one stiff beam it and the wheel opposite are on; nought, on none
 * @param rocks   whether the two are on a beam that rocks about its middle, so that one falls as the other rises
 * @param rounded whether its tyre is round across, to roll on as it leans, and not flat
 * @param drifts  how far askew it goes for as much of its hold, as a share of what the vehicle's tyres do on the whole:
 *                a wide one little for what it carries, a narrow one far
 */
public record Corner(Spot at, double radius, double width, double heavy, double usual, double rate, double tilting,
                     double bar, Damper damped, double up, double down, double lock, boolean driven, double braked,
                     double held, int other, double beam, boolean rocks, boolean rounded, double drifts) {

    /** How far a tyre is pressed in standing, as a share of its radius; how well it is damped of itself. */
    private static final double PRESSED = 0.04;
    private static final double TYRE_DAMPED = 0.15;
    private static final double G = 9.81;
    /** How much of a wheel's weight is out at its rim. */
    private static final double RIM = 0.7;
    /** How long the part of a tyre on the ground is, as a share of its radius. */
    private static final double FLAT = 0.6;

    /** How stiff its tyre is. */
    double stiff() {
        return usual / (PRESSED * radius);
    }

    /**
     * How hard its tyre is damped, for each metre a second: for the wheel, which goes up and down on it by itself;
     * where no spring is between them, for all of the vehicle that it carries.
     */
    double tyreDamped() {
        return 2 * TYRE_DAMPED * Math.sqrt(stiff() * (rate > 0 ? heavy : usual / G));
    }

    /** How far it reaches with nothing on it. */
    double round() {
        return radius * (1 + PRESSED);
    }

    /** How heavy it is to turn about its axle. */
    double turning() {
        return RIM * heavy * radius * radius;
    }

    /** How much of it is on the ground, in square metres. */
    double flat() {
        return width * FLAT * radius;
    }
}
