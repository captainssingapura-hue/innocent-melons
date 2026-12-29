package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;
import java.util.stream.IntStream;

/**
 * What a patch of what grows wild is like as it dries for the winter and as it comes up again: of the same form, half
 * way to its dry colours and then of those; a bush of the colour of its twigs.
 *
 * @param by  when it is green and when it has dried
 * @param dry the colour of each thing strewn over it once it has dried, in their order; what has none is there only
 *            while all of it is green, as flowers are
 */
record Fading(Leafing by, List<Vec3> dry) implements Yearly {

    Fading {
        dry = List.copyOf(dry);
    }

    @Override
    public PlantSheet dressed(final PlantSheet sheet, final InLeaf leaf) {
        if (leaf == InLeaf.FULL || !(sheet instanceof PlantSheet.Wild wild)) {
            return sheet;
        }
        final double share = leaf == InLeaf.BARE ? 1 : 0.5;
        final int left = Math.min(dry.size(), wild.strewn().size());
        return new PlantSheet.Wild(wild.aside(), IntStream.range(0, left).mapToObj(one -> faded(wild.strewn().get(one),
                dry.get(one), share)).toList());
    }

    private Strewn faded(final Strewn green, final Vec3 to, final double share) {
        return green.tinted(green.tint().times(1 - share).plus(to.times(share)));
    }
}
