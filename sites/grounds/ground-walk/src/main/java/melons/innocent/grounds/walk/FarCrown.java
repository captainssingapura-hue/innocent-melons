package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.mocks.InLeaf;
import melons.innocent.plants.mocks.PlantMock;

import java.util.List;
import java.util.stream.IntStream;

/**
 * A tree's crown as a wood far off has it.
 *
 * @param colour its colour on the whole: its leaves or its boughs, and the snow on them, as much as is seen of each
 * @param covers how much it hides of what is behind it, of what it hides in leaf
 */
record FarCrown(Vec3 colour, double covers) {

    /** How much boughs with no leaves hide of what is behind them. */
    private static final double BARE = 0.75;
    /** How steeply it is looked down at: half of one is the sine of thirty degrees. */
    private static final double DOWN = 0.5;
    private static final double LEVEL = Math.sqrt(1 - DOWN * DOWN) / Math.PI;

    /** That of a tree in such leaf, made of {@code parts}: its trunk, its crown and whatever lies on that. */
    FarCrown(final InLeaf leaf, final List<PlantMock.Part> parts) {
        this(new FarCrown(parts.get(1).tint(), 1).under(parts), leaf == InLeaf.BARE ? BARE : 1);
    }

    /** So much of its light. */
    FarCrown lit(final double share) {
        return new FarCrown(colour.times(share), covers);
    }

    /** Its colour with what lies on it, which hides as much of it as is seen of that. */
    private Vec3 under(final List<PlantMock.Part> parts) {
        final double all = seen(parts.get(1).mesh());
        Vec3 mixed = colour;
        for (final PlantMock.Part lying : parts.subList(2, parts.size())) {
            final double share = Math.min(1, seen(lying.mesh()) / all);
            mixed = mixed.times(1 - share).plus(lying.tint().times(share));
        }
        return mixed;
    }

    /** How large a mesh is seen, looked down at aslant from no side in particular. */
    private double seen(final Mesh mesh) {
        return IntStream.range(0, mesh.triangles()).mapToObj(mesh::crossed).mapToDouble(way -> DOWN * Math.max(0, way
                .y()) + LEVEL * Math.hypot(way.x(), way.z())).sum();
    }
}
