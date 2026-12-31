package melons.innocent.core.flying;

import java.util.List;
import java.util.Optional;

import melons.innocent.core.free.Body;
import melons.innocent.core.free.Met;
import melons.innocent.core.free.Near;
import melons.innocent.core.free.Scraping;
import melons.innocent.core.motion.Spot;

/** An aircraft while a tick of it is worked out: what pushes it, and what it is kept out of. By one thread. */
final class Working {

    /** How often all that strikes it is gone over in a step, each putting right what the others did. */
    private static final int OVER = 8;
    /** Slower than so many metres and radians a second it stands still. */
    private static final double STILL = 0.003;
    /** Come down on something, it stands there once it goes slower than this over it, in metres a second. */
    private static final double SETTLES = 1;
    /** What faces up at least so far is stood on. */
    private static final double UNDER = 0.7;

    private final Flight before;
    private final Optional<Near> below;
    private final Asked asked;
    private final Body body;
    private final Mover mover;
    private final OnLegs legs;
    private final Controls controls;
    private final Scraping scraping;
    private final boolean under;
    private final double seconds;
    private final Optional<Hanging> hanging;
    private boolean stands;
    private Supply supply;
    private double watts;

    /**
     * As {@code before} left it, told {@code asked} and flown by {@code controls}, over what is {@code below} it, or
     * nothing as far as it {@code looks}; {@code met} by all that, and what hangs from it by all it {@code strikes},
     * for {@code seconds}.
     */
    Working(final Flight before, final Asked asked, final Controls controls, final Optional<Near> below,
            final double looks, final List<Met> met, final List<Met> strikes, final double seconds) {
        final double high = below.map(near -> Math.max(0, near.far())).orElse(looks);
        this.seconds = seconds;
        this.before = before;
        this.below = below;
        this.asked = asked;
        this.supply = before.supply().in(before.air(), before.through().length());
        this.body = new Body(before.craft().mass(), before.craft().turning(), before.moves());
        this.scraping = new Scraping(met);
        this.legs = new OnLegs(before);
        this.controls = controls;
        this.hanging = before.slung().filter(one -> !one.rests()).map(one -> new Hanging(one, before.craft().mass(),
                strikes));
        this.under = met.stream().anyMatch(one -> one.out().up() > UNDER);
        this.stands = before.stands() && asked.climbs() <= 0 && !lifted();
        this.mover = switch (before.craft().by()) {
            case MovedBy.Winged winged -> new OnWings(before, winged, controls, high);
            default -> new ByRotors(before, before.craft().lifting(body, before.spins(), high,
                    before.gravity(), before.air().thick()), stands
                    ? before.helped().stands(new Moment(before, before.moves(), before.kept(), high), asked) : before
                            .helped().keeps(new Moment(before, before.moves(), before.kept(), high), asked, seconds),
                    high, asked);
        };
    }

    Body body() {
        return body;
    }

    /** What hangs from it, or was let go and still goes, as it now is. */
    Optional<Body> hung() {
        return hanging.map(Hanging::body);
    }

    Scraping scraping() {
        return scraping;
    }

    /** A step of {@code seconds}. */
    void step(final double seconds) {
        final Spot went = body.goes();
        // what the air does, it does as the aircraft goes through it, wherever it goes itself
        final Spot wind = before.air().goes();
        final Spot through = went.minus(wind);
        body.seen(wind.times(-1));
        watts = mover.pushed(body, supply, stands, seconds);
        body.seen(wind);
        supply = supply.given(watts, seconds);
        body.pushed(new Spot(0, -before.gravity() * before.craft().mass(), 0));
        body.pushed(through.times(-0.5 * before.air().thick() * before.craft().drag() * through.length()));
        body.pushed(through.times(-0.5 * before.air().thick() * legs.holds(controls.legs()) * through.length()));
        legs.pushed(body, braked(), seconds);
        hanging.ifPresent(one -> one.pulled(body));
        hanging.ifPresent(one -> one.step(wind, before.air().thick(), before.gravity(), seconds));
        body.hastened(seconds);
        scraping.begun(body);
        for (int time = 0; time < OVER; time++) {
            scraping.struck(body, seconds);
        }
        scraping.ended(seconds);
        // on something, as fast as it now goes; in the air, as fast as it went on the way, which is how a thing falls
        body.moved(scraping.met() > 0 ? body.goes() : went.plus(body.goes()).times(0.5), seconds);
        final boolean on = legs.bears() || under && scraping.met() > 0;
        stands = !lifted() && (stands && (before.craft().legs().isEmpty() || on) || on && asked.climbs() <= 0 && body
                .goes().length() < SETTLES);
    }

    /** Whether it is on wings, which stand only as long as that is seen to. */
    private boolean lifted() {
        return before.craft().by() instanceof MovedBy.Winged;
    }

    /** The controls its wheels go by: what is on rotors has none to be flown with, and is braked for whoever flies. */
    private Controls braked() {
        final Rolling rolling = new Rolling(before.craft(), asked);
        return lifted() ? controls : rolling.braked(body, stands && rolling.rolls(supply));
    }

    /** How hard its rotors lift together, in newtons. */
    double lifts() {
        return mover.spins().stream().mapToDouble(Spin::lifts).sum();
    }

    private boolean still() {
        return body.goes().length() < STILL && body.spins().length() < STILL && mover.spins().stream().allMatch(spin
                -> spin .turns() == 0) && asked.equals(before.asked()) && mover.controls().equals(before.controls());
    }

    /** It as it is now. */
    Flight done() {
        return new Flight(mover.craft(before.craft(), stands, seconds).burnt(supply.spent() - before.supply().spent()),
                body.moves(), mover.spins(), supply, asked,
                stands, still() ? before.still() + 1 : 0, watts, before.gravity(), before.round(), below, before.air(),
                before.helped(), mover.kept(), mover.controls(), legs.rolls(),
                hanging.map(Hanging::done).or(before::slung));
    }
}
