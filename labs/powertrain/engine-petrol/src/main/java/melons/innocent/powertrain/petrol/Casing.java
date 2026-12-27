package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Spot;

import java.util.List;

/**
 * How a block's casing is cast, in section, where its kinds differ: in line or in a V, its banks standing over the
 * crank ({@link UprightCase}); a boxer's, its banks lying flat out of a crankcase ({@link BoxerCase}); a twin's, a
 * crankcase its cylinders' barrels are bolted on ({@link TwinCase}). Its section is drawn across and up, round to
 * the left, starting along its open bottom.
 */
interface Casing {

    /** Its section, the same all along. */
    List<Spot> section();

    /** A bulkhead between cylinders, of the whole {@code section} or less. */
    List<Spot> between(List<Spot> section);

    /** Where the engine's mount is on side {@code side}. */
    Vec3 mount(int side);

    /**
     * A hole through one of its walls.
     *
     * @param at    where its middle is, in the block's frame
     * @param round how far round it is
     */
    record Hole(Vec3 at, double round) {
    }

    /** What goes through bank {@code bank}'s deck beside its bores: nothing, but a pushrod engine's pushrods. */
    default List<Hole> passages(final int bank) {
        return List.of();
    }

    /** What every bulkhead carries besides the crank, in a bearing: nothing, but a pushrod engine's camshaft. */
    default List<Hole> carried() {
        return List.of();
    }

    /** What is cast inside it besides its bulkheads and its liners: nothing, but a pushrod engine's lifters' bores. */
    default List<Mesh> bosses() {
        return List.of();
    }

    /** Where shafts besides the crank go through its ends, each in its bearing: none, but a gearbox's. */
    default List<Spot> shafts() {
        return List.of();
    }
}
