package melons.innocent.core.vehicles;

import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * What a vehicle on wheels can go over without its body meeting it, worked out from where its boxes and its tyres
 * are and never said beside them: in metres and radians.
 *
 * @param sheet the vehicle's sheet
 * @param axles its axles
 */
public record Clearance(Sheet sheet, List<Axle> axles) {

    private static final double UPRIGHT = Math.PI / 2;

    /** How high the lowest of it is over level ground. */
    public double under() {
        return sheet.least().up();
    }

    /** The steepest slope it can go at from level ground and meet with its front tyres first. */
    public double front() {
        final Axle axle = axles.getFirst();
        return sheet.blocks().stream().mapToDouble(block -> met(block.most().along() + axle.behind(),
                block.least().up(), axle.tyre().radius())).min().orElse(UPRIGHT);
    }

    /** The steepest it can come down from onto level ground, or back at, its back tyres meeting it first. */
    public double back() {
        final Axle axle = axles.getLast();
        return sheet.blocks().stream().mapToDouble(block -> met(-block.least().along() - axle.behind(),
                block.least().up(), axle.tyre().radius())).min().orElse(UPRIGHT);
    }

    /**
     * How steep a slope meets a corner {@code out} beyond an axle and {@code up} just as it meets the tyre round it:
     * the line that touches the tyre from under it and goes through the corner.
     */
    private double met(final double out, final double up, final double radius) {
        final Spot from = new Spot(0, up - radius, out);
        final double far = from.length();
        if (out <= 0 || far <= radius) {
            return UPRIGHT;
        }
        return Math.min(UPRIGHT, Math.atan2(from.up(), out) + Math.asin(radius / far));
    }
}
