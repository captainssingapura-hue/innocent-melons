package melons.innocent.core.offroad;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.step.Engine;
import melons.innocent.core.step.Event;
import melons.innocent.core.step.Explained;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import melons.innocent.core.touch.Hold;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The off-road driving engine. A tick is worked out in small steps, and each of them the same way: each wheel asks what
 * is under it, is pushed up by it and holds on it; springs push the vehicle up; what drives and brakes it turns its
 * wheels; and it goes on as all that has it. Nothing in it says whether the vehicle drives, flies, lands or rolls over.
 *
 * <p>What its bodywork meets is not for it to find. It works its tick out as if nothing were in the way, and the core
 * looks along the way that would be gone and at how the vehicle turns on it; where that comes to anything, the tick is
 * worked out again kept out of that, and looked at again, till nothing more is met.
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
    /** Its steering gone over less than this in a tick, of its lock, it is not steered. */
    private static final double STEERED = 1e-6;
    /** How often a tick is worked out again at the most, having met more. */
    private static final int AGAIN = 4;
    /** How much further than a wheel can come what is round it is gathered, in metres. */
    private static final double MORE = 0.1;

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
        final List<Under> under = under(before, tick.seconds());
        final List<Met> met = new ArrayList<>();
        Working working = worked(before, asked, tick.seconds(), under, met);
        for (int again = 0; again < AGAIN; again++) {
            final List<Met> more = before.round().met(before.build(), before.moves(), working.body.moves()).stream()
                    .filter(one -> met.stream().noneMatch(one::same)).toList();
            if (more.isEmpty()) {
                break;
            }
            met.addAll(more);
            working = worked(before, asked, tick.seconds(), under, met);
        }
        return working.done();
    }

    /** What is round one wheel for a tick, and how what it stands on holds. */
    private record Under(Round about, Hold hold) {
    }

    /** What each wheel may come to, and how it holds: asked once a tick, for it is dear, and changes little. */
    private List<Under> under(final Rough before, final double seconds) {
        final Body body = new Body(before.build(), before.moves());
        final Moves moves = before.moves();
        final double goes = (moves.goes().length() + moves.spins().length() * before.build().reach()) * seconds + MORE;
        final List<Under> under = new ArrayList<>();
        for (int k = 0; k < before.wheels().size(); k++) {
            final Corner corner = before.build().corners().get(k);
            final Spot at = corner.at().plus(new Spot(0, before.wheels().get(k).up(), 0));
            final Round about = before.round().about(body.out(at), corner.round() + goes);
            under.add(new Under(about, about.tyre(body.out(at.minus(new Spot(0, corner.radius(), 0))))));
        }
        return under;
    }

    /** The whole tick, the bodywork kept out of all it has {@code met}. */
    private Working worked(final Rough before, final Asked asked, final double seconds, final List<Under> under,
                           final List<Met> met) {
        final int steps = (int) Math.ceil(seconds / SMALL - 1e-9);
        final Working working = new Working(before, asked, seconds, steps, under, met);
        for (int step = 0; step < steps; step++) {
            working.step(seconds / steps);
        }
        return working;
    }

    /** One tick being worked out. */
    private final class Working {

        private final Rough before;
        private final Asked asked;
        private final Body body;
        private final List<Rolling> wheels = new ArrayList<>();
        /** Its axles that are one stiff beam. */
        private final List<Beam> beams = new ArrayList<>();
        private final List<Under> under;
        private final Scraping scraping;
        private final Optional<Riding> rider;
        private final double steering;
        private Optional<Drivetrain> through;
        private double by;

        private Working(final Rough before, final Asked asked, final double seconds, final int steps,
                        final List<Under> under, final List<Met> met) {
            this.before = before;
            this.asked = asked;
            this.body = new Body(before.build(), before.moves());
            this.by = before.steered();
            this.through = before.through();
            this.steering = Math.clamp(asked.steer() - by, -STEERS * seconds, STEERS * seconds) / steps;
            for (int k = 0; k < before.wheels().size(); k++) {
                wheels.add(new Rolling(before.build().corners().get(k), before.wheels().get(k), under.get(k)
                        .hold(), before.build().grip()));
            }
            beamed();
            this.under = under;
            this.scraping = new Scraping(met);
            this.rider = before.build().leaning().map(leaning -> new Riding(before.build(), leaning, before.gravity()));
        }

        /** Its beams found: each from its first wheel to the one opposite that. */
        private void beamed() {
            for (int k = 0; k < wheels.size(); k++) {
                final Corner corner = wheels.get(k).corner();
                if (corner.beam() > 0 && corner.other() > k && beams.stream().noneMatch(beam -> beam.has(
                        corner))) {
                    beams.add(new Beam(wheels.subList(k, corner.other() + 1)));
                }
            }
        }

        /** How far what wheel {@code k} is on tilts up to the right; not at all, of one held by itself. */
        private double tilts(final int k) {
            final Rolling wheel = wheels.get(k);
            final Rolling other = wheels.get(wheel.corner().other());
            final double apart = other.corner().at().across() - wheel.corner().at().across();
            return wheel.corner().beam() > 0 || wheel.corner().rocks() ? (other.up() - wheel.up()) / apart : 0;
        }

        private void step(final double seconds) {
            final Build build = before.build();
            final Asked told = rider.map(on -> on.eased(asked, body, wheels)).orElse(asked);
            by = rider.map(on -> on.steered(body, wheels, by, told, seconds)).orElse(by + steering);
            final Spot went = body.goes();
            body.pushed(new Spot(0, -before.gravity() * build.mass(), 0));
            body.pushed(went.times(-0.5 * Build.AIR * build.power().drag() * went.length()));
            boolean stands = false;
            for (int k = 0; k < wheels.size(); k++) {
                final Rolling wheel = wheels.get(k);
                wheel.stood(body, under.get(k).about(), turned(wheel.corner()), tilts(k), seconds);
                stands |= wheel.wheel().stands();
            }
            rider.ifPresent(on -> on.propped(body, wheels, told));
            sprung(seconds);
            final Spot ahead = body.way(new Spot(0, 0, 1));
            through = new Driving(build, helped, through).turned(wheels, told, went.dot(ahead), before.gravity() * ahead
                    .up(), seconds);
            body.hastened(seconds);
            scraping.kept(body, seconds);
            // on something, as fast as it now goes, which keeps springs from winding themselves up; in the air, as fast
            // as it went on the way, which is how a thing falls
            body.moved(stands || scraping.met() > 0 ? body.goes() : went.plus(body.goes()).times(0.5), seconds);
        }

        private void sprung(final double seconds) {
            final double[] up = wheels.stream().mapToDouble(Rolling::up).toArray();
            final double[] rising = wheels.stream().mapToDouble(Rolling::rising).toArray();
            final double[] lifted = wheels.stream().mapToDouble(Rolling::lifted).toArray();
            beams.forEach(beam -> beam.sprung(body, seconds));
            for (final Rolling wheel : wheels) {
                final int other = wheel.corner().other();
                if (wheel.corner().rocks()) {
                    wheel.rocked(body, lifted[other], seconds);
                } else if (wheel.corner().beam() <= 0) {
                    wheel.sprung(body, up[other], rising[other], seconds);
                }
            }
        }

        /** How far a wheel is turned: both of an axle about one spot, so the inner one further. */
        private double turned(final Corner corner) {
            final double middle = by * corner.lock();
            if (Math.abs(middle) < 1e-9) {
                return 0;
            }
            final double base = before.build().wheelbase();
            return Math.atan(base / (base / Math.tan(middle) - (corner.at().across() + before.build().middle()
                    .across())));
        }

        private Explained<Machine, Rough, Why> done() {
            final Moves moves = body.moves();
            final boolean still = moves.goes().length() < STILL && moves.spins().length() < STILL && wheels.stream()
                    .allMatch(wheel -> Math.abs(wheel.spins()) < STILL && Math.abs(wheel.rising()) < STILL)
                    && asked.equals(before.asked()) && Math.abs(by - before.steered()) < STEERED;
            final Rough now = new Rough(before.build(), moves, wheels.stream().map(Rolling::wheel).toList(), by,
                    asked, still ? before.still() + 1 : 0, before.gravity(), before.round(), through);
            return new Explained<>(now, explaining.on() ? new Why.Worked(now.standing(), scraping.met(), scraping
                    .hardest(), false) : Why.Unsaid.UNSAID);
        }
    }
}
