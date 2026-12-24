package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * How a water pump on an engine's front is made, in the belt's own frame, in centimetres.
 *
 * @param back  how far ahead the back of its foot is
 * @param foot  and its face
 * @param ahead and its case's, that its pulley's shaft goes into
 * @param neck  how far round its necks are
 * @param out   the line of the neck the water leaves by for the radiator, from inside its case
 * @param in    and of the one it comes back by
 * @param bent  how round those bend
 * @param feet  where else its foot reaches to
 * @param legs  where legs go back from that to the engine's front, and how far ahead that is there
 */
record PumpSize(double back, double foot, double ahead, double neck, List<Vec3> out, List<Vec3> in, double bent,
                List<Spot> feet, List<Held.Bolt> legs) {

    /** The light pickup's, on the timing cover, its necks for hoses of an inch and a half; every size chosen. */
    PumpSize() {
        this(3.25, 4.25, 6.3, 1.905,
                List.of(new Vec3(0, 23, 5.2), new Vec3(0, 27.9, 5.2), new Vec3(0, 27.9, 14)),
                List.of(new Vec3(-4.2, 21, 5.2), new Vec3(-11.5, 26, 5.2), new Vec3(-11.5, 26, 14)), 2.3,
                List.of(new Spot(-12.5, 21)), List.of());
    }

    /**
     * The heavy one's: ahead of the timing cover's dome over the camshaft, on four legs from the block's front. Its
     * necks are for hoses of an inch and three quarters, as its radiator's are listed; they point out to either side,
     * there being a fan ahead. Where they are is chosen, and the rest.
     */
    PumpSize heavy() {
        final List<Held.Bolt> legs = List.of(new Held.Bolt(new Spot(10.5, 19), 0),
                new Held.Bolt(new Spot(-10.5, 19), 0), new Held.Bolt(new Spot(10.5, 12), 0),
                new Held.Bolt(new Spot(-10.5, 12), 0));
        return new PumpSize(6.6, 7.6, 12.2, 2.22,
                List.of(new Vec3(-2, 22, 10.1), new Vec3(-10, 27.5, 10.1), new Vec3(-23, 31.5, 10.1)),
                List.of(new Vec3(2, 22, 10.1), new Vec3(10, 27.5, 10.1), new Vec3(23, 31.5, 10.1)), 8,
                legs.stream().map(Held.Bolt::at).toList(), legs);
    }
}
