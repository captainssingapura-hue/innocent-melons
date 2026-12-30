package melons.innocent.core.offroad;

import melons.innocent.core.free.Body;
import melons.innocent.core.free.Met;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Scraping;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** One vehicle while a tick of it is worked out: what pushes it, its wheels and its springs. By one thread. */
final class Working {

    /** How fast its steering goes over at most, of its lock, a second. */
    private static final double STEERS = 2.6;
    /** Slower than so many metres and radians a second it stands still. */
    private static final double STILL = 0.003;
    /** Its steering gone over less than this in a tick, of its lock, it is not steered. */
    private static final double STEERED = 1e-6;


    private final Rough before;
    private final Helped helped;
    private final Asked asked;
    private final Body body;
    private final List<Rolling> wheels = new ArrayList<>();
    /** Its axles that are one stiff beam. */
    private final List<Beam> beams = new ArrayList<>();
    private final List<Under> under;
    private final Scraping scraping;
    private final Optional<Riding> rider;
    private final Optional<Flying> flying;
    private final double steering;
    private Optional<Drivetrain> through;
    private double by;
    private Spot went = new Spot(0, 0, 0);
    private boolean stands;

    /** As {@code before} left it, told {@code asked} for {@code steps} steps that make up so many {@code seconds}. */
    Working(final Rough before, final Asked asked, final Helped helped, final double seconds, final int steps,
            final List<Under> under, final List<Met> met) {
        this.helped = helped;
        this.before = before;
        this.asked = asked;
        this.body = new Body(before.build().mass(), before.build().turning(), before.moves());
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
        this.flying = before.build().rotary().map(rotary -> new Flying(before.build(), rotary, before.rotor().orElseGet(
                Rotor::new), before.gravity()));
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

    /** What pushes it found, and all of that felt for a step of {@code seconds}, it drawing what {@code drawn} says. */
    void hastened(final Driving.Drags drawn, final double seconds) {
        final Build build = before.build();
        final Asked told = rider.map(on -> on.eased(asked, body, wheels)).or(() -> flying.map(on -> on.eased(asked,
                body, wheels))).orElse(asked);
        by = rider.map(on -> on.steered(body, wheels, by, told, seconds)).orElse(by + (flying.isPresent() ? Math
                .clamp(told.steer() - by, -STEERS * seconds, STEERS * seconds) : steering));
        went = body.goes();
        body.pushed(new Spot(0, -before.gravity() * build.mass(), 0));
        body.pushed(went.times(-0.5 * Build.AIR * build.power().drag() * went.length()));
        stands = false;
        for (int k = 0; k < wheels.size(); k++) {
            final Rolling wheel = wheels.get(k);
            wheel.stood(body, under.get(k).about(), turned(wheel.corner()), tilts(k), seconds);
            stands |= wheel.wheel().stands();
        }
        rider.ifPresent(on -> on.propped(body, wheels, told));
        sprung(seconds);
        final Spot ahead = body.way(new Spot(0, 0, 1));
        // what flies is pushed by its propeller, and its wheels are only braked
        final Optional<Drivetrain> engine = through;
        through = flying.map(on -> on.flown(body, wheels, asked, engine, seconds)).orElse(engine);
        final Optional<Drivetrain> next = new Driving(build, helped, flying.isPresent() ? Optional.empty() : engine,
                drawn).turned(wheels, told, went.dot(ahead), before.gravity() * ahead.up(), seconds);
        through = flying.isPresent() ? through : next;
        body.hastened(seconds);
    }

    Body body() {
        return body;
    }

    Scraping scraping() {
        return scraping;
    }

    /** Whether it is on anything. */
    boolean touches() {
        return stands || scraping.met() > 0;
    }

    /** How hard it is to roll, in newtons. */
    double rolls() {
        return wheels.stream().mapToDouble(wheel -> wheel.rolls() / wheel.corner().radius()).sum();
    }

    /**
     * Gone on for a step of {@code seconds}: on something, as it {@code touches}, as fast as it now goes, which keeps
     * springs from winding themselves up; in the air, as fast as it went on the way, which is how a thing falls.
     */
    void moved(final boolean touches, final double seconds) {
        body.moved(touches ? body.goes() : went.plus(body.goes()).times(0.5), seconds);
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

    /** Whether it stands as still as it did, told the same. */
    boolean still() {
        final Moves moves = body.moves();
        return moves.goes().length() < STILL && moves.spins().length() < STILL && wheels.stream().allMatch(wheel -> Math
                .abs(wheel.spins()) < STILL && Math.abs(wheel.rising()) < STILL) && asked.equals(before.asked()) && Math
                        .abs(by - before.steered()) < STEERED && flying.map(Flying::rotor).stream().allMatch(rotor ->
                                rotor .turns() == 0);
    }

    /** It as it is now, for so many ticks {@code still}, drawing what is {@code behind} it. */
    Rough done(final int still, final Optional<Behind> behind) {
        return new Rough(before.build(), body.moves(), wheels.stream().map(Rolling::wheel).toList(), by, asked, still,
                before.gravity(), before.round(), through, behind, flying.map(Flying::rotor));
    }
}
