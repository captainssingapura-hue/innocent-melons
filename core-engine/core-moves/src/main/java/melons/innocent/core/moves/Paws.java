package melons.innocent.core.moves;

import melons.innocent.core.motion.Carried;
import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * The four feet of a long body, where they are.
 *
 * @param feet the front left, the front right, the rear left and the rear right
 */
public record Paws(List<Paw> feet) {

    /**
     * A foot.
     *
     * @param at    where it is
     * @param from  where it was lifted from
     * @param to    where it comes down
     * @param swung how much of its swing is done: all of it, for a foot that is down
     */
    public record Paw(Spot at, Spot from, Spot to, double swung) {

        /** One down at {@code at}. */
        public Paw(final Spot at) {
            this(at, at, at, 1);
        }

        /** Whether it is on the ground. */
        public boolean down() {
            return swung >= 1;
        }
    }

    /** All of them carried along by what they are on. */
    public Paws carried(final Carried by) {
        return new Paws(feet.stream().map(paw -> new Paw(by.spot(paw.at()), by.spot(paw.from()), by.spot(paw.to()),
                paw.swung())).toList());
    }

    public Paws {
        feet = List.copyOf(feet);
    }
}
