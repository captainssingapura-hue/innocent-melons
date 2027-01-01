package melons.innocent.core.onboard;

import java.util.OptionalDouble;

import melons.innocent.core.flying.Controls;

/**
 * How an aeroplane loses its speed along the ground, for it to brake itself: from touching down fast till it stands,
 * unless it goes off again. Braked harder by hand, it is.
 *
 * @param over  how fast it went over the ground a moment ago, in metres a second
 * @param by    how quickly that has become less lately, in metres a second each second
 * @param rolls whether it was on its wheels
 * @param on    whether it brakes itself
 */
record Slowing(double over, double by, boolean rolls, boolean on) {

    /** How fast it goes as it touches for that, for how fast it lands. */
    private static final double FAST = 0.6;
    /** Over how long it is seen how quickly it slows, in seconds. */
    private static final double LATELY = 0.3;
    /** How quickly it brakes harder, a second, for each metre a second each second that is wanting. */
    private static final double HARDER = 0.25;
    /** With more of its power on than this it goes off again; and with more than this it is not braked. */
    private static final double GOES = 0.5;
    private static final double IDLES = 0.05;
    /** Slower than this, in metres a second, it is braked on as hard as it was, till it stands. */
    private static final double SLOW = 1.5;

    /** Nothing seen yet. */
    Slowing() {
        this(0, 0, true, false);
    }

    /** It after {@code seconds}, going as {@code now} with its controls told {@code does}. */
    Slowing next(final Readings now, final Controls does, final double lands, final double seconds) {
        final boolean touches = now.rolling() && !rolls && now.speed() > FAST * lands;
        return new Slowing(now.over(), by + ((over - now.over()) / seconds - by) * Math.min(1, seconds / LATELY), now
                .rolling(), now.rolling() && does.power() < GOES && (on || touches));
    }

    /**
     * {@code does}, but braked for it to slow so much, where that is set, {@code was} being how hard it was till now;
     * and by {@code hand}, no less than whoever does that has it.
     */
    Controls braked(final Controls does, final boolean hand, final OptionalDouble slows, final double was,
                    final double seconds) {
        if (!on || slows.isEmpty() || does.power() > IDLES) {
            return does;
        }
        final double itself = over < SLOW ? Math.max(was, does.brakes()) : Math.clamp(was + HARDER * (slows
                .getAsDouble() - by) * seconds, 0, 1);
        return does.braked(hand ? Math.max(does.brakes(), itself) : itself);
    }
}
