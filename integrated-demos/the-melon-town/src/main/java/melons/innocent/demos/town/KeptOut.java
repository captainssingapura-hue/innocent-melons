package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.flight.Barred;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;

/**
 * A figure on its jets kept out of the town's sub-worlds: a step is taken one way at a time, across, then up, then
 * along, and each way is taken only if there is then room for the figure's box. Whether there is room is asked of
 * the town's index, which answers by the pair of kinds: of a block of flats by its own walls, floors and columns,
 * so the figure goes through any opening it fits and stops against a wall and slides along it; of the elevated
 * road by its plain metre blocks. One with no room where it already is goes where it will, so that it can come out.
 * Streets keep nothing out.
 *
 * @param indexed the town in the index
 */
record KeptOut(Indexed indexed) implements Barred {

    @Override
    public Vec3 allowed(final Vec3 from, final Vec3 to) {
        if (!free(from)) {
            return to;
        }
        Vec3 at = from;
        final Vec3 across = new Vec3(to.x(), at.y(), at.z());
        at = free(across) ? across : at;
        final Vec3 up = new Vec3(at.x(), to.y(), at.z());
        at = free(up) ? up : at;
        final Vec3 along = new Vec3(at.x(), at.y(), to.z());
        return free(along) ? along : at;
    }

    private boolean free(final Vec3 feet) {
        return indexed.barring(indexed.figure(new Spot(feet.x(), feet.y(), feet.z()))).isEmpty();
    }
}
