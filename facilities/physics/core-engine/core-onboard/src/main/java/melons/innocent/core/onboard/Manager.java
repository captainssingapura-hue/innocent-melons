package melons.innocent.core.onboard;

import java.util.ArrayList;
import java.util.List;

import melons.innocent.core.flying.Controls;

/**
 * What flies an aeroplane a whole flight, from standing at the end of one strip to standing on another, which it knows
 * beforehand. It says how the aeroplane is to go, phase by phase, and leaves it to the autopilot's laws and to what
 * moves the controls to have it go so. Coming in too far off its line it goes round and tries again.
 *
 * @param of what it knows of the aeroplane
 */
public record Manager(Figures of) {

    /** How far in from the end of the strip it lines up, how near that and how straight is enough, in metres, radians.
     * */
    private static final double IN = 15;
    private static final double NEARLY = 4;
    private static final double STRAIGHT = 0.05;
    /** How tight it turns along the ground, how fast it goes there, and how slowly it comes to where it stands. */
    private static final double TIGHT = 13;
    private static final double TAXIES = 7;
    private static final double SLOWLY = 1.5;
    /** How long its power comes up for on its brakes, in seconds. */
    private static final double COMES_UP = 2.5;
    /** How far its flaps are down to take off; and how far up its nose is as it runs, and as it lifts, in radians. */
    private static final double FLAPS = 0.5;
    private static final double RUNS = Math.toRadians(3);
    private static final double LIFTS = Math.toRadians(8);
    /** How many times as fast as it would only just fly it lifts, and it comes in. */
    private static final double OFF = 1.1;
    private static final double NEARS = 1.3;
    /** Over the strip by this much it has left it, and by this much it may turn. */
    private static final double LEFT = 4;
    private static final double TURNS = 90;
    /** How fast it goes up at least as it climbs out, in metres a second. */
    private static final double RISES = 1.8;
    /** Of how far it leans at the most, how much its bends are flown with. */
    private static final double LEANS = 0.8;
    /** How high over a strip the way straight in to it begins, and how far beyond its end it is aimed for. */
    private static final double FIX = 150;
    private static final double AIMS = 25;
    /** How steeply it comes down on its way, and how far before the way in it goes level, and slows. */
    private static final double SINKS = Math.toRadians(4);
    private static final double LEVELS = 300;
    private static final double SLOWS = 1_200;
    /** How far ahead it looks for coming back to its way, in seconds, and how quickly it turns for that. */
    private static final double COMES = 5;
    private static final double TURNED = 0.6;
    /** How quickly it is brought back to the slope it comes down, a second. */
    private static final double BACK = 0.35;
    /** This low it is to be this near its line, in metres, or it goes round. */
    private static final double DECIDES = 30;
    private static final double NEAR = 6;
    /** From how high it is let down, in seconds at the rate it sinks; how softly; and how fast it may come down. */
    private static final double FLARES = 3.2;
    private static final double SOFTLY = 2.6;
    private static final double TOUCHES = 0.5;
    /** How low its nose is turned along the strip. */
    private static final double ALONG = 1.8;
    /** How long it takes to come to sink as it is to, in seconds. */
    private static final double LAGS = 1.1;
    /** How long its power is taken off for then, in seconds. */
    private static final double IDLES = 4;
    /** How hard it is braked as it rolls out, and how slowly it goes to be standing. */
    private static final double BRAKES = 0.6;
    private static final double STILL = 0.15;

    /**
     * What it does at a moment.
     *
     * @param journey  how far the flight has come
     * @param held     what is held
     * @param controls where the controls are to be
     * @param trims    what has been found out of where they stand
     */
    public record Does(Journey journey, Held held, Controls controls, Trims trims) {
    }

    /** What it does, the aeroplane going as {@code now}, a step of {@code seconds}. */
    public Does done(final Journey was, final Readings now, final Trims trims, final double seconds) {
        final Journey journey = come(was, now).on(seconds);
        final Held held = held(journey, now);
        final Hands hands = new Hands(of);
        final Hands.Does does = switch (journey.phase()) {
            case TAXIES, LINES_UP, RUNS, LIFTS, ROLLS_OUT, STANDS -> hands.rolled(rolling(journey, now), now, trims,
                    seconds);
            case CLIMBS, GOES, SINKS, COMES_IN, FLARES -> hands.done(wanted(journey, held, now), now, trims, seconds);
        };
        return new Does(journey, held, journey.phase() == Phase.FLARES ? idle(does.controls(), journey) : does
                .controls(), does.trims());
    }

    /** Its power taken off as it is let down. */
    private Controls idle(final Controls does, final Journey journey) {
        return new Controls(does.pitch(), does.roll(), does.yaw(), does.power() * Math.max(0, 1 - journey.since()
                / IDLES), does.flaps(), 0);
    }

    /** How far the flight has come, the aeroplane going as {@code now}. */
    private Journey come(final Journey was, final Readings now) {
        final Airstrip.Way from = was.route().from();
        final Airstrip.Way to = was.route().to();
        final double lifts = OFF * of.stalls(FLAPS);
        return switch (was.phase()) {
            case TAXIES -> taxies(was, now);
            case LINES_UP -> was.since() > COMES_UP ? was.next(Phase.RUNS) : was;
            case RUNS -> now.speed() > lifts ? was.next(Phase.LIFTS) : was;
            case LIFTS -> now.high() > from.high(from.beyond(now.at())) + LEFT ? was.next(Phase.CLIMBS) : was;
            case CLIMBS -> now.high() > left(was).to().up() + TURNS ? was.next(Phase.GOES).along(path(was.route(), now))
                    : was;
            case GOES, SINKS -> along(was, now);
            case COMES_IN -> over(to, now) < DECIDES && over(to, now) > DECIDES / 2 && Math.abs(to.beside(now.at()))
                    > NEAR ? was.round() : over(to, now) < Math.max(3, -now.climbs() * FLARES) ? was.next(Phase.FLARES)
                            : was;
            case FLARES -> now.rolling() ? was.next(Phase.ROLLS_OUT) : was;
            case ROLLS_OUT -> now.over() < STILL ? was.next(Phase.STANDS) : was;
            case STANDS -> was;
        };
    }

    /** To the end of the strip, unless it stands there. */
    private Journey taxies(final Journey was, final Readings now) {
        final Airstrip.Way from = was.route().from();
        if (was.path().isEmpty() && Math.abs(from.beside(now.at())) < NEARLY && Math.abs(from.beyond(now.at()) - IN)
                < 2 * NEARLY && Math.abs(Math.IEEEremainder(now.heading() - from.heading(), 2 * Math.PI)) < STRAIGHT) {
            return was.next(Phase.LINES_UP);
        }
        final Path path = was.path().orElseGet(() -> new Path(new Shortest(now.at(), now.heading(), from.at(IN), from
                .heading(), TIGHT).pieces(), 0)).come(now.at());
        return path.all(now.at()) < 0.5 ? new Journey(was.route()) : was.along(path);
    }

    /** Which strip it has just left: having gone round, the one it was to land on. */
    private Airstrip.Way left(final Journey journey) {
        return journey.again() > 0 ? journey.route().to() : journey.route().from();
    }

    private double over(final Airstrip.Way strip, final Readings now) {
        return now.high() - strip.high(strip.beyond(now.at()));
    }

    private Journey along(final Journey was, final Readings now) {
        final Path path = was.path().orElseGet(() -> path(was.route(), now)).come(now.at());
        final Journey on = was.along(path);
        if (path.last()) {
            return on.next(Phase.COMES_IN);
        }
        return was.phase() == Phase.GOES && high(on, now) < was.route().high() ? on.next(Phase.SINKS) : on;
    }

    /** From where it is, as it goes, to the way straight in, and along that. */
    private Path path(final Route route, final Readings now) {
        final Airstrip.Way to = route.to();
        final double out = FIX / Math.tan(to.use().glides()) - AIMS;
        // as fast as it will truly go, and the wind behind it
        final double fast = route.speed() * now.fast() / Math.max(1, now.speed()) + now.wind().length();
        final double radius = fast * fast / (9.81 * Math.tan(LEANS * of.flown().banks()));
        final List<Piece> pieces = new ArrayList<>(new Shortest(now.at(), now.track(), to.at(-out), to.heading(),
                radius).pieces());
        pieces.add(new Piece(to.at(-out), to.heading(), out + to.far(), 0));
        return new Path(pieces, 0);
    }

    /** How high it is to be on its way: as high as it is to go, but where it has to come down to the way in. */
    private double high(final Journey journey, final Readings now) {
        final double left = journey.path().orElseThrow().left(now.at());
        return Math.min(journey.route().high(), journey.route().to().from().up() + FIX + Math.max(0, left - LEVELS)
                * Math.tan(SINKS));
    }

    /** How high the slope it comes down is where it is. */
    private double slope(final Airstrip.Way to, final Readings now) {
        return to.high(AIMS) + Math.max(0, AIMS - to.beyond(now.at())) * Math.tan(to.use().glides());
    }

    private Held held(final Journey journey, final Readings now) {
        final Route route = journey.route();
        final double in = NEARS * of.speeds().lands();
        return switch (journey.phase()) {
            case TAXIES, LINES_UP, RUNS, LIFTS, CLIMBS -> new Held(left(journey).heading(), route.high(),
                    of.speeds().climbs());
            case GOES, SINKS -> new Held(way(journey, now), high(journey, now), journey.path().orElseThrow().left(now
                    .at()) < SLOWS ? 1.15 * in : route.speed());
            case COMES_IN, FLARES, ROLLS_OUT, STANDS -> new Held(route.to().heading(), slope(route.to(), now), in);
        };
    }

    private double way(final Journey journey, final Readings now) {
        final Path path = journey.path().orElseThrow();
        final Piece piece = path.pieces().get(path.on());
        return piece.heading(piece.gone(now.at()));
    }

    /** How it is to go through the air. */
    private Wanted wanted(final Journey journey, final Held held, final Readings now) {
        final Autopilot autopilot = new Autopilot(of);
        return switch (journey.phase()) {
            case GOES, SINKS -> autopilot.wanted(held, now, journey.path().orElseThrow().turns(now, COMES * now.speed(),
                    TURNED));
            case COMES_IN -> autopilot.wanted(held, now, turns(journey.route().to(), now)).rising(-now.over() * Math
                    .tan(journey.route().to().use().glides()) + BACK * (held.high() - now.high()), 1);
            // let down pointing where the wind has it, and turned along the strip only as it touches
            case FLARES -> {
                final Wanted down = autopilot.wanted(held, now, turns(journey.route().to(),
                    now)).rising(slopes(journey, now) - Math.max(TOUCHES, (over(journey.route().to(), now) + LAGS *
                            now.climbs()) / SOFTLY), 1);
                yield over(journey.route().to(), now) < ALONG ? down.pointing(journey.route().to().heading()) : down;
            }
            // just off the ground it goes on up, and comes to its speed the slower
            default -> autopilot.wanted(held, now, turns(left(journey), now)).atLeast(RISES);
        };
    }

    /** How fast the strip under it rises as it goes. */
    private double slopes(final Journey journey, final Readings now) {
        final Airstrip.Way to = journey.route().to();
        return now.over() * (to.to().up() - to.from().up()) / to.far();
    }

    /** How fast to turn to come to the middle line of {@code strip} and along it. */
    private double turns(final Airstrip.Way strip, final Readings now) {
        return new Path(List.of(new Piece(strip.from(), strip.heading(), strip.far(), 0)), 0).turns(now, Math.max(20,
                COMES * now.speed()), TURNED);
    }

    /** Along the ground, slower where it comes to stand. */
    private Rolling taxiing(final Path path, final Readings now) {
        final double off = Math.min(TAXIES, SLOWLY + path.all(now.at()) / 6) - now.over();
        return new Rolling(of.stands(), path.turns(now, 8, 0.8), Math.clamp(0.08 + 0.12 * off, 0, 0.5), 0, Math.clamp(
                -0.3 * off - 0.1, 0, 0.5));
    }

    /** How it is to go along the ground. */
    private Rolling rolling(final Journey journey, final Readings now) {
        final double turns = turns(journey.phase().compareTo(Phase.GOES) < 0 ? journey.route().from() : journey.route()
                .to(), now);
        final double level = Math.min(RUNS, of.stands());
        return switch (journey.phase()) {
            case TAXIES -> taxiing(journey.path().orElseThrow(), now);
            case LINES_UP -> new Rolling(of.stands(), 0, Math.min(1, 0.2 + 0.8 * journey.since()
                    / COMES_UP), FLAPS, 1);
            case RUNS -> new Rolling(level, turns, 1, FLAPS, 0);
            case LIFTS -> new Rolling(LIFTS, turns, 1, FLAPS, 0);
            case ROLLS_OUT -> new Rolling(now.speed() > of.speeds().lands() ? level : of.stands(), turns, 0, 1, BRAKES
                    * Math.min(1, journey.since()));
            default -> new Rolling(of.stands(), 0, 0, 0, 1);
        };
    }
}
