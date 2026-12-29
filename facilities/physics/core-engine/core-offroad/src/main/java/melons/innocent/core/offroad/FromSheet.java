package melons.innocent.core.offroad;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Dampers;
import melons.innocent.core.vehicles.Hitch;
import melons.innocent.core.vehicles.Lump;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Springs;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.ToDoubleFunction;
import java.util.stream.IntStream;

/**
 * A vehicle's sheet read as this engine goes by it. What a sheet does not say is reckoned from what it does: how heavy
 * it is to turn, from the box round it; how heavy a wheel is, from how large it is.
 *
 * @param sheet the sheet
 * @param on    its wheels
 * @param power what drives it; of what is drawn, nothing, and the air it pushes besides
 * @param bears how hard what it draws bears on it, in newtons, there where it draws it
 */
public record FromSheet(Sheet sheet, Carried.OnWheels on, Power power, double bears) {

    private static final double G = 9.81;
    /** How heavy a wheel is with what goes up and down with it, for each square metre of its radius squared. */
    private static final double WHEEL = 220;
    /** How far in from its wheels a beam's springs are, as a share of its track, squared: how stiff it is to tilt. */
    private static final double INBOARD = 0.4;
    /** How heavy a beam is between its wheels, for each kilogram of them: with what turns them in it, and without. */
    private static final double TURNED_IN = 1;
    private static final double BARE = 0.5;
    /** How much of a box's weight is far out from its middle line, as a vehicle's is not quite. */
    private static final double ROUND_ITS_LENGTH = 0.85;
    /** How hard a handbrake holds, as a share of the weight. */
    private static final double HANDBRAKE = 0.6;
    private static final double CM = 100;
    /** How much further askew a tyre goes that carries more for its width: as that to this power. */
    private static final double DRIFTS = 0.5;

    /** How much more air what is drawn pushes, close behind what draws it, in square metres. */
    private static final double BEHIND = 2;

    /** Refused, of what is not on wheels, or has nothing to drive it and nothing to be drawn by. */
    public FromSheet(final Sheet sheet) {
        if (!(sheet.carried() instanceof Carried.OnWheels on)) {
            throw new IllegalArgumentException("it is not on wheels");
        }
        this(sheet, on, sheet.power().orElseGet(() -> {
            if (on.hitches().stream().allMatch(Hitch::draws)) {
                throw new IllegalArgumentException("nothing drives it");
            }
            return new Power(0, 0, BEHIND, 0);
        }), 0);
    }

    /** The same with what it draws bearing on it by so many newtons: on springs and brakes that are set for that. */
    public FromSheet bearing(final double newtons) {
        return new FromSheet(sheet, on, power, newtons);
    }

    /** How hard it bears on what draws it, in newtons; not at all, where nothing does. */
    double borne() {
        return drawn() ? on.front() * sheet.weight().mass() * G : 0;
    }

    /** Whether it is drawn, and has its front held up for it. */
    private boolean drawn() {
        return sheet.power().isEmpty();
    }

    /** Where it draws what is behind it, or, as {@code draws} says, is drawn. */
    Optional<Hitch> hitch(final boolean draws) {
        return on.hitches().stream().filter(one -> one.draws() == draws).findFirst();
    }

    /** What the engine goes by of it. */
    public Build build() {
        final Spot middle = new Spot(shared(axle -> axle.across().stream().mapToDouble(at -> at).average()
                .orElse(0)), sheet.weight().high(), -shared(Axle::behind));
        final Spot least = sheet.least().minus(middle);
        final Spot most = sheet.most().minus(middle);
        return new Build(sheet.weight().mass(), middle, turning(most.minus(least), middle), corners(middle),
                fills(middle), new Feelers(sheet.blocks(), middle).spots(), on.handling().grip(), power, on.joined(),
                Math.max(least.length(), most.length()), on.leaning(), on.handling().steadied(), on.rotary());
    }

    private melons.innocent.core.collision.Body fills(final Spot middle) {
        final Spot from = middle.times(CM);
        return new melons.innocent.core.collision.Body(sheet.blocks().stream().map(Block::bounds).map(box -> new Bounds(
                box.least().minus(from), box.most().minus(from))).toList());
    }

    /**
     * How much of its weight each axle carries: the front one as the sheet says; of the rest the others share as large
     * as their tyres are, so that a sidecar's wheel has less than the motorcycle's own.
     */
    private double carries(final int axle) {
        final List<Axle> axles = on.axles();
        if (drawn()) {
            return (1 - on.front()) * large(axles.get(axle)) / axles.stream().mapToDouble(this::large).sum();
        }
        return axle == 0 ? on.front() : (1 - on.front()) * large(axles.get(axle)) / axles.stream().skip(1).mapToDouble(
                this::large).sum();
    }

    /** How hard what it draws bears on one of its axles, in newtons: over its back ones, on those and little ahead. */
    private double bears(final int axle) {
        if (bears == 0) {
            return 0;
        }
        final double back = shared(Axle::behind) / (1 - on.front());
        final double behind = bears * hitch(true).orElseThrow().behind() / back;
        return axle == 0 ? bears - behind : behind * carries(axle) / (1 - on.front());
    }

    /** How hard one of its axles is pressed on, standing, in newtons. */
    private double presses(final int axle) {
        return sheet.weight().mass() * G * carries(axle) + bears(axle);
    }

    /** What share of its braking an axle does: of what is drawn, what it carries. */
    private double brakes(final int axle) {
        final double bias = on.handling().bias();
        return drawn() ? carries(axle) : axle == 0 ? bias : (1 - bias) / (on.axles().size() - 1);
    }

    /** And of its handbrake's holding: all but its front one. */
    private double holds(final int axle) {
        return drawn() ? carries(axle) : axle == 0 ? 0 : 1.0 / (on.axles().size() - 1);
    }

    private double large(final Axle axle) {
        return axle.tyre().radius() * axle.tyre().width() * axle.across().size();
    }

    /** Where its middle of mass is, for its axles to share its weight as they do, by where each of them {@code is}. */
    private double shared(final ToDoubleFunction<Axle> is) {
        double all = 0;
        for (int axle = 0; axle < on.axles().size(); axle++) {
            all += carries(axle) * is.applyAsDouble(on.axles().get(axle));
        }
        return all;
    }

    /**
     * How heavy it is to turn about its middle: what is heavy in it where that is, and the rest spread through the box
     * round it, so placed that the middle of all is where it is said to be.
     */
    private Spot turning(final Spot size, final Spot middle) {
        double rest = sheet.weight().mass();
        Spot pulls = new Spot(0, 0, 0);
        Spot all = new Spot(0, 0, 0);
        for (final Lump lump : sheet.weight().lumps()) {
            final Spot from = lump.at().minus(middle);
            rest -= lump.mass();
            pulls = pulls.plus(from.times(lump.mass()));
            all = all.plus(about(from).times(lump.mass()));
        }
        final double twelfth = rest / 12;
        final Spot spread = about(size).times(twelfth);
        return all.plus(new Spot(spread.across(), spread.up(), ROUND_ITS_LENGTH * spread.along())).plus(about(pulls
                .times(1 / rest)).times(rest));
    }

    /** How far {@code from} is from each of the lines through nothing, squared. */
    private Spot about(final Spot from) {
        final double across = from.across() * from.across();
        final double up = from.up() * from.up();
        final double along = from.along() * from.along();
        return new Spot(up + along, across + along, across + up);
    }

    private List<Corner> corners(final Spot middle) {
        final List<Corner> all = new ArrayList<>();
        for (int axle = 0; axle < on.axles().size(); axle++) {
            final Axle its = on.axles().get(axle);
            final int first = all.size();
            for (int wheel = 0; wheel < its.across().size(); wheel++) {
                all.add(corner(axle, its, wheel, first, middle));
            }
        }
        return all;
    }

    private Corner corner(final int number, final Axle axle, final int wheel, final int first, final Spot middle) {
        final int wheels = axle.across().size();
        final double each = wheels > 1 ? 2.0 / wheels : 1;
        final double radius = axle.tyre().radius();
        final double usual = presses(number) / wheels;
        final Springs springs = axle.springs();
        final double rate = springs.rate() * each;
        final double weight = radius / wheels;
        final double brakes = brakes(number) * sheet.weight().mass() + Math.max(0, bears(number)) / G;
        final double track = axle.track();
        return new Corner(new Spot(axle.across().get(wheel), radius, -axle.behind()).minus(middle), radius, axle.tyre()
                .width(), WHEEL * radius * radius, usual, rate, springs.hung() == Springs.Hung.APART ? 1 : INBOARD,
                track > 0 ? springs.bar() / (track * track) * each : 0, damper(springs, rate, usual), springs.up(),
                                springs.down(), axle.lock(), axle.driven(), brakes * on.handling().stops() * weight,
                                        HANDBRAKE * G * holds(number) * sheet.weight().mass() * weight,
                first + wheels - 1 - wheel, springs.hung() == Springs.Hung.TOGETHER && wheels > 1 ? (axle.driven()
                        ? TURNED_IN : BARE) * WHEEL * radius * radius : 0, springs.hung() == Springs.Hung.ROCKING
                                && wheels > 1, on.leaning().isPresent(), Math.pow(pressed(number, axle) / pressed(),
                                        DRIFTS));
    }

    /** How much each tyre of {@code axle} carries for how wide it is, of all the vehicle's weight. */
    private double pressed(final int number, final Axle axle) {
        return presses(number) / axle.across().size() / axle.tyre().width();
    }

    /** The same of the vehicle's axles, one with another. */
    private double pressed() {
        return IntStream.range(0, on.axles().size()).mapToDouble(number -> pressed(number, on.axles().get(number)))
                .average().orElseThrow();
    }

    /** The dampers its springs say, or as all of it is damped; on a spring so stiff that carries so much. */
    private Damper damper(final Springs springs, final double rate, final double usual) {
        final double just = 2 * Math.sqrt(rate * usual / G);
        final Dampers its = springs.dampers().orElseGet(() -> new Dampers(on.handling().damped(), on.handling()
                .damped()));
        return new Damper(just * its.rising(), just * its.falling(), usual * its.rubs());
    }
}
