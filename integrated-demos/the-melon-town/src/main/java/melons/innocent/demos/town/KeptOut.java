package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.flight.Barred;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;

/**
 * A figure kept out of the town's blocks of flats, roughly, to a metre: a step is taken one way at a time, across,
 * then up, then along, and each way is taken only if the figure's box then meets no block of flats by its metre
 * blocks. So it stops against a wall and slides along it. One already within a block of flats goes where it will,
 * so that it can come out. The elevated road, its ramps, deck and piers, keeps it out as the flats do; streets,
 * which lie within the lowest metre, keep nothing out.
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
        return indexed.flats(indexed.figure(new Spot(feet.x(), feet.y(), feet.z()))).isEmpty();
    }
}
