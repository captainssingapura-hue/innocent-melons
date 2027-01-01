package melons.innocent.core.vehicles;

import java.util.List;
import java.util.Optional;
import melons.innocent.core.motion.Spot;

/** What holds a vehicle up and moves it, each sort by its own figures: in metres and radians. */
public sealed interface Carried {

    /**
     * Wheels on axles.
     *
     * @param axles   its axles, the front one first
     * @param front   how much of its weight standing the front one carries, as a share; or, of one that has none and
     *                is drawn, the hitch
     * @param handling how it takes to the road
     * @param joined  whether its driven axles can be made to turn as one
     * @param leaning how it leans, if it is on wheels in one line
     * @param hitches where it is joined to others
     */
    record OnWheels(List<Axle> axles, double front, Handling handling, boolean joined, Optional<Leaning> leaning,
                    List<Hitch> hitches) implements Carried {

        public OnWheels {
            axles = List.copyOf(axles);
            hitches = List.copyOf(hitches);
            if (axles.isEmpty() || !(front >= 0 && front < 1)) {
                throw new IllegalArgumentException("wheels are on axles, and share the weight: " + axles.size() + ", "
                        + front);
            }
        }

        /** Neither leaning nor joined to anything. */
        public OnWheels(final List<Axle> axles, final double front, final Handling handling, final boolean joined) {
            this(axles, front, handling, joined, Optional.empty(), List.of());
        }

        /** The same with those axles. */
        public OnWheels with(final List<Axle> others) {
            return new OnWheels(others, front, handling, joined, leaning, hitches);
        }
    }

    /**
     * Two tracks, turned by driving them unlike.
     *
     * @param track  how far apart they are, middle to middle
     * @param middle how far behind the vehicle's own nought the middle of what lies on the ground is
     * @param along  how much of each lies on the ground
     * @param wide   how wide each is
     * @param high   how high each stands
     * @param up     how far a road wheel can rise
     * @param down   and fall
     * @param grip   how much they hold, as a share of the weight on them
     */
    record OnTracks(double track, double middle, double along, double wide, double high, double up, double down,
                    double grip) implements Carried {
    }

    /**
     * A hull in water, driven and turned from under it.
     *
     * @param length  how long it is at the water
     * @param beam    how wide
     * @param draught how deep it lies
     * @param rudder  how far its rudder turns at most
     */
    record Afloat(double length, double beam, double draught, double rudder) implements Carried {
    }

    /**
     * Two large rotors on pods at the ends of its wing, that turn opposite ways at one speed: they lift it standing up,
     * and pull it with the pods turned ahead, its wings carrying it then.
     *
     * @param left  the one on the left, its pod standing up
     * @param right the one on the right, as far out
     * @param pivot what the right one's pod turns about
     * @param tilts how far they turn at the most, from ahead, in radians
     * @param hub   what the blades of each are held by
     * @param wings its wings, its tail and its fins
     * @param flown how it is flown
     * @param fed   what turns both
     * @param legs  what it stands and rolls on
     */
    record ByRotors(Feathered left, Feathered right, Spot pivot, double tilts, Hub hub, List<Wing> wings, Flown flown,
                    Turbine fed, List<Leg> legs) implements Carried {

        public ByRotors {
            wings = List.copyOf(wings);
            legs = List.copyOf(legs);
            if (left.turns() != right.turns() || left.fan().way() == right.fan().way() || left.fan().at().across()
                    != -right.fan().at().across() || !(tilts >= Math.PI / 2)) {
                throw new IllegalArgumentException("one turns beside the other, as fast and the other way round, and"
                        + " both can stand up: " + left + ", " + right + ", " + tilts);
            }
        }
    }

    /**
     * A large rotor over it, tilted the way it is to go, and a small one at its tail that keeps it from being turned
     * round by that: a helicopter of the usual sort.
     *
     * @param main  the large one
     * @param hub   what that one's blades are held by
     * @param tail  the small one, which turns so much for each turn of the large one
     * @param fins  what keeps it pointing as it goes
     * @param flown how it is flown
     * @param fed   what turns both
     * @param legs  what it stands and rolls on
     */
    record ByMainAndTail(Feathered main, Hub hub, Feathered tail, List<Fin> fins, Flown flown, Turbine fed,
                         List<Leg> legs) implements Carried {

        public ByMainAndTail {
            fins = List.copyOf(fins);
            legs = List.copyOf(legs);
        }

        /** One with no wheels, that stands on whatever of it is lowest. */
        public ByMainAndTail(final Feathered main, final Hub hub, final Feathered tail, final List<Fin> fins, final
                Flown flown, final Turbine fed) {
            this(main, hub, tail, fins, flown, fed, List.of());
        }
    }

    /**
     * Two large rotors, one behind the other, that turn opposite ways at one speed, so that neither turns it round. One
     * lifting harder than the other tips it; both tilted aside take it aside, and each tilted its own way turns it
     * about.
     *
     * @param front the one ahead
     * @param rear  the one behind, which may be higher, and whose blades go between the other's where both reach
     * @param hub   what the blades of each are held by
     * @param fins  what turns it as the air comes at it from the side
     * @param flown how it is flown
     * @param fed   what turns both
     * @param legs  what it stands and rolls on
     */
    record ByTandem(Feathered front, Feathered rear, Hub hub, List<Fin> fins, Flown flown, Turbine fed,
                    List<Leg> legs) implements Carried {

        /** One with no wheels, that stands on whatever of it is lowest. */
        public ByTandem(final Feathered front, final Feathered rear, final Hub hub, final List<Fin> fins, final Flown
                flown, final Turbine fed) {
            this(front, rear, hub, fins, flown, fed, List.of());
        }

        public ByTandem {
            fins = List.copyOf(fins);
            legs = List.copyOf(legs);
            if (front.turns() != rear.turns() || front.fan().way() == rear.fan().way() || front.fan().at().along()
                    <= rear.fan().at().along()) {
                throw new IllegalArgumentException("one turns ahead of the other, as fast and the other way round: "
                        + front + ", " + rear);
            }
        }
    }

    /**
     * Two large rotors on one shaft, one over the other, that turn opposite ways at one speed, so that neither turns it
     * round. Both are tilted the way it is to go. One lifting harder than the other is harder to turn, which turns the
     * aircraft about; going fast its rudders do.
     *
     * @param upper  the one on top
     * @param lower  the one under it, in what that blows down
     * @param hub    what the blades of each are held by
     * @param fins   what keeps it pointing as it goes, with rudders on them
     * @param rudder how far those turn, in radians
     * @param flown  how it is flown
     * @param fed    what turns both
     * @param legs   what it stands and rolls on
     */
    record ByCoaxial(Feathered upper, Feathered lower, Hub hub, List<Fin> fins, double rudder, Flown flown,
                     Turbine fed, List<Leg> legs) implements Carried {

        /** One with no wheels, that stands on whatever of it is lowest. */
        public ByCoaxial(final Feathered upper, final Feathered lower, final Hub hub, final List<Fin> fins,
                final double rudder, final Flown flown, final Turbine fed) {
            this(upper, lower, hub, fins, rudder, flown, fed, List.of());
        }

        public ByCoaxial {
            fins = List.copyOf(fins);
            legs = List.copyOf(legs);
            if (upper.turns() != lower.turns() || upper.fan().way() == lower.fan().way() || upper.fan().at().up()
                    <= lower.fan().at().up() || !(rudder >= 0)) {
                throw new IllegalArgumentException("one turns over the other, as fast and the other way round: "
                        + upper + ", " + lower);
            }
        }
    }

    /**
     * Wings, and propellers that pull it along: an aeroplane. What is hinged to its wings and its tail turns it. Or a
     * rotor that the air turns in place of wings, which is leant to turn it, and a tail: a gyroplane.
     *
     * @param wings      its wings, its tail and its fin
     * @param propellers each kept at one speed, whatever power it is given
     * @param speeds     how fast it goes at what
     * @param flown      how it is flown by whatever keeps it upright
     * @param fed        what turns them
     * @param legs       what it stands and rolls on
     * @param bears      how many times its own weight its wings bear; many, of one made to be flown any way up
     * @param blown      the rotor that lifts it, if that does
     */
    record OnWings(List<Wing> wings, List<Feathered> propellers, Airspeeds speeds, Flown flown, Fed fed,
                   List<Leg> legs, double bears, Optional<Blown> blown) implements Carried {

        /** What is usual. */
        private static final double USUAL = 3.5;

        /** One with no rotor over it. */
        public OnWings(final List<Wing> wings, final List<Feathered> propellers, final Airspeeds speeds,
                       final Flown flown, final Fed fed, final List<Leg> legs, final double bears) {
            this(wings, propellers, speeds, flown, fed, legs, bears, Optional.empty());
        }

        /** One that bears what is usual. */
        public OnWings(final List<Wing> wings, final List<Feathered> propellers, final Airspeeds speeds,
                       final Flown flown, final Fed fed, final List<Leg> legs) {
            this(wings, propellers, speeds, flown, fed, legs, USUAL);
        }

        /** The same, so many times as heavy. */
        OnWings heavier(final double times) {
            return new OnWings(wings, propellers, speeds.heavier(times), flown, fed, legs, bears, blown);
        }

        /** One with nothing to stand on. */
        public OnWings(final List<Wing> wings, final List<Feathered> propellers, final Airspeeds speeds,
                       final Flown flown, final Fed fed) {
            this(wings, propellers, speeds, flown, fed, List.of());
        }
        public OnWings {
            wings = List.copyOf(wings);
            propellers = List.copyOf(propellers);
            legs = List.copyOf(legs);
            if (blown.isEmpty() && wings.stream().allMatch(Wing::behind) || propellers.isEmpty()) {
                throw new IllegalArgumentException("an aeroplane has wings, and something that pulls it");
            }
        }
    }

    /**
     * Gas, and propellers that take it along: an airship. Those at its sides swivel, and so does the one at its tail;
     * beside that one is another that pushes its tail to either side.
     *
     * @param bag   what the gas is in
     * @param left  the propeller on its left, ahead of its middle, pointing ahead
     * @param right and the one on its right
     * @param rear  the one at its tail
     * @param aside and the one that pushes that to the right, or to the left
     * @param up    how far those at its sides are turned up at the most, in radians
     * @param down  and down
     * @param fins  its fins, with what is hinged to them
     * @param flown how it is flown
     * @param fed   what turns its propellers, all of it together: a third for each side, and one for the two at its
     * tail
     * @param legs  what it stands on
     */
    record ByGas(Gasbag bag, Feathered left, Feathered right, Feathered rear, Feathered aside, double up, double down,
                 List<Wing> fins, Flown flown, Piston fed, List<Leg> legs) implements Carried {
        public ByGas {
            fins = List.copyOf(fins);
            legs = List.copyOf(legs);
            if (!(up > 0 && down >= 0 && rear.fan().at().along() < bag.middle().along())) {
                throw new IllegalArgumentException("its propellers swivel, and one is at its tail: " + up + ", " +
                        down);
            }
        }
    }

    /**
     * Rotors that neither tilt nor lean, each turned faster or slower to keep it upright. It stands on whatever of it
     * is lowest, and does not go along the ground.
     *
     * @param fans     them
     * @param flown    how it is flown
     * @param electric what feeds their motors; nothing, where that is not said
     */
    record ByFans(List<Fan> fans, Flown flown, Optional<Electric> electric) implements Carried {

        /** Those whose motors are fed as they need. */
        public ByFans(final List<Fan> fans, final Flown flown) {
            this(fans, flown, Optional.empty());
        }

        public ByFans {
            fans = List.copyOf(fans);
            if (fans.size() < 4) {
                throw new IllegalArgumentException("fewer than four do not keep anything upright: " + fans.size());
            }
        }
    }
}
