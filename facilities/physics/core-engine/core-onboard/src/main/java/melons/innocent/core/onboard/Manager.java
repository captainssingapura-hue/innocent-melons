package melons.innocent.core.onboard;

import java.util.ArrayList;
import java.util.List;

import melons.innocent.core.air.Weather;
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
    /** How fast it goes along the ground, and how slowly it comes to where it stands. */
    private static final double TAXIES = 7;
    private static final double SLOWLY = 1.5;
    /** How long its power comes up for on its brakes, in seconds. */
    private static final double COMES_UP = 2.5;
    /** How far up its nose is as it runs, and as it lifts, in radians. */
    private static final double RUNS = Math.toRadians(3);
    private static final double LIFTS = Math.toRadians(8);
    /** How many times as fast as it would only just fly it lifts, and it comes in. */
    private static final double OFF = 1.1;
    private static final double NEARS = 1.3;
    /** That where it is slippery, or it would float on far over the strip. */
    private static final double NEARER = 1.23;
    /** Over the strip by this much it has left it, and by this much it may turn. */
    private static final double LEFT = 4;
    /** With an engine failed it has left it once it is off it, so long after its nose came up, in seconds. */
    private static final double AIRBORNE = 2;
    private static final double TURNS = 90;
    /** How fast it goes up at least as it climbs out, in metres a second. */
    private static final double RISES = 1.8;
    /** Of how far it leans at the most, how much its bends are flown with. */
    private static final double LEANS = 0.8;
    /** How high over a strip the way straight in to it begins, and how far beyond its end it is aimed for. */
    private static final double FIX = 150;
    private static final double AIMS = 25;
    /** Where it is slippery: that at the most, and as a share of how long the strip is; and how steeply it comes down
     * on its way. */
    private static final double FURTHER = 300;
    private static final double SHARE = 0.08;
    private static final double SHALLOW = Math.toRadians(2.8);
    /** How long it comes straight in at the least, in seconds. */
    private static final double STRAIGHT_IN = 75;
    /** How steeply it comes down on its way, and how far before the way in it goes level, and slows. */
    private static final double SINKS = Math.toRadians(4);
    private static final double LEVELS = 300;
    /** Of how fast it climbs at the most, how fast it does so one minute with another. */
    private static final double CLIMBS = 0.6;
    private static final double SLOWS = 1_200;
    private static final double SLOWED = 0.6;
    /** How far ahead it looks for coming back to its way, in seconds, and how quickly it turns for that. */
    private static final double COMES = 5;
    private static final double TURNED = 0.6;
    /** How quickly it is brought back to the slope it comes down, a second. */
    private static final double BACK = 0.35;
    /** This low it is to be this near its line, in metres, or it goes round. */
    private static final double DECIDES = 30;
    private static final double NEAR = 6;
    /** From how high it is let down, in seconds at the rate it sinks. */
    private static final double FLARES = 3.2;
    /** How long its power is taken off for then, in seconds. */
    private static final double IDLES = 4;
    /** How hard it is braked as it rolls out, and how slowly it goes to be standing. */
    private static final double BRAKES = 0.6;
    private static final double STILL = 0.15;
    /** How quickly it surely loses its speed, braked as hard, in metres a second each second. */
    private static final double STOPPED = 2.6;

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
            case TAXIES, LINES_UP, RUNS, LIFTS, STOPS, ROLLS_OUT, STANDS -> hands.rolled(rolling(journey, now), now,
                    trims, seconds);
            case CLIMBS, GOES, SINKS, COMES_IN, FLARES -> hands.done(wanted(journey, held, now), now, trims, seconds);
            case GLIDES -> new Powerless(of).done(held.heading(), now, trims, seconds);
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
        if (!now.powered() && was.phase() != Phase.GLIDES && was.phase() != Phase.STANDS) {
            return was.gliding(now);
        }
        final Airstrip.Way from = was.route().from();
        final Airstrip.Way to = was.route().to();
        final double lifts = OFF * of.stalls(of.off());
        return switch (was.phase()) {
            case TAXIES -> taxies(was, now);
            case LINES_UP -> was.since() > COMES_UP && now.ready() ? was.next(Phase.RUNS) : was;
            // off its line, or with an engine failed, it goes no further while it still can stop
            case RUNS -> now.rolling() && (Math.abs(from.beside(now.at())) > NEAR || now.run() < 1) && stops(from, now)
                    ? was.next(Phase.STOPS) : now.speed() > lifts || !now.rolling() && now.speed() > of.speeds().lands()
                            ? was.next(Phase.LIFTS) : was;
            case STOPS -> now.over() < STILL ? was.next(Phase.STANDS) : was;
            // an engine failed, it is long in getting higher, and held as if it rolled it would slip off to one side
            case LIFTS -> now.high() > from.high(from.beyond(now.at())) + LEFT || now.run() < 1 && !now.rolling() && was
                    .since() > AIRBORNE ? was.next(Phase.CLIMBS) : was;
            case CLIMBS -> now.high() > left(was).to().up() + TURNS ? was.next(Phase.GOES).along(path(was.route(), now))
                    : was;
            case GOES, SINKS -> along(was, now);
            case COMES_IN -> over(to, now) < DECIDES && over(to, now) > DECIDES / 2 && Math.abs(to.beside(now.at()))
                    > NEAR ? was.round() : over(to, now) < Math.max(3, -now.climbs() * new
                            Softly(now.speed()).from(FLARES)) ? was.next(Phase.FLARES) : was;
            case GLIDES -> now.over() < STILL ? was.next(Phase.STANDS) : now.powered() ? new Journey(was.route(), now) :
                    was;
            case FLARES -> now.rolling() ? was.next(Phase.ROLLS_OUT) : was;
            case ROLLS_OUT -> now.over() < STILL ? was.next(Phase.STANDS) : was;
            case STANDS -> was;
        };
    }

    /** Whether it can still be braked to a stand before the strip ends. */
    private boolean stops(final Airstrip.Way from, final Readings now) {
        return from.beyond(now.at()) + now.over() * now.over() / 2 / STOPPED < from.far();
    }

    /** To the end of the strip, unless it stands there. */
    private Journey taxies(final Journey was, final Readings now) {
        final Airstrip.Way from = was.route().from();
        if (was.path().isEmpty() && Math.abs(from.beside(now.at())) < NEARLY && Math.abs(from.beyond(now.at()) - IN)
                < 2 * NEARLY && Math.abs(Math.IEEEremainder(now.heading() - from.heading(), 2 * Math.PI)) < STRAIGHT) {
            return was.next(Phase.LINES_UP);
        }
        final Path path = was.path().orElseGet(() -> new Path(new Shortest(now.at(), now.heading(), from.at(IN), from
                .heading(), of.tight()).pieces(), 0)).come(now.at());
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
        final double out = fix(route) / Math.tan(to.use().glides()) - aims(to);
        // as fast as it will truly go up there, where the air is thin, and the wind behind it
        final double fast = route.speed() / Math.sqrt(Math.min(now.thin(), new Weather().thick(route.high())
                / new Weather().thick(0))) + now.wind().length();
        final double radius = fast * fast / (9.81 * Math.tan(LEANS * of.flown().banks()));
        final List<Piece> pieces = new ArrayList<>(new Shortest(now.at(), now.track(), to.at(-out), to.heading(),
                radius).pieces());
        if (now.run() == 1) {
            pieces.addAll(new Rounds(to.at(-out), to.heading(), radius).far(climbing(route, now, fast) + slows(route
                    .speed()) + sinking(route) - pieces.stream().mapToDouble(Piece::far).sum()));
        }
        pieces.add(new Piece(to.at(-out), to.heading(), out + to.far(), 0));
        return new Path(pieces, 0);
    }

    /** How far it goes on, coming to its height so fast. */
    private double climbing(final Route route, final Readings now, final double fast) {
        return Math.max(0, route.high() - now.high()) / (CLIMBS * of.flown().climbs()) * fast;
    }

    /** And coming down from there to where the way straight in begins. */
    private double sinking(final Route route) {
        return Math.max(0, route.high() - route.to().from().up() - fix(route)) / Math.tan(steeply());
    }

    /** How steeply it comes down on its way. */
    private double steeply() {
        return of.slippery() ? SHALLOW : SINKS;
    }

    /** How high it is to be on its way: as high as it is to go, but where it has to come down to the way in. */
    private double high(final Journey journey, final Readings now) {
        final double left = journey.path().orElseThrow().left(now.at());
        return Math.min(journey.route().high(), journey.route().to().from().up() + fix(journey.route())
                + Math.max(0, left - (of.slippery() ? slows(journey.route().speed()) : LEVELS)) * Math.tan(steeply()));
    }

    /** How fast it comes in. */
    private double in() {
        return (of.slippery() ? NEARER : NEARS) * of.speeds().lands();
    }

    /** How high over the strip the way straight in to it begins: higher where it is slippery, no higher than it goes.
     * */
    private double fix(final Route route) {
        final Airstrip.Way to = route.to();
        return of.slippery() ? Math.min(Math.max(FIX, STRAIGHT_IN * in() * Math.tan(to.use().glides())), Math.max(FIX,
                route.high() - to.from().up())) : FIX;
    }

    /** How far beyond its end it is aimed for. */
    private double aims(final Airstrip.Way to) {
        return of.slippery() ? Math.clamp(SHARE * to.far(), AIMS, FURTHER) : AIMS;
    }

    /** How high the slope it comes down is where it is. */
    private double slope(final Airstrip.Way to, final Readings now) {
        return to.high(aims(to)) + Math.max(0, aims(to) - to.beyond(now.at())) * Math.tan(to.use().glides());
    }

    private Held held(final Journey journey, final Readings now) {
        final Route route = journey.route();
        return switch (journey.phase()) {
            case TAXIES, LINES_UP, RUNS, LIFTS, STOPS, CLIMBS -> new Held(left(journey).heading(), route.high(),
                    of.speeds().climbs());
            case GOES, SINKS -> new Held(way(journey, now), high(journey, now), journey.path().orElseThrow().left(now
                    .at()) < slows(route.speed()) ? 1.15 * in() : route.speed());
            case GLIDES -> new Held(way(journey, now), now.high(), of.speeds().climbs());
            case COMES_IN, FLARES, ROLLS_OUT, STANDS -> new Held(route.to().heading(), slope(route.to(), now), in());
        };
    }

    /** How far before the way in it begins to go slower, as fast as it goes: no harder than the air alone slows it. */
    private double slows(final double fast) {
        final double to = 1.15 * in();
        return Math.max(SLOWS, (fast * fast - to * to) / 2 / SLOWED);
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
                    .tan(journey.route().to().use().glides()) + BACK * (held.high() - now.high()), autopilot.flaps(now
                            .speed()));
            case FLARES -> {
                final double far = over(journey.route().to(), now);
                final Softly softly = new Softly(now.speed());
                yield softly.pointed(autopilot.wanted(held, now, turns(journey.route().to(), now)).rising(softly.climbs(
                        far, slopes(journey, now), now.climbs()), 1), far, journey.route().to().heading());
            }
            // just off the ground it goes on up, and comes to its speed the slower; its flaps come in once it is high
            default -> autopilot.wanted(held, now, turns(left(journey), now)).atLeast(rises(now)).flapped(of.off() *
                    Math.clamp( 2 - 2 * over(left(journey), now) / TURNS, 0, 1));
        };
    }

    /** How fast it goes up at least, just off the ground: slower with less power than that takes, before it stalls. */
    private double rises(final Readings now) {
        return RISES * Math.clamp((now.speed() / of.stalls(of.off()) - 1) / (OFF - 1), 0, 1);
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
                    / COMES_UP), of.off(), 1);
            case RUNS -> new Rolling(level, turns, 1, of.off(), 0);
            case LIFTS -> new Rolling(Math.max(LIFTS, of.stands()), turns, 1, of.off(), 0);
            case ROLLS_OUT -> new Rolling(now.speed() > of.speeds().lands() ? level : of.stands(), turns, 0, 1, BRAKES
                    * Math.min(1, journey.since()));
            case STOPS -> new Rolling(level, turns, 0, 0, BRAKES);
            default -> new Rolling(of.stands(), 0, 0, 0, 1);
        };
    }
}
