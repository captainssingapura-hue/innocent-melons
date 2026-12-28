package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.Optional;

/**
 * What a wheel stands on, all it touches put together: how far it is pressed into that, and which way that pushes it.
 * A tyre is taken for a round disc with shoulders, so it stands on a kerb beside it no sooner than its side meets it.
 *
 * @param pressed how far it is pressed in
 * @param out     which way it is pushed
 * @param at      where it touches
 */
record Ground(double pressed, Spot out, Spot at) {

    /**
     * What a wheel is on whose middle is at {@code middle} and whose axle lies along {@code axle}. What it touches is
     * taken one after another, the one it is pressed into furthest first, each only for what those before it have left:
     * so the same ground told twice is told once, and going from one to another it goes over little by little.
     */
    static final int MOST = 3;

    /** Of {@code near}, for a wheel at {@code middle} that is {@code round} and {@code wide}; nothing, off them all. */
    record Under(Spot middle, Spot axle, double round, double wide, List<Near> near) {

        Optional<Ground> ground() {
            Spot off = new Spot(0, 0, 0);
            for (int taken = 0; taken < MOST; taken++) {
                double most = 0;
                Spot out = off;
                for (final Near one : near) {
                    final double left = reaches(one.out()) - one.far() - off.dot(one.out());
                    if (left > most) {
                        most = left;
                        out = one.out();
                    }
                }
                if (most <= 0) {
                    break;
                }
                off = off.plus(out.times(most));
            }
            final double pressed = off.length();
            if (pressed <= 0) {
                return Optional.empty();
            }
            final Spot out = off.times(1 / pressed);
            return Optional.of(new Ground(pressed, out, middle.minus(out.times(reaches(out) - pressed))));
        }

        /** How far the tyre reaches against something that pushes it that way. */
        private double reaches(final Spot out) {
            final double beside = out.dot(axle);
            return round * Math.sqrt(Math.max(0, 1 - beside * beside)) + wide / 2 * beside * beside;
        }
    }
}
