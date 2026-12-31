package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.free.Body;
import melons.innocent.core.free.Met;
import melons.innocent.core.free.Near;
import melons.innocent.core.free.Scraping;
import melons.innocent.core.motion.Spot;

/** A load while a tick of it is worked out, beside the aircraft it hangs from. By one thread. */
final class Hanging {

    /** How often all that strikes it is gone over in a step. */
    private static final int OVER = 8;
    /** Slower than so many metres and radians a second it stands still. */
    private static final double STILL = 0.01;
    /** How quickly the rope springs back, a second, and how much of that is lost in it. */
    private static final double SPRINGS = 24;
    private static final double LOST = 0.35;
    /** How quickly the air stops it turning, going through it, for each metre a second; and standing in it. */
    private static final double TURNS = 0.02;
    private static final double SLOWS = 0.25;

    private final Slung before;
    private final Body body;
    private final Scraping scraping;
    private final double joined;
    private Spot pulls = new Spot(0, 0, 0);

    /** As {@code before} left it, hung from what weighs {@code craft}, kept out of all it {@code met}. */
    Hanging(final Slung before, final double craft, final List<Met> met) {
        this.before = before;
        this.body = new Body(before.load().mass(), before.load().turning(), before.moves());
        this.scraping = new Scraping(met);
        this.joined = 1 / (1 / craft + 1 / before.load().mass());
    }

    Body body() {
        return body;
    }

    /** The rope pulling {@code craft} and it, for the next step. */
    void pulled(final Body craft) {
        pulls = new Spot(0, 0, 0);
        if (!before.on()) {
            return;
        }
        final Spot hook = craft.out(before.hook());
        final Spot ring = body.out(new Spot(0, before.load().ring(), 0));
        final Spot off = ring.minus(hook);
        final double longer = off.length() - before.rope();
        if (longer <= 0) {
            return;
        }
        final Spot way = off.unit();
        final double parts = body.goes(ring).minus(craft.goes(hook)).dot(way);
        final double pull = joined * SPRINGS * (SPRINGS * longer + 2 * LOST * parts);
        pulls = way.times(Math.max(0, pull));
        craft.pushed(pulls, hook);
        body.pushed(pulls.times(-1), ring);
    }

    /** A step of {@code seconds}, in air so {@code thick} that goes as {@code wind}, pulled down by {@code gravity}. */
    void step(final Spot wind, final double thick, final double gravity, final double seconds) {
        final Spot went = body.goes();
        final Spot through = went.minus(wind);
        final double fast = through.length();
        body.pushed(new Spot(0, -gravity * before.load().mass(), 0));
        body.pushed(through.times(-0.5 * thick * before.load().drag() * fast));
        final Spot turns = body.moves().turned().back().turned(body.spins());
        final Spot hard = before.load().turning();
        body.wrung(body.way(new Spot(turns.across() * hard.across(), turns.up() * hard.up(), turns.along() * hard
                .along())).times(-SLOWS - TURNS * fast));
        body.hastened(seconds);
        scraping.begun(body);
        for (int time = 0; time < OVER; time++) {
            scraping.struck(body, seconds);
        }
        scraping.ended(seconds);
        body.moved(scraping.met() > 0 ? body.goes() : went.plus(body.goes()).times(0.5), seconds);
    }

    /** It as it is now. */
    Slung done() {
        final boolean still = scraping.met() > 0 && body.goes().length() < STILL && body.spins().length() < STILL;
        final Slung now = new Slung(before.load(), before.hook(), before.rope(), body.moves(), before.on(), pulls,
                before.high(), still ? before.still() + 1 : 0, before.round());
        return new Slung(now.load(), now.hook(), now.rope(), now.moves(), now.on(), now.pulls(), now.below().map(
                Near::far).map(far -> Math.max(0, far)).orElse(Double.POSITIVE_INFINITY), now.still(), now.round());
    }
}
