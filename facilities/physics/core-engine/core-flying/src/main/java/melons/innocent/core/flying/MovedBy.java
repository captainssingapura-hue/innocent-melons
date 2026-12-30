package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.vehicles.Airspeeds;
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
     */
    record Winged(Wings wings, List<Feathered> propellers, Airspeeds speeds, double bears) implements MovedBy {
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
