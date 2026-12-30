package melons.innocent.core.flying;

import java.util.ArrayList;
import java.util.List;

import melons.innocent.core.free.Body;
import melons.innocent.core.free.Met;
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
    private final Asked asked;
    private final double high;
    private final Computer computer;
    private final Body body;
    private final List<Turning> fans = new ArrayList<>();
    private final Scraping scraping;
    private final boolean under;
    private boolean stands;
    private Supply supply;
    private double watts;

    /**
     * As {@code before} left it, told {@code asked}, so {@code high} over what is under it; {@code met} by all
     * that.
     */
    Working(final Flight before, final Asked asked, final double high, final List<Met> met) {
        this.before = before;
        this.asked = asked;
        this.high = high;
        this.supply = before.supply();
        this.computer = new Computer(before.craft(), before.gravity(), before.craft().sustains(Math.min(before.craft()
                .watts(), supply.steady())) / before.craft().mass());
        this.body = new Body(before.craft().mass(), before.craft().turning(), before.moves());
        for (int k = 0; k < before.spins().size(); k++) {
            fans.add(new Turning(before.craft().fans().get(k), before.craft().disc(k), before.spins().get(k)));
        }
        this.scraping = new Scraping(met);
        this.under = met.stream().anyMatch(one -> one.out().up() > UNDER);
        this.stands = before.stands() && asked.climbs() <= 0;
    }

    Body body() {
        return body;
    }

    Scraping scraping() {
        return scraping;
    }

    /** A step of {@code seconds}. */
    void step(final double seconds) {
        final Spot went = body.goes();
        lifted(seconds);
        body.pushed(new Spot(0, -before.gravity() * before.craft().mass(), 0));
        body.pushed(went.times(-0.5 * Craft.AIR * before.craft().drag() * went.length()));
        body.hastened(seconds);
        scraping.begun(body);
        for (int time = 0; time < OVER; time++) {
            scraping.struck(body, seconds);
        }
        scraping.ended(seconds);
        // on something, as fast as it now goes; in the air, as fast as it went on the way, which is how a thing falls
        body.moved(scraping.met() > 0 ? body.goes() : went.plus(body.goes()).times(0.5), seconds);
        stands |= under && scraping.met() > 0 && asked.climbs() <= 0 && body.goes().length() < SETTLES;
    }

    /** Its rotors turned as its computer wants them, as far as there is power for that. */
    private void lifted(final double seconds) {
        final Computer.Wants wants = computer.wants(body, asked, high);
        double takes = 0;
        for (int k = 0; k < fans.size(); k++) {
            fans.get(k).begun(body, stands ? 0 : before.craft().shares().get(k).of(wants.lifts(), wants.turns()));
            takes += fans.get(k).takes();
        }
        final double share = Math.min(1, Math.min(before.craft().watts(), supply.most()) / Math.max(1, takes));
        fans.forEach(fan -> fan.turned(body, share, seconds));
        watts = takes * share;
        supply = supply.given(watts, seconds);
    }

    /** How hard its rotors lift together, in newtons. */
    double lifts() {
        return fans.stream().mapToDouble(fan -> fan.spin().lifts()).sum();
    }

    private boolean still() {
        return body.goes().length() < STILL && body.spins().length() < STILL && fans.stream().allMatch(fan -> fan.spin()
                .turns() == 0) && asked.equals(before.asked());
    }

    /** It as it is now. */
    Flight done() {
        return new Flight(before.craft(), body.moves(), fans.stream().map(Turning::spin).toList(), supply, asked,
                stands, still() ? before.still() + 1 : 0, watts, before.gravity(), before.round());
    }
}
