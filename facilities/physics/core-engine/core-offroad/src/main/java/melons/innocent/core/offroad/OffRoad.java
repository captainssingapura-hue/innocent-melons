package melons.innocent.core.offroad;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.step.Engine;
import melons.innocent.core.step.Event;
import melons.innocent.core.step.Explained;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;

import java.util.ArrayList;
import java.util.List;

/**
 * The off-road driving engine. A tick is worked out in small steps, and each of them the same way: each wheel asks what
 * is under it, is pushed up by it and holds on it; springs push the vehicle up; its bodywork is kept out of whatever it
 * meets; what drives and brakes it turns its wheels; and it goes on as all that has it. Nothing in it says whether the
 * vehicle drives, flies, lands or rolls over.
 *
 * @param explaining whether it says what it worked out
 * @param helped     what helps whoever drives
 */
public record OffRoad(Explaining explaining, Helped helped) implements Engine<Machine, Rough, Why> {

    /** How long a small step is at most, in seconds. */
    private static final double SMALL = 1.0 / 480;
    /** How fast its steering goes over at most, of its lock, a second. */
    private static final double STEERS = 2.6;
    /** Slower than so many metres and radians a second it stands still; after so long it is let rest. */
    private static final double STILL = 0.003;
    private static final double RESTS = 0.5;

    /** With all that helps, explaining nothing. */
    public OffRoad() {
        this(new Explaining(), new Helped());
    }

    @Override
    public Explained<Machine, Rough, Why> simulated(final Rough before, final Tick tick,
                                                     final List<? extends Event<Machine>> events) {
        final Asked asked = events.stream().filter(Asked.class::isInstance).map(Asked.class::cast).findFirst()
                .orElseGet(Asked::new);
        final int resting = (int) (RESTS * tick.rate());
        if (before.still() > resting && asked.equals(before.asked())) {
            return new Explained<>(before, explaining.on() ? new Why.Worked(before.standing(), 0, 0, true)
                    : Why.Unsaid.UNSAID);
        }
        final int steps = (int) Math.ceil(tick.seconds() / SMALL - 1e-9);
        final Working working = new Working(before, asked, tick.seconds(), steps);
        for (int step = 0; step < steps; step++) {
            working.step(tick.seconds() / steps);
        }
        return working.done();
    }

    /** One tick being worked out. */
    private final class Working {

        private final Rough before;
        private final Asked asked;
        private final Body body;
        private final List<Rolling> wheels = new ArrayList<>();
        private final Scraping scraping;
        private final double steered;
        private final double steering;
        private double by;

        private Working(final Rough before, final Asked asked, final double seconds, final int steps) {
            this.before = before;
            this.asked = asked;
            this.body = new Body(before.build(), before.moves());
            this.by = before.steered();
            this.steered = by + Math.clamp(asked.steer() - by, -STEERS * seconds, STEERS * seconds);
            this.steering = (steered - by) / steps;
            for (int k = 0; k < before.wheels().size(); k++) {
                final Corner corner = before.build().corners().get(k);
                final Wheel wheel = before.wheels().get(k);
                // what it stands on is asked once a tick: it is the dearest question, and changes least
                final Spot foot = body.out(corner.at().plus(new Spot(0, wheel.up() - corner.radius(), 0)));
                wheels.add(new Rolling(corner, wheel, before.round().tyre(foot), before.build().grip()));
            }
            this.scraping = new Scraping(before.build(), body, before.round(), seconds);
        }

        private void step(final double seconds) {
            final Build build = before.build();
            by += steering;
            final Spot went = body.goes();
            body.pushed(new Spot(0, -before.gravity() * build.mass(), 0));
            body.pushed(went.times(-0.5 * Build.AIR * build.power().drag() * went.length()));
            boolean stands = false;
            for (final Rolling wheel : wheels) {
                wheel.stood(body, before.round(), turned(wheel.corner()), seconds);
                stands |= wheel.wheel().stands();
            }
            sprung(seconds);
            new Driving(build, helped).turned(wheels, asked, went.dot(body.way(new Spot(0, 0, 1))), seconds);
            body.hastened(seconds);
            scraping.kept(body, seconds);
            // on something, as fast as it now goes, which keeps springs from winding themselves up; in the air, as fast
            // as it went on the way, which is how a thing falls
            body.moved(stands || scraping.met() > 0 ? body.goes() : went.plus(body.goes()).times(0.5), seconds);
        }

        private void sprung(final double seconds) {
            final double[] up = wheels.stream().mapToDouble(Rolling::up).toArray();
            final double[] rising = wheels.stream().mapToDouble(Rolling::rising).toArray();
            for (final Rolling wheel : wheels) {
                final int other = wheel.corner().other();
                wheel.sprung(body, up[other], rising[other], seconds);
            }
        }

        /** How far a wheel is turned: both of an axle about one spot, so the inner one further. */
        private double turned(final Corner corner) {
            final double middle = by * corner.lock();
            if (Math.abs(middle) < 1e-9) {
                return 0;
            }
            final double base = before.build().wheelbase();
            return Math.atan(base / (base / Math.tan(middle) - corner.at().across()));
        }

        private Explained<Machine, Rough, Why> done() {
            final Moves moves = body.moves();
            final boolean still = moves.goes().length() < STILL && moves.spins().length() < STILL && wheels.stream()
                    .allMatch(wheel -> Math.abs(wheel.spins()) < STILL && Math.abs(wheel.rising()) < STILL)
                    && asked.equals(before.asked()) && steered == before.steered();
            final Rough now = new Rough(before.build(), moves, wheels.stream().map(Rolling::wheel).toList(), steered,
                    asked, still ? before.still() + 1 : 0, before.gravity(), before.round());
            return new Explained<>(now, explaining.on() ? new Why.Worked(now.standing(), scraping.met(), scraping
                    .hardest(), false) : Why.Unsaid.UNSAID);
        }
    }
}
