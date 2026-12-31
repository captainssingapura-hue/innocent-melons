package melons.innocent.core.onboard;

import melons.innocent.core.air.Air;
import melons.innocent.core.flying.Craft;
import melons.innocent.core.flying.Flight;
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
 * @param pulls   how hard its engines pull
 * @param stands  how far its nose is up as it stands on its wheels; nought, where it has none
 * @param wheels  how far from its other wheels the one is that the pedals steer; nought, where none is
 * @param bears   how many times its own weight its wings bear
 */
public record Figures(double mass, Spot turning, Spot gives, double swings, Spot damps, Airspeeds speeds, Flown flown,
                      Pulls pulls, double stands, double wheels, double bears, boolean spoiled, double steeper) {

    private static final double G = 9.81;
    /** How wide a turn there is room for, in metres, how much of what it leans at the most it leans in it, and how many
     * times as fast as it stalls it goes at the least. */
    private static final double ROUND = 1_500;
    private static final double LEANS = 0.8;
    private static final double FLIES = 1.35;
    /** How hard the air holds it back, slow, for how heavy it is. */
    private static final double HELD = 0.1;
    /** How tight what is small turns along the ground, in metres; and how much wider than its wheels are apart. */
    private static final double TIGHT = 13;
    private static final double ROUNDS = 1.7;
    /** Lighter or heavier by no more than this, of all it weighs, it is reckoned as it was. */
    private static final double AS_GOOD = 1e-3;
    /** How far its flaps are down to take off; and where it is slippery, at the most: an engine less, more would hold
     * it
     * back. */
    private static final double OFF = 0.5;
    private static final double OFF_JETS = 0.25;
    /** How many times as fast as it stalls it is kept at the least; and it leans no further than has this for its
     * cosine. */
    private static final double LEAST = 1.15;
    private static final double FLATTEST = 0.4;

    private Figures(final Craft craft, final MovedBy.Winged by) {
        this(craft.mass(), craft.turning(), by.wings().gives(), by.blown().map(one -> craft.mass() * G
                * Math.sin(one.tilts()) * one.fan().at().length()).orElse(0.0), by.wings().damps(), by.speeds(),
                craft.flown(), new Pulls(craft, by),
                        new Stance(craft).pitch(), new Stance(craft).wheels(), by.bears(), by.wings().spoiled(),
                                by.wings().steeper());
    }

    /** Those of {@code craft}, which is an aeroplane. */
    public Figures(final Craft craft) {
        this(craft, (MovedBy.Winged) craft.by());
    }

    /** Those of {@code now}, by what it weighs just then: on its sheet it is said for a full tank. */
    public Figures(final Flight now) {
        this(new Figures(now.craft().burnt(-now.supply().spent())), now.craft().mass());
    }

    private Figures(final Figures full, final double mass) {
        this(mass, full.turning.times(mass / full.mass), full.gives, full.swings * mass / full.mass, full.damps,
                full.speeds.heavier(mass / full.mass), full.flown, full.pulls, full.stands, full.wheels, full.bears,
                        full.spoiled, full.steeper);
    }

    /** The same so heavy, which what it is to go at goes by; nought, that is not known. */
    Figures weighing(final double other) {
        return other <= 0 || Math.abs(other / mass - 1) < AS_GOOD ? this : new Figures(this, other);
    }

    /** The same with its flaps not to go further down than this, so that it is to go faster for that. */
    Figures flapped(final double most) {
        return new Figures(mass, turning, gives, swings, damps, speeds.landing(stalls(most)), flown, pulls, stands,
                wheels, bears, spoiled, steeper);
    }

    /** How hard each control all the way over turns it, the air pushing so hard, in newtons a square metre. */
    Spot turned(final double hard) {
        return gives.times(hard).plus(new Spot(swings, 0, swings));
    }

    /** How tight it turns along the ground, in metres: no tighter than its wheels are apart allows. */
    double tight() {
        return Math.max(TIGHT, ROUNDS * Math.abs(wheels));
    }

    /** How long the way it goes is in coming after its nose, in seconds, the air pushing so hard: the heavier it is for
     * its wings, and the slower, the longer. */
    double late(final double hard, final double fast) {
        return steeper > 0 ? mass * fast / hard / steeper : 0;
    }

    /** How far its flaps are down to take off, and as long as it is slow. */
    double off() {
        return slippery() ? speeds.stops().stream().filter(stop -> stop <= OFF_JETS).reduce(Math::max).orElse(OFF_JETS)
                : OFF;
    }

    /**
     * How slow it is to be let become in the air, going as {@code now}: some way over its stall as its flaps are just
     * then, which are long on their way, and leaning as it does.
     */
    double least(final Readings now) {
        return LEAST * stalls(now.flaps()) / Math.sqrt(Math.max(FLATTEST, Math.cos(now.bank())));
    }

    /** Whether it goes on far with its engines idling, and is long in slowing. */
    boolean slippery() {
        return pulls.jets().isPresent();
    }

    /** How fast it could climb by what its engines pull harder than it takes to go on, going as {@code now}. */
    double spares(final Readings now) {
        return Math.max(0, pulls.all(now) * now.run() / mass / G - HELD) * now.fast();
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

    /** How fast it is to go, asked to go at {@code speed}, going as {@code now}: high up, as the air lets it. */
    double sensibly(final double speed, final Readings now) {
        return Math.min(speed, speeds.sonic() * new Air(Air.USUAL * now.thin(), new Spot(0, 0, 0)).sound() * Math.sqrt(
                now.thin()));
    }
}
