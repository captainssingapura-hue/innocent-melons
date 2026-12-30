package melons.innocent.core.onboard;

import melons.innocent.core.flying.Craft;
import melons.innocent.core.flying.MovedBy;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Airspeeds;
import melons.innocent.core.vehicles.Flown;

/**
 * What a system on board has to know of the aeroplane it flies, once and for all: in metres, kilograms and radians.
 *
 * @param mass    how heavy it is
 * @param turning how hard it is to turn about each of its ways
 * @param gives   how hard each control all the way over turns it, for each newton a square metre of the air's push
 * @param swings  how hard the stick all the way over turns it however fast it goes, in newton metres: by a rotor leant
 *                over it that carries its weight; nought, of one on wings
 * @param damps   how hard the air holds it back from turning, for each radian a metre gone
 * @param speeds  how fast it goes at what
 * @param flown   how it is to be flown
 * @param watts   how much power it has
 * @param stands  how far its nose is up as it stands on its wheels; nought, where it has none
 * @param wheels  how far from its other wheels the one is that the pedals steer; nought, where none is
 * @param bears   how many times its own weight its wings bear
 */
public record Figures(double mass, Spot turning, Spot gives, double swings, Spot damps, Airspeeds speeds, Flown flown, double watts,
                      double stands, double wheels, double bears) {

    private static final double G = 9.81;
    /** How wide a turn there is room for, in metres, how much of what it leans at the most it leans in it, and how many
     * times as fast as it stalls it goes at the least. */
    private static final double ROUND = 1_500;
    private static final double LEANS = 0.8;
    private static final double FLIES = 1.35;

    private Figures(final Craft craft, final MovedBy.Winged by) {
        this(craft.mass(), craft.turning(), by.wings().gives(), by.blown().map(one -> craft.mass() * G
                * Math.sin(one.tilts()) * one.fan().at().length()).orElse(0.0), by.wings().damps(), by.speeds(), craft.flown(), craft
                .watts(), new Stance(craft).pitch(), new Stance(craft).wheels(), by.bears());
    }

    /** Those of {@code craft}, which is an aeroplane. */
    public Figures(final Craft craft) {
        this(craft, (MovedBy.Winged) craft.by());
    }

    /** How hard each control all the way over turns it, the air pushing so hard, in newtons a square metre. */
    Spot turned(final double hard) {
        return gives.times(hard).plus(new Spot(swings, 0, swings));
    }

    /** Slower than this it does not fly, so much of its flaps down. */
    public double stalls(final double flaps) {
        return speeds.stalls() + (speeds.lands() - speeds.stalls()) * flaps;
    }

    /** How fast it flies from strip to strip near them: as fast as it cruises, but no faster than lets it turn there.
     * */
    public double near() {
        return Math.min(speeds.cruises(), Math.max(FLIES * speeds.stalls(), Math.sqrt(ROUND * G * Math.tan(LEANS * flown
                .banks()))));
    }
}
