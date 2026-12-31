package melons.innocent.demos.roads.ride;

import java.util.Locale;

import com.example.fxsuite.vulkan.bench.play.Step;
import melons.innocent.core.flying.Asked;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Slung;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.onboard.Hoverer;
import melons.innocent.core.onboard.Leg;
import melons.innocent.core.onboard.Lookout;
import melons.innocent.core.onboard.Trip;

/**
 * An aircraft that stands in the air flying by itself.
 *
 * @param trip its flight
 * @param asks how it is to go for that
 * @param lets whether it lets go what is on its hook
 */
record Hop(Trip trip, Asked asks, boolean lets) {

    /** What a step holds where it is chosen how far it is sent, its number after it. */
    static final String FAR = "HOP-";
    /** How far each is, in metres; and the one after them is back to where it began. */
    private static final int FIRST = 1_000;
    private static final int SECOND = 3_000;
    private static final int THIRD = 10_000;
    /** The number of the way back; those after it are the ways that strips are landed. */
    static final int BACK = 3;
    private static final double KMH = 3.6;
    /** How high over what is in its way it goes, unless that is set, in metres, and how fast, of its most. */
    private static final double HIGH = 60;
    private static final double FAST = 0.8;
    /** With something on its hook no faster than this, in metres a second. */
    private static final double SLUNG = 35;

    /** One sent as {@code step} says, going as {@code now}: to a strip, back to where it was {@code begun}, or on. */
    Hop(final Step step, final Flight now, final Spot begun, final Strips strips) {
        this(new Trip(new Sent(step).to(now, begun, strips), new Settings(step.held()).high(HIGH), Math.min(now.craft()
                .flown().ahead(), new Settings(step.held()).speed(now.slung().filter(Slung::on).isPresent()
                        ? Math.min(SLUNG, FAST * now.craft().flown().ahead()) : FAST * now.craft().flown().ahead()))),
                new Asked(), false);
    }

    /** Where a step says. */
    private record Sent(Step step) {

        Spot to(final Flight now, final Spot begun, final Strips strips) {
            final Settings asked = new Settings(step.held());
            if (asked.to() >= 0 && asked.to() < strips.landed().size()) {
                return strips.stands(strips.landed().get(asked.to()));
            }
            final int far = step.held().stream().filter(one -> one.startsWith(FAR)).mapToInt(one -> Integer.parseInt(
                    one.substring(FAR.length()))).findFirst().orElse(0);
            final double way = asked.way(Math.atan2(now.ahead().across(), now.ahead().along()));
            final double off = far == 0 ? FIRST : far == 1 ? SECOND : THIRD;
            if (far > BACK && far - BACK <= strips.landed().size()) {
                return strips.stands(strips.landed().get(far - BACK - 1));
            }
            return far > 2 ? begun : now.nought().plus(new Spot(off * Math.sin(way), 0, off * Math.cos(way)));
        }
    }

    /** It told once more that it is to fly by itself: it comes down where it is. */
    Hop down(final Flight now) {
        return new Hop(trip.down(now.nought()), asks, false);
    }

    /** On its way as before, but so high and so fast as {@code other} goes. */
    Hop eased(final Hop other) {
        return new Hop(new Trip(trip.to(), other.trip.over(), other.trip.speed(), trip.leg(), trip.since(),
                trip.sweep(), trip.clearing()), asks, lets);
    }

    boolean over() {
        return trip.leg() == Leg.STANDS;
    }

    Hop stepped(final Flight now, final Lookout sees, final double seconds) {
        final Hoverer.Does does = new Hoverer(now.craft().flown(), now.craft().reach(), sees).done(trip, now, seconds);
        return new Hop(does.trip(), does.asked(), does.lets());
    }

    /** What it does, in words, going as {@code now}. */
    String said(final Flight now) {
        final Spot off = trip.to().minus(now.nought());
        final double far = Math.hypot(off.across(), off.along());
        return "By itself: " + trip.leg().said() + (over() || trip.leg() == Leg.SETS ? "" : far < FIRST ? String.format(
                Locale.ROOT, ", %.0f m to go", far) : String.format(Locale.ROOT, ", %.1f km to go", far / FIRST))
                + String.format(Locale.ROOT, ", at %.0f km/h at the most", trip.speed() * KMH);
    }
}
