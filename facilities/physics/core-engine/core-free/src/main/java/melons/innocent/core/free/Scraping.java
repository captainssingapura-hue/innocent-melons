package melons.innocent.core.free;

import java.util.List;

import melons.innocent.core.motion.Spot;

/**
 * A vehicle's bodywork kept out of all it has met in a tick: step by step, however hard it comes, it is struck back
 * from each, and rubs. What it meets is not found here, but told. For one tick only, and by one thread.
 */
public final class Scraping {

    /** How hard bodywork rubs, as a share of how hard it is pushed. */
    private static final double RUBS = 0.5;
    /** How much of what it is in too deep it is let out in a step, how fast at most, and how deep it may be. */
    private static final double OUT = 0.1;
    private static final double FASTEST = 1;
    private static final double DEEP = 0.002;

    /** A spot that may touch, while a step is worked out. */
    private static final class Touch {

        private final Met met;
        private final Spot out;
        private Spot at;
        private double room;
        private double pushed;
        private Spot rubbed;

        private Touch(final Met met) {
            this.met = met;
            this.out = met.out();
        }

        /** Where it is as the step begins, nothing pushed yet. */
        private void begun(final Body body) {
            at = body.out(met.own());
            room = at.dot(out) - met.plane();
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

    private final List<Touch> touches;
    private double hardest;
    private int met;

    public Scraping(final List<Met> met) {
        this.touches = met.stream().map(Touch::new).toList();
    }

    /** A step begun, {@code body} where it is. */
    public void begun(final Body body) {
        touches.forEach(touch -> touch.begun(body));
    }

    /** {@code body} kept out of all it met, one after another: gone over again, for each undoes some of the others. */
    public void struck(final Body body, final double seconds) {
        touches.forEach(touch -> touch.struck(body, seconds));
    }

    /** The step of {@code seconds} ended, and what it came to told. */
    public void ended(final double seconds) {
        int now = 0;
        for (final Touch touch : touches) {
            now += touch.pushed > 0 ? 1 : 0;
            hardest = Math.max(hardest, touch.pushed / seconds);
        }
        met = Math.max(met, now);
    }

    /** At how many places at once it met anything, at the most. */
    public int met() {
        return met;
    }

    /** How hard it was pushed at one of them, at the most, in newtons. */
    public double hardest() {
        return hardest;
    }
}
