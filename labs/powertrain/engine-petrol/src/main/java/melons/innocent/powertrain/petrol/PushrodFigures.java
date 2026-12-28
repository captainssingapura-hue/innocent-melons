package melons.innocent.powertrain.petrol;

import java.util.List;

/**
 * What a pushrod engine's figures are besides its cylinders' ({@link EngineFigures}), in centimetres: its one camshaft
 * low in its block, over the crank, and what carries each lobe's lift up to a valve: a lifter on a roller, a pushrod,
 * a rocker; two valves to a cylinder, side by side along the bank, all leaning one way, in a wedge of a chamber.
 *
 * @param camshaft    how high the camshaft's axis stands over the crank's
 * @param journals    how big round what turns in it is
 * @param valves      its valves
 * @param lifter      how far round a lifter is
 * @param chamber     how much a chamber in the head holds, in cubic centimetres
 * @param compression how many times smaller a cylinder's charge is pressed
 * @param order       its cylinders in the order they fire, the first bank's numbered first, front to back
 */
public record PushrodFigures(double camshaft, Journals journals, Valves valves, double lifter, double chamber,
                             double compression, List<Integer> order) {

    /**
     * How far round its journals and pins are.
     *
     * @param main     the crank's main journals
     * @param pin      the crank's pins
     * @param gudgeon  the pistons' pins
     * @param camshaft the camshaft's journals, bigger round than its lobes, so it slides in from the front
     */
    public record Journals(double main, double pin, double gudgeon, double camshaft) {
    }

    /**
     * Its valves.
     *
     * @param inlet       how far across an inlet valve's head is
     * @param exhaust     how far across an exhaust valve's
     * @param inletLift   how far an inlet valve is lifted at the most
     * @param exhaustLift how far an exhaust valve
     * @param angle       how far they lean from the bore, in degrees, their tips toward the V
     * @param rocker      how many times as far a rocker moves its valve as its pushrod moves it
     */
    public record Valves(double inlet, double exhaust, double inletLift, double exhaustLift, double angle,
                         double rocker) {
    }

    public PushrodFigures {
        order = List.copyOf(order);
        if (camshaft <= journals.camshaft() + journals.main() || valves.rocker() < 1 || compression <= 1) {
            throw new IllegalArgumentException("a camshaft clear of the crank, and rockers and a compression over one");
        }
    }

    /** How far across an inlet's or an exhaust's valve's head is. */
    double valve(final boolean inlet) {
        return inlet ? valves.inlet() : valves.exhaust();
    }

    /** How far an inlet's or an exhaust's valve is lifted at the most. */
    double most(final boolean inlet) {
        return inlet ? valves.inletLift() : valves.exhaustLift();
    }

    /**
     * How much the dish in a piston's crown holds, in cubic centimetres, a cylinder sweeping {@code swept}: what its
     * charge is pressed into, less the chamber.
     */
    double dish(final double swept) {
        return Math.max(0, swept / (compression - 1) - chamber);
    }
}
