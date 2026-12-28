package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A vehicle's bodywork against whatever it meets in a tick. What it may meet is looked for once, as the tick begins, as
 * far off as it can come in it; and from then on it is never let through that, step by step, however hard it comes: it
 * is struck back, and rubs. For one tick only, and by one thread.
 */
final class Scraping {

    /** How much further than it can come is looked, in metres. */
    private static final double MORE = 0.05;
    /** How hard bodywork rubs, as a share of how hard it is pushed. */
    private static final double RUBS = 0.5;
    /** How often all of them are gone over in a step, each putting right what the others did. */
    private static final int OVER = 8;
    /** How much of what it is in too deep it is let out in a step, how fast at most, and how deep it may be. */
    private static final double OUT = 0.1;
    private static final double FASTEST = 1;
    private static final double DEEP = 0.005;

    /** A ball that may touch: where it is on the vehicle, and the plane it may touch. */
    private static final class Touch {

        private final Balls ball;
        private final Spot out;
        private final double plane;
        private Spot at;
        private double room;
        private double pushed;
        private Spot rubbed;

        private Touch(final Balls ball, final Spot out, final double plane) {
            this.ball = ball;
            this.out = out;
            this.plane = plane;
        }

        /** Where it is as the step begins, nothing pushed yet. */
        private void begun(final Body body) {
            final Spot middle = body.out(ball.at());
            at = middle.minus(out.times(ball.reach()));
            room = at.dot(out) - plane;
            pushed = 0;
            rubbed = new Spot(0, 0, 0);
        }

        /** Struck so that it goes no further in than there is room for. */
        private void struck(final Body body, final double seconds) {
            final double lets = room > 0 ? -room / seconds : Math.min(FASTEST, Math.max(0, -room - DEEP) * OUT
                    / seconds);
            final Spot goes = body.goes(at);
            final double blow = (lets - goes.dot(out)) / body.gives(at, out);
            final double all = Math.max(0, pushed + blow);
            body.struck(out.times(all - pushed), at);
            pushed = all;
            rubbed(body);
        }

        private void rubbed(final Body body) {
            final Spot goes = body.goes(at);
            final Spot past = goes.minus(out.times(goes.dot(out)));
            final double fast = past.length();
            if (fast < 1e-9) {
                return;
            }
            final Spot way = past.times(1 / fast);
            Spot all = rubbed.minus(way.times(fast / body.gives(at, way)));
            final double most = RUBS * pushed;
            all = all.length() > most ? all.times(most / all.length()) : all;
            body.struck(all.minus(rubbed), at);
            rubbed = all;
        }
    }

    private final List<Touch> touches = new ArrayList<>();
    private double hardest;
    private int met;

    /** What {@code body}, built so, may meet in {@code seconds} of what is {@code round} it. */
    Scraping(final Build build, final Body body, final Round round, final double seconds) {
        final Moves moves = body.moves();
        final double reach = (moves.goes().length() + moves.spins().length() * build.reach()) * seconds + MORE;
        looked(build.balls(), body, round, round.pieces(), reach);
    }

    /** All of {@code balls} that may touch any of {@code pieces} of what is round it, coming so far as {@code more}. */
    private void looked(final Balls balls, final Body body, final Round round, final Pieces pieces,
                        final double more) {
        final Pieces left = pieces.near(balls.lot(body), more);
        if (left.none()) {
            return;
        }
        for (final Balls some : balls.within()) {
            looked(some, body, round, left, more);
        }
        if (balls.within().isEmpty()) {
            final Spot at = body.out(balls.at());
            for (final Near near : round.near(at, balls.reach() + more)) {
                touches.add(new Touch(balls, near.out(), at.dot(near.out()) - near.far()));
            }
        }
    }

    /** A step of {@code seconds}: {@code body} kept out of all it may meet. */
    void kept(final Body body, final double seconds) {
        touches.forEach(touch -> touch.begun(body));
        for (int time = 0; time < OVER; time++) {
            touches.forEach(touch -> touch.struck(body, seconds));
        }
        int now = 0;
        for (final Touch touch : touches) {
            now += touch.pushed > 0 ? 1 : 0;
            hardest = Math.max(hardest, touch.pushed / seconds);
        }
        met = Math.max(met, now);
    }

    /** At how many places at once it met anything, at the most. */
    int met() {
        return met;
    }

    /** How hard it was pushed at one of them, at the most, in newtons. */
    double hardest() {
        return hardest;
    }
}
