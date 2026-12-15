package melons.innocent.core.moves;

import melons.innocent.core.motion.Spot;

/**
 * The move across a gap, under way: straight from its near side to its far one, its feet going from the one height to
 * the other.
 *
 * @param from where it left the near side
 * @param to   where it comes onto the far side
 * @param onto the surface there
 * @param gone how far it has gone, in centimetres over the ground
 */
public record Striding(Spot from, Spot to, Found onto, double gone) {

    /** It {@code seconds} further on, going {@code pace} centimetres a second. */
    public Striding stepped(final double pace, final double seconds) {
        return new Striding(from, to, onto, Math.min(far(), gone + pace * seconds));
    }

    private double far() {
        return Math.hypot(to.across() - from.across(), to.along() - from.along());
    }

    /** Whether it is across. */
    public boolean over() {
        return gone >= far();
    }

    /** Where its feet are. */
    public Spot feet() {
        return far() == 0 ? to : from.plus(to.minus(from).times(gone / far()));
    }
}
