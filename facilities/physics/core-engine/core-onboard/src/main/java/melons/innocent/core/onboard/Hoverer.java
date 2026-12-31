package melons.innocent.core.onboard;

import melons.innocent.core.flying.Asked;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.MovedBy;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Flown;

/**
 * What flies by itself whatever can stand in the air: it takes off, goes where it is sent over all that is in its way,
 * and comes down there on the nearest spot that will do. It asks how to go, as whoever has the keys does, and nothing
 * more.
 *
 * @param of    how the aircraft is flown
 * @param reach how far it reaches from its middle, in metres
 * @param sees  what it sees of the land
 */
public record Hoverer(Flown of, double reach, Lookout sees) {

    private static final double G = 9.81;
    /** So high over where it stood it goes on its way; and so high it comes in, over where it comes down. */
    private static final double OFF = 10;
    private static final double LOW = 12;
    /** Not that high after so long, in seconds, it is too heavy for air so thin, and is set down again. */
    private static final double GIVES_UP = 40;
    /** How steeply it comes in, and how quickly it slows down for that, in metres a second each second. */
    private static final double SLOPE = 0.13;
    private static final double SLOWS = 1;
    /** How far ahead it looks, in seconds as it goes, and in metres at the least; and how wide beside itself. */
    private static final double AHEAD = 26;
    private static final double LEAST = 150;
    private static final double WIDE = 8;
    /** How much of how fast it can climb it reckons with, and how long before it comes to anything it is to be up. */
    private static final double CLIMBS = 0.55;
    private static final double BEFORE = 4;
    /** So much too low it goes slower, and so much more, it stands still till it is up, in metres. */
    private static final double SHORT = 8;
    private static final double TOO_LOW = 35;
    /** How quickly it comes to a height, a second; how fast it comes down going slowly, and how slow that is. */
    private static final double RISES = 0.5;
    private static final double SINKS = 2.5;
    private static final double SLOWLY = 14;
    /** This near it no longer turns to where it goes; how quickly it does, a second, and how much it leans for it. */
    private static final double NEAR = 25;
    private static final double TURNS = 0.8;
    private static final double LEANS = 0.75;
    /** How quickly it comes to a spot near it, a second. */
    private static final double COMES = 0.35;
    private static final double GENTLY = 0.35;
    /** And how much further off its spot, and faster, it is still over it. */
    private static final double ROOM = 2;
    /** Hardly going, it asks for no more than so much more than that, which leaves time to find what the wind takes. */
    private static final double SLOW = 1.5;
    private static final double EASY = 1.6;
    /** Within this of its spot, and slower than this, it is over it. */
    private static final double OVER = 1.5;
    private static final double STILL = 0.7;
    /** What gas holds up is over it this near, of how far it reaches. */
    private static final double FLOATS = 0.09;
    /** How many spots it looks at each step, for one to come down on. */
    private static final int LOOKS = 4;
    /** On its battery it goes no further than this. */
    private static final double SOON = 300;

    /**
     * What it does at a moment.
     *
     * @param trip  how far the flight has come
     * @param asked how the aircraft is to go
     * @param lets  whether what is on its hook is let go
     */
    public record Does(Trip trip, Asked asked, boolean lets) {
    }

    /** What it does, the aircraft going as {@code now}, a step of {@code seconds}. */
    public Does done(final Trip was, final Flight now, final double seconds) {
        final Carries carries = new Carries(now);
        return carries.lets(was) ? new Does(was.leg() == Leg.GLIDES ? was : was.next(Leg.GOES).down(carries.beside()),
                new Asked(), true) : new Hoverer(of, reach, carries.on(sees)).flown(was, now, seconds);
    }

    private Does flown(final Trip was, final Flight now, final double seconds) {
        final Trip seen = looked(was, now);
        final Trip trip = come(seen, now).on(seconds);
        return new Does(trip, switch (trip.leg()) {
            case RISES -> new Asked(0, 0, 0.7, 0);
            case GOES, COMES, NEARS -> goes(trip, now);
            case CIRCLES -> circles(trip, now);
            case SETS -> sets(trip, now);
            case GLIDES -> floats(now) ? new Asked() : new Gliding(of).asked(now, over(now), way(trip, now));
            case STANDS -> new Asked();
        }, false);
    }

    /** Where it comes down, from where it is, level. */
    private Spot off(final Trip trip, final Flight now) {
        final Spot off = trip.to().minus(now.nought());
        return new Spot(off.across(), 0, off.along());
    }

    /** How high it is, and what hangs from it. */
    private double over(final Flight now) {
        return now.nought().up() - sees.tops(now.nought()) - new Carries(now).under();
    }

    private double fast(final Flight now) {
        final Spot goes = now.moves().goes();
        return Math.hypot(goes.across(), goes.along());
    }

    /** How far the flight has come. */
    private Trip come(final Trip was, final Flight now) {
        if (was.leg() != Leg.STANDS && was.leg() != Leg.GLIDES && (!now.craft().whole() || now.supply().steady() <= 0
                || now .craft().by() instanceof MovedBy.Speeds && !now.supply().runs(0))) {
            // with nothing to turn them, large rotors bring it down gliding; small ones have a battery, for a while
            return !(now.craft().by() instanceof MovedBy.Speeds) ? was.next(Leg.GLIDES) : step(off(was, now).length()
                    > SOON ? was.down(now.nought()) : was, now);
        }
        return step(was, now);
    }

    private Trip step(final Trip was, final Flight now) {
        final double far = off(was, now).length();
        return switch (was.leg()) {
            case RISES -> over(now) > OFF ? was.next(Leg.GOES) : was.since() > GIVES_UP ? was.next(Leg.SETS).down(now
                    .nought()) : was;
            case GOES -> far < SOON + slowing(now) ? was.next(Leg.COMES) : was;
            case COMES -> new Circles().begin(was, now, sees.tops(was.to())) ? was.next(Leg.CIRCLES) : came(was, now);
            case CIRCLES -> new Circles().end(was, now, sees.tops(was.to())) ? was.next(Leg.NEARS) : was;
            case NEARS -> came(was, now);
            case SETS, GLIDES -> now.stands() ? was.next(Leg.STANDS) : was;
            case STANDS -> was;
        };
    }

    private Trip came(final Trip was, final Flight now) {
        final double room = new Carries(now).under() > 0 ? ROOM : 1;
        return off(was, now).length() < (floats(now) ? FLOATS * reach : room * OVER) && fast(now) < room * STILL && was.clearing().found() ?
                was.next(Leg.SETS) : was;
    }

    /** How quickly it comes to a spot near it: with a load to be kept from swinging, or as heavy to stop as an airship, far more slowly. */
    private double comes(final Flight now) {
        return new Carries(now).under() > 0 || floats(now) ? COMES * GENTLY : COMES;
    }

    /** Whether gas holds it up. */
    private boolean floats(final Flight now) {
        return new Drifting(of).takes(now);
    }

    /** From how far it slows down, going so fast. */
    private double slowing(final Flight now) {
        return floats(now) ? new Drifting(of).slowing(fast(now)) : fast(now) * fast(now) / 2 / SLOWS;
    }

    /** One spot more of its way looked at, and one more of where it is to come down once that is near. */
    private Trip looked(final Trip was, final Flight now) {
        return switch (was.leg()) {
            case GOES, COMES, NEARS -> along(was, now);
            case CIRCLES -> round(was, now);
            case RISES, SETS, GLIDES, STANDS -> was;
        };
    }

    /** One spot more of its circles looked at. */
    private Trip round(final Trip was, final Flight now) {
        final double on = AHEAD * Circles.FAST * was.sweep().next() / (Sweep.MANY - 1);
        final Spot there = new Circles().ahead(was, now, on);
        final Spot out = there.minus(was.to());
        final Spot beside = new Spot(out.across(), 0, out.along()).unit().times(reach + WIDE);
        return was.seen(was.sweep().looked(tops(there, beside) + new Carries(now).under() + was.over() / 2 - CLIMBS *
                of.climbs() * Math.max(0, on / Circles.FAST - BEFORE)));
    }

    /** The highest there is about {@code there}, so far to each side of it. */
    private double tops(final Spot there, final Spot beside) {
        return Math.max(sees.tops(there), Math.max(sees.tops(there.plus(beside)), sees.tops(there.minus(beside))));
    }

    private Trip along(final Trip was, final Flight now) {
        final Spot off = off(was, now);
        final double far = off.length();
        final Spot way = far < 1 ? new Spot(0, 0, 1) : off.unit();
        final double most = Math.min(far, Math.max(LEAST, AHEAD * fast(now)));
        final double on = most * was.sweep().next() / (Sweep.MANY - 1);
        final Spot there = now.nought().plus(way.times(on));
        final Spot beside = new Spot(way.along(), 0, -way.across()).times(reach + WIDE);
        final double left = Math.max(0, on / Math.max(SLOWLY, fast(now)) - BEFORE);
        final Trip seen = was.seen(was.sweep().looked(tops(there, beside) + new Carries(now).under() +
                Math.min(was.over(), LOW + SLOPE * (far - on)) - CLIMBS * of.climbs() * left));
        return seen.found(was.clearing().looked(sees, reach, LOOKS));
    }

    /** Which way it is to go, to the right of the way along. */
    private double way(final Trip trip, final Flight now) {
        final Spot off = off(trip, now);
        return Math.atan2(off.across(), off.along());
    }

    private Asked goes(final Trip trip, final Flight now) {
        final double far = off(trip, now).length();
        final double lacks = trip.sweep().high() - now.nought().up();
        final double fast = Math.min(Math.min(trip.speed(), comes(now) * far), most(now, far)) *
                Math.clamp(1 - (lacks - SHORT) / TOO_LOW, 0, 1);
        final double sinks = fast(now) < SLOWLY ? Math.min(SINKS, of.sinks()) : of.sinks();
        final double climbs = Math.clamp(RISES * lacks, -sinks, of.climbs());
        return towards(trip, now, fast, climbs);
    }

    /** How fast it may go so far from where it stops. */
    private double most(final Flight now, final double far) {
        return floats(now) ? new Drifting(of).most(far) : Math.sqrt(2 * SLOWS * far);
    }

    private Asked circles(final Trip trip, final Flight now) {
        final Spot ahead = now.ahead();
        final double off = Math.IEEEremainder(new Circles().way(trip, now) - Math.atan2(ahead.across(), ahead.along()),
                2 * Math.PI);
        final double most = Math.min(of.turns(), G * Math.tan(LEANS * of.banks()) / Math.max(1, fast(now)));
        final double climbs = Math.clamp(RISES * (trip.sweep().high() - now.nought().up()), -of.sinks(), of.climbs());
        return new Asked(share(Circles.FAST, of.ahead()), 0, share(climbs, climbs > 0 ? of.climbs() : of.sinks()),
                share(TURNS * off, most));
    }

    private Asked sets(final Trip trip, final Flight now) {
        final double far = off(trip, now).length();
        return towards(trip, now, far < OVER / 3 ? 0 : comes(now) * far, -Math.min(Math.min(SINKS, of.sinks()), 0.8 +
                0.12 * Math.max(0, over(now))));
    }

    /** To go to its spot so {@code fast}, pointing there if that is not near, and to climb so. */
    private Asked towards(final Trip trip, final Flight now, final double fast, final double climbs) {
        if (floats(now)) {
            final Spot off = off(trip, now);
            return new Drifting(of).asked(now, off.times(fast / Math.max(1, off.length())), climbs);
        }
        final boolean near = off(trip, now).length() < NEAR;
        final Spot ahead = now.ahead();
        final double off = Math.IEEEremainder(way(trip, now) - Math.atan2(ahead.across(), ahead.along()), 2 * Math.PI);
        final double most = Math.min(of.turns(), G * Math.tan(LEANS * of.banks()) / Math.max(1, fast(now)));
        // turned well away from it, it first comes round
        final double goes = near ? fast : fast * Math.max(0, Math.cos(off));
        final double eased = near && fast(now) < SLOW ? Math.min(goes, fast(now) + EASY) : goes;
        final double on = eased * Math.cos(off);
        final double aside = near ? eased * Math.sin(off) : 0;
        return new Asked(share(on, on > 0 ? of.ahead() : of.back()), share(aside, of.aside()), share(climbs, climbs > 0
                ? of.climbs() : of.sinks()), near ? 0 : share(TURNS * off, most));
    }

    private double share(final double of, final double most) {
        return Math.clamp(of / most, -1, 1);
    }
}
