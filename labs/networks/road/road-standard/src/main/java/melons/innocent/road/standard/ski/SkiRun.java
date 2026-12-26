package melons.innocent.road.standard.ski;

import melons.innocent.road.spec.Requirement;

/**
 * The classes of ski run the ski standard knows. A ski run is a road: laid along a line, so wide, built up in layers on
 * ground made fit to carry it, or on a bridge or under a roof where there is no ground; what goes along it slides, and
 * goes one way, down.
 */
public sealed interface SkiRun extends Requirement {

    /** How fast it is laid out for, in km/h. */
    double speed();

    /** How hard a piste is, as it is marked for whoever skis it. */
    enum Grade {
        NOVICE(20), EASY(30), INTERMEDIATE(40), ADVANCED(60), EXPERT(80);

        private final double kmh;

        Grade(final double kmh) {
            this.kmh = kmh;
        }
    }

    /** A run skied down, of one grade. */
    record Piste(Grade grade) implements SkiRun {

        public Piste {
            if (grade == null) {
                throw new IllegalArgumentException("a piste is of some grade");
            }
        }

        @Override
        public double speed() {
            return grade.kmh;
        }
    }

    /**
     * A narrow way across the hill from one run to another or back to a lift, gentle enough to glide along: often an
     * old mountain road under snow.
     */
    record Track() implements SkiRun {

        private static final double GLIDED = 20;

        @Override
        public double speed() {
            return GLIDED;
        }
    }

    /** A run built up into things to ride over and off: jumps, rails, a half-pipe. Skied down as a piste is. */
    record Park() implements SkiRun {

        private static final double RIDDEN = 30;

        @Override
        public double speed() {
            return RIDDEN;
        }
    }
}
