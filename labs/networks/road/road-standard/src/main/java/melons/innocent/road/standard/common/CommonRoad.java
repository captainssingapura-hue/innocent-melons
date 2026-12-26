package melons.innocent.road.standard.common;

import melons.innocent.road.spec.Requirement;

/**
 * The classes of road the common standard knows: what roads are nearly everywhere, whoever governs them. Each is
 * designed for one of so many speeds, and for no other.
 */
public sealed interface CommonRoad extends Requirement {

    /** How fast it is designed for, in km/h. */
    double speed();

    /** Whose a highway is, and so what it carries. */
    enum Standing {
        NATIONAL, PROVINCIAL, COUNTY, LOCAL
    }

    /** What a street is for: to go along, to gather from others, or to come to what stands on it. */
    enum Role {
        ARTERIAL, COLLECTOR, ACCESS
    }

    /** For fast traffic only, its two ways apart, met by no road on its own level. */
    record Expressway(Speed at) implements CommonRoad {

        /** What it may be designed for, in km/h. */
        public enum Speed {
            KMH_120(120), KMH_100(100), KMH_80(80);

            private final double kmh;

            Speed(final double kmh) {
                this.kmh = kmh;
            }
        }

        @Override
        public double speed() {
            return at.kmh;
        }
    }

    /** Between towns. */
    record Highway(Standing standing, Speed at) implements CommonRoad {

        /** What it may be designed for, in km/h. */
        public enum Speed {
            KMH_100(100), KMH_80(80), KMH_60(60), KMH_40(40);

            private final double kmh;

            Speed(final double kmh) {
                this.kmh = kmh;
            }
        }

        @Override
        public double speed() {
            return at.kmh;
        }
    }

    /** In a town. */
    record Street(Role role, Speed at) implements CommonRoad {

        /** What it may be designed for, in km/h. */
        public enum Speed {
            KMH_60(60), KMH_50(50), KMH_40(40), KMH_30(30);

            private final double kmh;

            Speed(final double kmh) {
                this.kmh = kmh;
            }
        }

        @Override
        public double speed() {
            return at.kmh;
        }
    }

    /** Between two roads on different levels, or off one onto another. */
    record Slip(Speed at) implements CommonRoad {

        /** What it may be designed for, in km/h. */
        public enum Speed {
            KMH_60(60), KMH_40(40), KMH_30(30), KMH_20(20);

            private final double kmh;

            Speed(final double kmh) {
                this.kmh = kmh;
            }
        }

        @Override
        public double speed() {
            return at.kmh;
        }
    }

    /** Through the country, narrow, for what lives along it. */
    record Lane(Speed at) implements CommonRoad {

        /** What it may be designed for, in km/h. */
        public enum Speed {
            KMH_40(40), KMH_30(30), KMH_20(20);

            private final double kmh;

            Speed(final double kmh) {
                this.kmh = kmh;
            }
        }

        @Override
        public double speed() {
            return at.kmh;
        }
    }

    /** Walked and cycled on. */
    record Path() implements CommonRoad {

        private static final double CYCLED = 20;

        @Override
        public double speed() {
            return CYCLED;
        }
    }
}
