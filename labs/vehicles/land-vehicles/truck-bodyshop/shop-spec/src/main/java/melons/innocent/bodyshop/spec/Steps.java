package melons.innocent.bodyshop.spec;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.bodyshop.existences.StepParts;
import melons.innocent.frame.spec.Thicknesses;
import melons.innocent.frame.truck.spec.StepMounts;
import melons.innocent.frame.truck.spec.TruckFrame;

import java.util.List;

/**
 * What a truck is climbed into by, said as figures, the right one, in the truck's own frame, in centimetres: two treads
 * under the door, outside what is beside the rail there, between two plates that hang from arms out over that. The law
 * asks a lowest step no more than 24 in over the ground, room on each for two rounds of 5 in, and that each bears 450
 * lb. They divide the way up to the floor in three as even as may be; as deep as is left between the box the exhaust is
 * cleaned in and the widest a truck may be; the rest is chosen.
 *
 * @param frame the frame they are on
 * @param ups   how high the treads are, the lower first
 * @param tread a tread
 * @param arm   an arm
 * @param thick how thick each kind of its parts is
 */
public record Steps(TruckFrame frame, List<Double> ups, Tread tread, Arm arm, Thicknesses thick) {

    /**
     * A tread.
     *
     * @param in    how far out its inner edge is
     * @param out   and its outer
     * @param high  how high it is
     * @param slot  how long the slots through it are, along, and how wide
     * @param rows  how many of them across
     * @param apart how far one is from the next along
     */
    public record Tread(double in, double out, double high, Place slot, int rows, double apart) {
    }

    /**
     * An arm, a square pipe, on a plate on the rail's web.
     *
     * @param top   how high its top is
     * @param high  how high it is
     * @param wide  how wide
     * @param foot  how far down its plate reaches from its top
     * @param broad how wide that is
     * @param low   how low the plate at its end reaches
     */
    public record Arm(double top, double high, double wide, double foot, double broad, double low) {
    }

    public Steps {
        ups = List.copyOf(ups);
    }

    /** Those on {@code frame}. */
    public Steps(final TruckFrame frame) {
        this(frame, List.of(43.0, 85.0), new Tread(115.7, 128.9, 4.5, new Place(1.6, 0, 5), 4, 8),
                new Arm(105.5, 5, 5, 27, 10, 37), new Thicknesses(0.4).with(new StepParts.StepHanger(), 0.6));
    }

    /** What they are held by on the rail. */
    public StepMounts mounts() {
        return new StepMounts();
    }

    /** The same, {@code part} {@code centimetres} thick. */
    public Steps thickened(final Leaf<?> part, final double centimetres) {
        return new Steps(frame, ups, tread, arm, thick.with(part, centimetres));
    }
}
