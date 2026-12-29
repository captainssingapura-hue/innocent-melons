package melons.innocent.core.offroad;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Springs;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * A vehicle's sheet read as this engine goes by it. What a sheet does not say is reckoned from what it does: how heavy
 * it is to turn, from the box round it; how heavy a wheel is, from how large it is.
 *
 * @param sheet the sheet
 * @param on    its wheels
 * @param power what drives it
 */
public record FromSheet(Sheet sheet, Carried.OnWheels on, Power power) {

    private static final double G = 9.81;
    /** How heavy a wheel is with what goes up and down with it, for each square metre of its radius squared. */
    private static final double WHEEL = 220;
    /** How far in from its wheels a beam's springs are, as a share of its track, squared: how stiff it is to tilt. */
    private static final double INBOARD = 0.4;
    /** How much of a box's weight is far out from its middle line, as a vehicle's is not quite. */
    private static final double ROUND_ITS_LENGTH = 0.85;
    /** How hard a handbrake holds, as a share of the weight. */
    private static final double HANDBRAKE = 0.6;
    private static final double CM = 100;

    /** Refused, of what is not on wheels, or has nothing to drive it. */
    public FromSheet(final Sheet sheet) {
        if (!(sheet.carried() instanceof Carried.OnWheels on)) {
            throw new IllegalArgumentException("it is not on wheels");
        }
        this(sheet, on, sheet.power().orElseThrow(() -> new IllegalArgumentException("nothing drives it")));
    }

    /** What the engine goes by of it. */
    public Build build() {
        final Spot middle = new Spot(shared(axle -> axle.across().stream().mapToDouble(at -> at).average()
                .orElse(0)), sheet.weight().high(), -shared(Axle::behind));
        final Spot least = sheet.least().minus(middle);
        final Spot most = sheet.most().minus(middle);
        return new Build(sheet.weight().mass(), middle, turning(most.minus(least)), corners(middle),
                fills(middle), new Feelers(sheet.blocks(), middle).spots(), on.handling().grip(), power, on.joined(),
                Math.max(least.length(), most.length()), on.leaning());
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
        return axle == 0 ? on.front() : (1 - on.front()) * large(axles.get(axle)) / axles.stream().skip(1).mapToDouble(
                this::large).sum();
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

    private Spot turning(final Spot size) {
        final double twelfth = sheet.weight().mass() / 12;
        final double wide = size.across() * size.across();
        final double high = size.up() * size.up();
        final double along = size.along() * size.along();
        return new Spot(twelfth * (high + along), twelfth * (wide + along), ROUND_ITS_LENGTH * twelfth * (wide
                + high));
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
        final boolean front = number == 0;
        final double usual = sheet.weight().mass() * G * carries(number) / wheels;
        final Springs springs = axle.springs();
        final double rate = springs.rate() * each;
        final double bias = on.handling().bias();
        final double brakes = front ? bias : (1 - bias) / (on.axles().size() - 1);
        final double weight = sheet.weight().mass() * radius / wheels;
        final double track = axle.track();
        return new Corner(new Spot(axle.across().get(wheel), radius, -axle.behind()).minus(middle), radius, axle.tyre()
                .width(), WHEEL * radius * radius, usual, rate, springs.hung() == Springs.Hung.APART ? 1 : INBOARD,
                track > 0 ? springs.bar() / (track * track) * each : 0, 2 * on.handling().damped() * Math.sqrt(rate
                        * usual / G), springs.up(), springs.down(), axle.lock(), axle.driven(), brakes * on.handling()
                                .stops() * weight, front ? 0 : HANDBRAKE * G * weight / (on.axles().size() - 1),
                first + wheels - 1 - wheel, springs.hung() == Springs.Hung.ROCKING && wheels > 1,
                on.leaning().isPresent());
    }
}
