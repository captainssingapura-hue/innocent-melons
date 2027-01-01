package melons.innocent.core.flying;

import java.util.List;
import java.util.Optional;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.vehicles.Blown;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Airspeeds;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.FanJet;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Fin;
import melons.innocent.core.vehicles.Hub;
import melons.innocent.core.wing.Wings;

/** What moves an aircraft through the air, as its engine goes by it: from its middle of mass. */
public sealed interface MovedBy {

    /**
     * Rotors with fixed blades, each turned faster or slower.
     *
     * @param shares how what is wanted of all is shared among them
     * @param hovers how much power they take standing in the air, for each newton to the power of one and a half
     */
    record Speeds(List<Share> shares, double hovers) implements MovedBy {

        public Speeds {
            shares = List.copyOf(shares);
        }
    }

    /**
     * A large rotor that is tilted, and a small one at the tail, each at its own speed, their blades turned up and
     * down.
     *
     * @param main the large one
     * @param hub  what its blades are held by
     * @param tail the small one
     * @param fins what keeps it pointing as it goes
     * @param drives whether the small one is still driven by what drives the large one
     */
    record Tilting(Feathered main, Hub hub, Feathered tail, List<Fin> fins, boolean drives) implements MovedBy {

        public Tilting {
            fins = List.copyOf(fins);
        }

        /** With both of them driven. */
        public Tilting(final Feathered main, final Hub hub, final Feathered tail, final List<Fin> fins) {
            this(main, hub, tail, fins, true);
        }

        /** The same, its small one driven or not. */
        Tilting driven(final boolean now) {
            return new Tilting(main, hub, tail, fins, now);
        }
    }

    /**
     * Wings, and propellers that pull it.
     *
     * @param wings      them, its tail and its fins, in strips
     * @param propellers what pulls it
     * @param speeds     how fast it goes at what
     * @param bears      how many times its own weight its wings bear
     * @param blown      the rotor over it that the air turns, if that lifts it
     * @param jets       its jets, if those pull it and no propellers do: what is said of those is of their fans
     */
    record Winged(Wings wings, List<Feathered> propellers, Airspeeds speeds, double bears, Optional<Blown> blown,
                  Optional<FanJet> jets) implements MovedBy {

        public Winged {
            propellers = List.copyOf(propellers);
        }
    }

    /**
     * Two large rotors, one behind the other, turned as one, opposite ways round.
     *
     * @param front the one ahead
     * @param rear  the one behind
     * @param hub   what the blades of each are held by
     * @param fins  what turns it as the air comes at it from the side
     */
    record Paired(Feathered front, Feathered rear, Hub hub, List<Fin> fins) implements MovedBy {

        public Paired {
            fins = List.copyOf(fins);
        }
    }

    /**
     * Two large rotors on pods at the ends of its wing, turned as one, opposite ways round, and wings to fly on once
     * the pods are turned ahead.
     *
     * @param left  the one on the left, its pod standing up
     * @param right the one on the right
     * @param pivot what the right one's pod turns about
     * @param up    how far they are turned up from ahead, in radians
     * @param tilts and how far at the most
     * @param hub   what the blades of each are held by
     * @param wings its wings, its tail and its fins, in strips
     * @param lifts how much harder those lift for each radian its nose is higher, for each newton a square metre of the
     *              air's push
     */
    record Swivelled(Feathered left, Feathered right, Spot pivot, double up, double tilts, Hub hub, Wings wings,
                     double lifts) implements MovedBy {

        /** How fast the pods turn at the most, in radians a second, and how quickly they come to where they are to. */
        private static final double TURNS = 0.14;
        private static final double COMES = 1.2;

        /** The same with them turned toward {@code to}, {@code seconds} on. */
        Swivelled toward(final double to, final double seconds) {
            return at(up + Math.clamp(COMES * (to - up), -TURNS, TURNS) * seconds);
        }

        /** The same with them turned so far up. */
        Swivelled at(final double so) {
            return new Swivelled(left, right, pivot, so, tilts, hub, wings, lifts);
        }

        /** {@code one} of the two as it is with its pod turned as it is. */
        Feathered turned(final Feathered one) {
            final Fan fan = one.fan();
            final Turn ahead = new Turn(new Spot(1, 0, 0), Math.PI / 2 - up);
            final Spot about = new Spot(fan.at().across(), pivot.up(), pivot.along());
            return new Feathered(new Fan(about.plus(ahead.turned(fan.at().minus(about))), ahead.turned(fan.faces()), fan
                    .reach(), fan.blades(), fan.blade(), fan.pitch(), fan.way(), fan.mass(), fan.heavy(), fan.wrings()),
                    one.most(), one.turns());
        }
    }

    /**
     * Held up by gas, and taken along by propellers that swivel.
     *
     * @param sheet what it is, all of it from its middle of mass
     * @param front how far those at its sides are turned up from ahead, in radians
     * @param rear  how far the one at its tail is turned, its hind end down
     * @param fins  its fins, in strips
     * @param lifts how much harder those lift for each radian its nose is higher, for each newton a square metre of the
     *              air's push
     */
    record Floating(Carried.ByGas sheet, double front, double rear, Wings fins, double lifts) implements MovedBy {

        /** How fast its propellers swivel, in radians a second. */
        private static final double TURNS = 0.6;

        /** The same with them turned toward so far, {@code seconds} on. */
        Floating toward(final double fronts, final double rears, final double seconds) {
            final double most = TURNS * seconds;
            return new Floating(sheet, front + Math.clamp(fronts - front, -most, most), rear + Math.clamp(rears - rear,
                    -most, most), fins, lifts);
        }

        /** The same with all of them pointing ahead. */
        Floating set() {
            return new Floating(sheet, 0, 0, fins, lifts);
        }

        /** Its propellers as they are, all of them pointing ahead but the one that pushes aside, in the order they
         * are. */
        public List<Feathered> ahead() {
            return List.of(sheet.left(), sheet.right(), sheet.rear(), sheet.aside());
        }

        /** How many of those swivel, the first of them. */
        public int swivels() {
            return 3;
        }

        /** How far the {@code k}th of those is turned up. */
        public double up(final int k) {
            return k == 2 ? rear : front;
        }

        /** Its propellers as they are turned: at its left, its right and its tail, and the one that pushes aside. */
        List<Feathered> propellers() {
            return List.of(turned(sheet.left(), front), turned(sheet.right(), front), turned(sheet.rear(), rear), sheet
                    .aside());
        }

        private Feathered turned(final Feathered one, final double up) {
            final Fan fan = one.fan();
            return new Feathered(new Fan(fan.at(), new Turn(new Spot(1, 0, 0), -up).turned(fan.faces()), fan.reach(),
                    fan.blades(), fan.blade(), fan.pitch(), fan.way(), fan.mass(), fan.heavy(), fan.wrings()), one
                            .most(), one.turns());
        }
    }

    /**
     * Two large rotors, one over the other, turned as one, opposite ways round.
     *
     * @param upper  the one on top
     * @param lower  the one under it
     * @param hub    what the blades of each are held by
     * @param fins   what keeps it pointing as it goes, with rudders on them
     * @param rudder how far those turn
     */
    record Stacked(Feathered upper, Feathered lower, Hub hub, List<Fin> fins, double rudder) implements MovedBy {

        public Stacked {
            fins = List.copyOf(fins);
        }
    }
}
