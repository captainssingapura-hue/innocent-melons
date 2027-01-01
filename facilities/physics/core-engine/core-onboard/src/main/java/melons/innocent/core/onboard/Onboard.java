package melons.innocent.core.onboard;

import java.util.Optional;

import melons.innocent.core.flying.Controls;
import melons.innocent.core.flying.Flight;

/**
 * The system on board an aeroplane, as one step leaves it: it reads its instruments and moves its controls, and has no
 * other way to move it. Whether it flies by itself or helps whoever flies it by hand, it goes from one to the other as
 * the aeroplane goes just then, so nothing jumps.
 *
 * @param of       what it knows of the aeroplane
 * @param by       what flies it
 * @param held     what is held, or would be were all let go
 * @param wanted   how it is to go just now
 * @param turning  whether it is being turned by hand, or has not come level since
 * @param climbing whether it is being made to climb or sink by hand, or has not come level since
 * @param trims    what has been found out of where the controls are to stand
 * @param controls where they are to be
 * @param journey  the whole flight it is on, or was on till it was taken by hand; nothing, where there is none
 */
public record Onboard(Figures of, By by, Held held, Wanted wanted, boolean turning, boolean climbing, Trims trims,
                      Controls controls, Optional<Journey> journey) {

    /** How much faster or slower it is to go for each second that is asked, in metres a second. */
    private static final double FASTER = 6;
    /** How quickly its power's lever is moved by hand, of all the way a second. */
    private static final double LEVER = 0.5;
    /** Helped, how far it leans at the most, in radians, and how fast it is rolled; and how much more it climbs. */
    private static final double LEANS = Math.toRadians(60);
    private static final double ROLLS = 0.8;
    private static final double PITCHES = 5;
    /** Leaning no more than this, in radians, it is level; and rising no faster than this, in metres a second. */
    private static final double LEVEL = Math.toRadians(3);
    private static final double FLAT = 0.4;
    /** How much the pedals do beside what is done for whoever flies it. */
    private static final double PEDALS = 0.5;
    /** No nearer than this to the fastest it may ever go, and how far over a stall it is held. */
    private static final double NEVER = 0.92;
    private static final double SLOWEST = 1.25;
    /** How fast it is to go up as it is pulled off the ground, in metres a second. */
    private static final double RISES = 2;
    /** Its flaps so far down it comes in; no further than so, it goes on; and climbing so fast it has left. */
    private static final double COMES_IN = 0.6;
    private static final double GOES_ON = 0.3;
    private static final double AWAY = 2;
    /** How much of all the way its tail is turned in a second, its stick held all the way over. */
    private static final double TURNS = 0.1;
    /** No nearer the ground than this, in metres, are its legs folded. */
    private static final double CLEAR = 10;
    /** With less of its power on than this it is being brought down. */
    private static final double IDLES = 0.05;

    /** As it is begun, flying as {@code now}: by itself, going on so. */
    public Onboard(final Flight now) {
        this(new Figures(now), new Readings(now), now.controls());
    }

    private Onboard(final Figures of, final Readings now, final Controls controls) {
        this(of, By.ITSELF, new Held(now.heading(), now.high(), Math.max(now.speed(), of.speeds().climbs())), new
                Wanted(0, 0, Math.max(now.speed(), of.speeds().climbs()), 0), false, false, new Trims(), controls,
                        Optional.empty());
    }

    /** The flight it is on gone on with, to be flown as {@code route} says. */
    public Onboard rerouted(final Route route) {
        return new Onboard(of, by, held, wanted, turning, climbing, trims, controls, journey.map(one -> one.rerouted(
                route)));
    }

    /** It sent on a whole flight, or on with one, going as {@code now}. */
    public Onboard sent(final Route route, final Readings now) {
        return new Onboard(of, By.WHOLE, held, wanted, false, false, trims, controls, Optional.of(new Journey(route,
                now)));
    }

    /** It set to hold {@code other} from now on, by itself; as fast as it may go, where that is faster or slower. */
    public Onboard set(final Held other) {
        return new Onboard(of, By.ITSELF, new Held(other.heading(), other.high(), within(other.speed())), wanted, false,
                false, trims, controls, journey);
    }

    /** It given back what flies it, going as {@code now}: it goes on straight, as high and as fast. */
    public Onboard given(final Readings now) {
        return set(new Held(now.track(), now.high(), now.speed()));
    }

    private double within(final double speed) {
        return Math.clamp(speed, SLOWEST * of.speeds().lands(), NEVER * of.speeds().never());
    }

    /** A step of {@code seconds} on, flown {@code by} that, by hand as {@code moved}, going as {@code now}. */
    public Onboard stepped(final By next, final Moved moved, final Readings now, final double seconds) {
        return stepped(next, moved, now, seconds, new Levered());
    }

    /** The same, but for what is {@code set} by its levers. */
    public Onboard stepped(final By next, final Moved moved, final Readings now, final double seconds,
                           final Levered set) {
        final Figures knows = of.weighing(now.mass());
        final Onboard on = knowing(set.knows(knows)).worked(next, moved, now, seconds);
        final Spoils spoils = new Spoils(knows);
        final Controls told = on.controls.flapped(new Stages(of.speeds().stops()).down(on.controls.flaps(), controls
                .flaps())).legged(legs(on.controls.flaps(), now)).tailed(tail(next, now, seconds));
        final Controls does = set.over(next == By.BARE && !now.rolling() ? told : told.pushing(spoils.pushes(told, now))
                .spoiled(spoils.open(told, controls, now, on.held.speed())), controls, knows, now);
        final Slowing slowing = trims.slowing().next(now, does, knows.speeds().lands(), seconds);
        return on.knowing(knows).told(on.trims.slowed(slowing), slowing.braked(does, next != By.WHOLE && moved
                .power() < 0, set.slows(), controls.brakes(), seconds));
    }

    /** The same with {@code other} known of the aeroplane, and to go no slower than that lets it. */
    private Onboard knowing(final Figures other) {
        final double least = SLOWEST * other.speeds().lands();
        return new Onboard(other, by, held.speed() < least ? new Held(held.heading(), held.high(), least) : held,
                wanted, turning, climbing, trims, controls, journey);
    }

    /**
     * How far its tail is to be turned, where that turns: a little further all the while its stick is held off its
     * middle, till it stands there by itself. As it is left, flown by hand alone or rolling fast; and as it was made,
     * standing.
     */
    private double tail(final By next, final Readings now, final double seconds) {
        if (now.rolling()) {
            return now.speed() < of.speeds().lands() / 2 ? 0 : controls.tail();
        }
        return next == By.BARE ? controls.tail() : Math.clamp(controls.tail() + TURNS * controls.pitch() * seconds, -1,
                1);
    }

    /**
     * How far its legs are to be down, where they fold: up once it is well off the ground and climbs away or goes fast;
     * down again as it comes in, slow, its flaps nearly all down, or goes no faster than it lands; and between those as
     * they were.
     */
    private double legs(final double flaps, final Readings now) {
        if (now.rolling() || now.speed() < of.speeds().lands() || flaps > COMES_IN && now.climbs() < FLAT) {
            return 1;
        }
        return now.under().far() > CLEAR && (flaps < GOES_ON || now.climbs() > AWAY) ? 0 : controls.legs();
    }

    private Onboard worked(final By next, final Moved moved, final Readings now, final double seconds) {
        if (now.rolling() && next != By.BARE && next != By.WHOLE) {
            return rolled(next, moved, now, seconds);
        }
        final Rights rights = new Rights(of);
        if (next != By.BARE && next != By.EASED && rights.asked(now)) {
            final Hands.Does does = rights.done(now, trims, controls.power(), seconds);
            return new Onboard(of, next, held, wanted, turning, climbing, does.trims(), does.controls(), journey);
        }
        return switch (next) {
            case ITSELF -> !now.powered() ? glided(now, seconds) : flown(next, held, new Autopilot(of).wanted(held,
                    now), false, false, now, seconds);
            case HELPED -> helped(moved, now, seconds);
            case EASED -> eased(moved, now, seconds);
            case BARE -> bare(moved, now, seconds);
            case WHOLE -> whole(now, seconds);
        };
    }

    private Onboard flown(final By next, final Held kept, final Wanted wants, final boolean turns, final boolean climbs,
                          final Readings now, final double seconds) {
        final Hands.Does does = new Hands(of).done(wants, now, trims, seconds);
        return new Onboard(of, next, kept, wants, turns, climbs, does.trims(), does.controls(), journey);
    }

    /** By itself, with no engine left. */
    private Onboard glided(final Readings now, final double seconds) {
        final Hands.Does does = new Powerless(of).done(held.heading(), now, trims, seconds);
        return new Onboard(of, By.ITSELF, held, wanted, false, false, does.trims(), does.controls(), journey);
    }

    private Onboard whole(final Readings now, final double seconds) {
        final Manager.Does does = new Manager(of).done(journey.orElseThrow(), now, trims, seconds);
        return new Onboard(of, By.WHOLE, does.held(), wanted, false, false, does.trims(), does.controls(), Optional.of(
                does.journey()));
    }

    /** On its wheels: by itself, with nowhere to fly to, it stands on its brakes. */
    private Onboard rolled(final By next, final Moved moved, final Readings now, final double seconds) {
        final double told = next == By.ITSELF ? 0 : lever(moved, seconds);
        final double lever = moved.power() <= 0 && told < IDLES ? 0 : told;
        final Hands.Does does = new Hands(of).rolled(new ByHand(of).rolling(next == By.ITSELF ? new Moved(0, 0, 0, -1) :
                moved, now, lever), now, trims, seconds);
        final Held kept = new Held(now.heading(), now.high(), within(of.speeds().climbs()));
        final Wanted rises = new Wanted(0, moved.pitch() > 0 ? RISES : 0, kept.speed(), 0);
        return new Onboard(of, next, kept, rises, false, false, does.trims(), does.controls(), journey);
    }

    private Onboard helped(final Moved moved, final Readings now, final double seconds) {
        final boolean turns = moved.roll() != 0 || turning(now);
        final boolean climbs = moved.pitch() != 0 || climbing(now);
        final Held kept = new Held(turns ? now.track() : held.heading(), climbs ? now.high() : held.high(),
                within(held .speed() + moved.power() * FASTER * seconds));
        final Autopilot autopilot = new Autopilot(of);
        final Wanted goes = autopilot.wanted(kept, now);
        final double speed = of.sensibly(kept.speed(), now);
        final double rises = moved.pitch() * (moved.pitch() > 0 ? of.flown().climbs() : of.flown().sinks());
        final Wanted wants = new Wanted(turns ? moved.roll() * of.flown().banks() : goes.bank(), climbs ?
                autopilot.kept(rises, speed, now, goes.flaps()) : goes.climbs(), climbs ? speed +
                        autopilot.hurried(rises) : goes.speed(), goes.flaps());
        return flown(By.HELPED, kept, lands(moved, now) ? landing(wants, moved, now) : wants, turns, climbs, now,
                seconds);
    }

    /** Whether it is being brought down onto the ground: told to go down near it, or let go as it is about to touch. */
    private boolean lands(final Moved moved, final Readings now) {
        return moved.pitch() < 0 || moved.pitch() == 0 && controls.power() < IDLES && new
                Softly(now.speed()).touches(now.under() .far());
    }

    /** {@code wants}, but let down softly, its power off, and touching the way it goes over the ground. */
    private Wanted landing(final Wanted wants, final Moved moved, final Readings now) {
        final Softly softly = new Softly(now.speed());
        final double far = now.under().far();
        final double least = softly.climbs(far, now.under().rises(), now.climbs());
        if (moved.pitch() < 0 && wants.climbs() > least) {
            return wants;
        }
        final Wanted down = new Wanted(wants.bank(), least, softly.slowed(far) * SLOWEST * of.speeds()
                .lands(), 1);
        return moved.roll() == 0 && moved.yaw() == 0 ? softly.pointed(down, far, now.track()) : down;
    }

    /** Whether it still comes out of a bend, or was flown otherwise till now and leans. */
    private boolean turning(final Readings now) {
        return (turning || by == By.EASED || by == By.BARE) && Math.abs(now.bank()) > LEVEL;
    }

    private boolean climbing(final Readings now) {
        return (climbing || by == By.EASED || by == By.BARE) && Math.abs(now.climbs()) > FLAT;
    }

    /** Its power as the lever is, which is moved from where it was. */
    private double lever(final Moved moved, final double seconds) {
        return Math.clamp(controls.power() + moved.power() * LEVER * seconds, 0, 1);
    }

    private Onboard eased(final Moved moved, final Readings now, final double seconds) {
        final Tumbles tumbles = new Tumbles(of);
        return tumbles.flies(now) ? tumbled(tumbles.done(moved, now, trims, lever(moved, seconds), seconds), now)
                : upright(moved, now, seconds);
    }

    /** Any way up. */
    private Onboard tumbled(final Hands.Does does, final Readings now) {
        return new Onboard(of, By.EASED, new Held(now.heading(), now.high(), within(now.speed())), new Wanted(now
                .bank(), now.climbs(), now.speed(), 0), false, false, does.trims(), does.controls(), journey);
    }

    private Onboard upright(final Moved moved, final Readings now, final double seconds) {
        final boolean on = by == By.EASED;
        final double leans = Math.clamp((on ? wanted.bank() : now.bank()) + moved.roll() * ROLLS * seconds, -LEANS,
                LEANS);
        final double rises = (on ? wanted.climbs() : now.climbs()) + moved.pitch() * PITCHES * seconds;
        final Autopilot autopilot = new Autopilot(of);
        final double flaps = autopilot.flaps(now.speed());
        final Wanted wants = new Wanted(moved.roll() == 0 && Math.abs(leans) < LEVEL ? 0 : leans,
                Math.max(autopilot.kept( Math.clamp(rises, -2.5 * of.flown().sinks(), 1.5 * of.flown().climbs()),
                        now.speed(), now, flaps), rises < 0 ? new Softly(now.speed()).climbs(now.under().far(),
                                now.under().rises(), now.climbs())
                        : Double.NEGATIVE_INFINITY), now.speed(), flaps);
        final Onboard flown = flown(By.EASED, new Held(now.heading(), now.high(), within(now.speed())), wants, false,
                false, now, seconds);
        final Controls does = flown.controls;
        return flown.told(flown.trims.powered(lever(moved, seconds)), new Controls(does.pitch(), does.roll(),
                        Math.clamp(does.yaw() + PEDALS * moved.yaw(), -1, 1), lever( moved, seconds), does.flaps(),
                                braked(moved, now)));
    }

    /**
     * Its power off and asked for less still, it is braked; and so, off its wheels, it does nothing. With some on, it
     * is held till it may be let roll.
     */
    private double braked(final Moved moved, final Readings now) {
        return controls.power() == 0 && (moved.power() < 0 || now.over() < 1) || !now.ready() && now.over() < 1 ? 1 : 0;
    }

    /** The stick stays trimmed as it was when it was taken. */
    private Onboard bare(final Moved moved, final Readings now, final double seconds) {
        final double lever = lever(moved, seconds);
        return new Onboard(of, By.BARE, new Held(now.heading(), now.high(), within(now.speed())), wanted, false, false,
                new Trims(trims.pitch(), trims.roll(), trims.yaw(), lever), new Controls(Math.clamp(trims.pitch() +
                        moved .pitch(), -1, 1), Math.clamp(trims.roll() + moved.roll(), -1, 1), Math.clamp(trims.yaw()
                                + moved .yaw(), -1, 1), lever, new Autopilot(of).flaps(now.speed()), braked(moved,
                                        now)), journey);
    }

    private Onboard told(final Trims other, final Controls does) {
        return new Onboard(of, by, held, wanted, turning, climbing, other, does, journey);
    }
}
