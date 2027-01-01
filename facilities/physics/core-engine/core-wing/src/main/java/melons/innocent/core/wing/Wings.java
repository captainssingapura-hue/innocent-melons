package melons.innocent.core.wing;

import java.util.ArrayList;
import java.util.List;

import melons.innocent.core.motion.Spot;

/**
 * All the strips of an aircraft's wings, tail and fins together. What the ones ahead push down, those behind them fly
 * in.
 *
 * @param strips them
 */
public record Wings(List<Strip> strips) {

    /** Of how much the ones ahead turn the air down where they are, how much more it is turned down at the tail. */
    private static final double BEHIND = 1.7;

    /** What faces up so far is of a wing, and not of a fin. */
    private static final double LIES = 0.7;

    public Wings {
        strips = List.copyOf(strips);
    }

    /**
     * What the air does to them all, in the aircraft's own ways, about its middle of mass.
     *
     * @param pushed how hard they are pushed, in newtons
     * @param turned and turned, in newton metres
     * @param lifts  how hard those that are not behind another lift, as a share of a plate's push: when they stall, it
     *               falls
     */
    public record Does(Spot pushed, Spot turned, double lifts) {
    }

    /** What the air does to them, {@code flow} being how they go through it, the surfaces turned by {@code levers}. */
    public Does does(final Flow flow, final Levers levers) {
        final List<Strip> first = strips.stream().filter(strip -> !strip.behind()).toList();
        final List<Strip> then = strips.stream().filter(Strip::behind).toList();
        final Sum ahead = new Sum(flow, levers);
        first.forEach(strip -> ahead.with(strip, flow.at(strip)));
        // the air comes down at the tail, as if that went up through it
        final double down = BEHIND * ahead.lifts() * ends(first) * flow.near() * Math.max(0, flow.goes().along());
        final Sum all = new Sum(flow, levers, ahead);
        then.forEach(strip -> all.with(strip, flow.at(strip).plus(new Spot(0, down, 0))));
        return new Does(all.pushed, all.turned, ahead.lifts());
    }

    /** How near the first strip of its wings to stall is to that: one, it does. */
    public double nears(final Flow flow, final Levers levers) {
        return strips.stream().filter(strip -> !strip.behind() && strip.faces().up() > LIES).mapToDouble(strip -> strip
                .nears(flow.at(strip), levers)).max().orElse(0);
    }

    private double ends(final List<Strip> some) {
        return some.stream().mapToDouble(Strip::ends).max().orElse(0);
    }

    /** How hard each control all the way over turns the aircraft about its ways, for each newton a square metre. */
    public Spot gives() {
        return new Spot(gives(Hinged.By.PITCH, true).across(), gives(Hinged.By.YAW, true).up(), gives(Hinged.By.ROLL,
                false).along());
    }

    private Spot gives(final Hinged.By by, final boolean alike) {
        final List<Spot> each = new ArrayList<>();
        strips.stream().filter(strip -> strip.hinged().by() == by).forEach(strip -> each.add(alike ? strip.gives()
                : sized(strip.gives())));
        return sized(each.stream().reduce(new Spot(0, 0, 0), Spot::plus));
    }

    private Spot sized(final Spot way) {
        return new Spot(Math.abs(way.across()), Math.abs(way.up()), Math.abs(way.along()));
    }

    /** How much harder those that are not behind another lift for each radian it comes steeper at them, for each newton
     * a square metre of the air's push. */
    public double steeper() {
        return strips.stream().filter(strip -> !strip.behind()).mapToDouble(strip -> strip.steeper() * Math.abs(strip
                .faces().up())).sum();
    }

    /** Whether they have what spoils their lift. */
    public boolean spoiled() {
        return strips.stream().anyMatch(Strip::spoiled);
    }

    /** How hard they hold it back from turning about each of its ways, for each radian a metre gone. */
    public Spot damps() {
        return strips.stream().map(Strip::damps).reduce(new Spot(0, 0, 0), Spot::plus);
    }

    /** All of it put together, strip after strip. */
    private static final class Sum {
        private final Flow flow;
        private final double sound;
        private final Levers levers;
        private Spot pushed = new Spot(0, 0, 0);
        private Spot turned = new Spot(0, 0, 0);
        private double lifted;
        private double area;

        private Sum(final Flow flow, final Levers levers) {
            this.flow = flow;
            this.sound = flow.sound();
            this.levers = levers;
        }

        /** Going on from {@code other}. */
        private Sum(final Flow flow, final Levers levers, final Sum other) {
            this(flow, levers);
            this.pushed = other.pushed;
            this.turned = other.turned;
        }

        private void with(final Strip strip, final Spot goes) {
            final Strip.Does does = strip.does(goes, flow, sound, levers);
            pushed = pushed.plus(does.pushed());
            turned = turned.plus(does.turned()).plus(strip.at().cross(does.pushed()));
            lifted += does.lifts() * strip.area();
            area += strip.area();
        }

        private double lifts() {
            return area > 0 ? lifted / area : 0;
        }
    }
}
