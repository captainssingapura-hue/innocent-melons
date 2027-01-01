package melons.innocent.core.flying;

import java.util.List;
import java.util.stream.Stream;

import melons.innocent.core.air.Air;
import melons.innocent.core.air.Blades;
import melons.innocent.core.air.Disc;
import melons.innocent.core.free.Body;
import melons.innocent.core.free.Bulk;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Flown;

/**
 * All the engine goes by of an aircraft, worked out once from its sheet ({@link FromSheet}): in metres, kilograms,
 * newtons and seconds.
 *
 * @param mass    how heavy it is
 * @param middle  where its middle of mass is from its own nought, which is on the ground under its middle
 * @param turning how hard it is to turn about its middle: about the way across, the way up and the way along
 * @param bulk    what of it comes to things
 * @param fans    its rotors, each from its middle of mass
 * @param by      how those move it
 * @param flown   how it is flown
 * @param nimble  how quickly it follows what is asked of it
 * @param watts   how much power there is for its rotors at the most
 * @param drag    its drag area, in square metres
 * @param reach   how far from its middle anything of it reaches
 * @param legs    what it rolls on, if it does
 */
public record Craft(double mass, Spot middle, Spot turning, Bulk bulk, List<Fan> fans, MovedBy by, Flown flown,
                    Nimble nimble, double watts, double drag, double reach, List<Sprung> legs) {

    /** The density of the air, in kilograms a cubic metre. */
    static final double AIR = Air.USUAL;
    /** Standing, how quickly it is kept from tipping, a second. */
    private static final double STEADIES = 3;

    public Craft {
        fans = List.copyOf(fans);
        legs = List.copyOf(legs);
    }

    /** Whether all of its rotors are still driven; one at the tail may have broken off from what drives it. */
    public boolean whole() {
        return !(by instanceof MovedBy.Tilting tilting) || tilting.drives();
    }

    /** The same, its tail rotor driven or not, if it has one. */
    Craft tailed(final boolean driven) {
        return by instanceof MovedBy.Tilting tilting && tilting.drives() != driven ? new Craft(mass, middle, turning,
                bulk, fans, tilting.driven(driven), flown, nimble, watts, drag, reach, legs) : this;
    }

    /** The same so many kilograms of fuel on, which was spread through all of it as evenly as the rest. */
    public Craft burnt(final double fuel) {
        return fuel == 0 ? this : new Craft(mass - fuel, middle, turning.times(1 - fuel / mass), bulk, fans, by, flown,
                nimble, watts, drag, reach, legs);
    }

    /** The same with its pods turned as {@code other} has them. */
    Craft swivelled(final MovedBy.Swivelled other) {
        return other.equals(by) ? this : new Craft(mass, middle, turning, bulk, List.of(other.turned(other.left())
                .fan(), other.turned(other.right()).fan()), other, flown, nimble, watts, drag, reach, legs);
    }

    /** The same with its propellers turned as {@code other} has them. */
    Craft floating(final MovedBy.Floating other) {
        return other.equals(by) ? this : new Craft(mass, middle, turning, bulk, other.propellers().stream().map(
                Feathered::fan).toList(), other, flown, nimble, watts, drag, reach, legs);
    }

    /** The same as it is set down: its pods up, if it has any; its propellers ahead, if those swivel. */
    Craft upright() {
        return switch (by) {
            case MovedBy.Swivelled swivelled -> swivelled(swivelled.at(Math.PI / 2));
            case MovedBy.Floating floating -> floating(floating.set());
            default -> this;
        };
    }

    /** One that stands on whatever of it is lowest. */
    public Craft(final double mass, final Spot middle, final Spot turning, final Bulk bulk, final List<Fan> fans,
                 final MovedBy by, final Flown flown, final Nimble nimble, final double watts, final double drag,
                 final double reach) {
        this(mass, middle, turning, bulk, fans, by, flown, nimble, watts, drag, reach, List.of());
    }

    /**
     * How it stands on its legs on level ground: turned so, from level, its middle so high over that.
     *
     * @param turned how
     * @param high   how high
     */
    public record Standing(Turn turned, double high) {
    }

    /** That, of one that has legs before its middle and behind it. */
    public Standing standing() {
        final Spot front = foot(true);
        final Spot line = front.minus(foot(false));
        final Turn turned = new Turn(new Spot(1, 0, 0), Math.atan2(line.up(), line.along()));
        return new Standing(turned, -turned.turned(front).up());
    }

    /** Where the wheels before its middle touch, or those behind it, as it stands. */
    private Spot foot(final boolean before) {
        return legs.stream().map(Sprung::leg).filter(leg -> leg.at().along() > 0 == before).map(leg -> new Spot(0, leg
                .at().up() - leg.radius(), leg.at().along())).findFirst().orElseThrow();
    }

    /** Its rotors as it is set down: standing, or, kept at one speed, turning at that and ready to go. */
    public List<Spin> set() {
        return switch (by) {
            case MovedBy.Speeds speeds -> fans.stream().map(fan -> new Spin()).toList();
            case MovedBy.Tilting tilting -> List.of(new Spin(tilting.main().turns(), 0, 0), new Spin(tilting.tail()
                    .turns(), 0, 0));
            case MovedBy.Paired paired -> List.of(new Spin(paired.front().turns(), 0, 0), new Spin(paired.rear()
                    .turns(), 0, 0));
            case MovedBy.Stacked stacked -> List.of(new Spin(stacked.upper().turns(), 0, 0), new Spin(stacked.lower()
                    .turns(), 0, 0));
            case MovedBy.Swivelled swivelled -> List.of(new Spin(swivelled.left().turns(), 0, 0), new Spin(swivelled
                    .right().turns(), 0, 0));
            case MovedBy.Winged winged -> Stream.concat(winged.propellers().stream().map(one -> new Spin(one.turns(), 0,
                    0)), winged.blown().map(one -> new Spin()).stream()).toList();
            case MovedBy.Floating floating -> floating.propellers().stream().map(one -> new Spin(one.turns(), 0, 0))
                    .toList();
        };
    }

    /** The rotors that lift it, for a tick: it going as {@code body} does, they as {@code spins}; in air so {@code
     * thick}. */
    Lifting lifting(final Body body, final List<Spin> spins, final double high, final double pull,
                    final double thick) {
        return switch (by) {
            case MovedBy.Speeds speeds -> new Several(this, speeds, spins, thick);
            case MovedBy.Tilting tilting -> new MainAndTail(this, tilting, spins, high, pull, thick).going(body);
            case MovedBy.Paired paired -> new Tandem(this, paired, spins, high, pull, thick).going(body);
            case MovedBy.Stacked stacked -> new Coaxial(this, stacked, spins, high, pull, thick).going(body);
            case MovedBy.Swivelled swivelled -> new Swivelling(this, swivelled, spins, high, pull, thick).going(body);
            case MovedBy.Floating floating -> new Buoyed(this, floating, spins, high, pull, thick);
            case MovedBy.Winged winged -> throw new IllegalStateException("no rotor lifts it");
        };
    }

    /** What stops {@code body}, which is one, from tipping any way. */
    Spot steadied(final Body body) {
        final Spot spins = body.spins();
        return new Spot(-STEADIES * turning.across() * spins.dot(body.way(new Spot(1, 0, 0))), 0, -STEADIES * turning
                .along() * spins.dot(body.way(new Spot(0, 0, 1))));
    }

    /** Whether it can be left to stand and not be worked out: not with its rotors to be kept turning. */
    boolean rests(final Supply supply) {
        return by instanceof MovedBy.Speeds || supply.steady() <= 0;
    }

    /** What air so {@code thick} does to the rotor numbered {@code which}. */
    Disc disc(final int which, final double thick) {
        final Fan fan = fans.get(which);
        return new Disc(new Blades(fan.reach(), fan.blade(), fan.pitch()), thick);
    }
}
