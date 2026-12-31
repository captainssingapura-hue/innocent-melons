package melons.innocent.demos.roads.ride;

import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Woods;

import java.util.Optional;

/** How high trees reach over the ground, for a film's camera to be kept out of them. */
interface Crowns {

    /** How high they do about a spot, in the world's centimetres: nothing, where there are none. */
    double over(double across, double along);

    /** Those of a land's woods. */
    record Of(Relief land) implements Crowns {

        /** How far round a spot a tree may stand and be in the way there; how much taller one is than the rest. */
        private static final double ROUND = 500;
        private static final double TALLER = 1.25;

        @Override
        public double over(final double across, final double along) {
            final Optional<Woods> woods = land.heights().flatMap(Heights::woods);
            return woods.map(of -> TALLER * Math.max(of.over(across, along), Math.max(Math.max(of.over(across - ROUND,
                    along), of.over(across + ROUND, along)), Math.max(of.over(across, along - ROUND), of.over(across,
                            along + ROUND))))).orElse(0.0);
        }
    }
}
