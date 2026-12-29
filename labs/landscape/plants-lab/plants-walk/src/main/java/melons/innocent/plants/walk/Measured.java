package melons.innocent.plants.walk;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.mocks.Crown;
import melons.innocent.plants.mocks.PlantSheet;
import melons.innocent.plants.tree.Bough;
import melons.innocent.plants.tree.Kind;
import melons.innocent.plants.tree.Tree;
import melons.innocent.plants.tree.Tuft;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * The sheet of a tree that is grown bough by bough, measured from it as it stands: how thick its trunk is, and between
 * which heights and how far out its twigs are, slice upon slice. So a mock made to it has the outline of that very
 * tree, and nothing of its shape is said twice. Only the colour of its leaves is said here, since it is grown bare.
 *
 * @param kind the kind of tree
 */
record Measured(Kind kind) {

    /** In how many slices its crown is measured. */
    private static final int SLICES = 5;
    /** What share of the twigs of a slice are within its ring, and of all twigs are over the crown's underside. */
    private static final double MOST = 0.85;
    private static final double LOWEST = 0.05;
    /** How far its leaves reach beyond its twigs. */
    private static final double LEAVES = 20;
    private static final Vec3 BARK = new Vec3(0.34, 0.26, 0.18);

    /** The sheet of the first tree of its kind. */
    PlantSheet sheet() {
        final Tree tree = kind.tree(1);
        final List<Vec3> twigs = twigs(tree);
        final List<Double> heights = twigs.stream().map(Vec3::y).sorted().toList();
        final double under = heights.get((int) (LOWEST * heights.size()));
        final double top = heights.getLast() + LEAVES;
        final List<Crown.Ring> rings = new ArrayList<>();
        final double slice = (top - under) / SLICES;
        for (int one = 0; one < SLICES; one++) {
            rings.add(new Crown.Ring(under + (one + 0.5) * slice, out(twigs, under + one * slice, slice)));
        }
        final Bough trunk = tree.boughs().getFirst();
        return new PlantSheet.Standing(new PlantSheet.Trunk(rings.getFirst().up(), trunk.thick().getFirst(), (under
                + top) / 2, kind == Kind.BIRCH ? new Vec3(0.80, 0.78, 0.74) : BARK), new Crown.Ringed(under, rings, top,
                        leaves()));
    }

    /** Where each bough that nothing forks from ends, and each brush of needles. */
    private List<Vec3> twigs(final Tree tree) {
        final List<Bough> boughs = tree.boughs();
        final Set<Integer> forked = new HashSet<>();
        boughs.forEach(bough -> forked.add(bough.from()));
        final List<Vec3> twigs = new ArrayList<>();
        for (int bough = 0; bough < boughs.size(); bough++) {
            if (!forked.contains(bough)) {
                twigs.add(boughs.get(bough).ends());
            }
        }
        return Stream.concat(twigs.stream(), tree.tufts().stream().map(Tuft::at)).toList();
    }

    /** How far out most twigs of a slice are; a hand's breadth, where it has none. */
    private double out(final List<Vec3> twigs, final double from, final double slice) {
        final List<Double> out = twigs.stream().filter(twig -> twig.y() >= from && twig.y() < from + slice).map(
                twig -> Math.hypot(twig.x(), twig.z())).sorted().toList();
        return LEAVES + (out.isEmpty() ? 0 : out.get((int) (MOST * (out.size() - 1))));
    }

    private Vec3 leaves() {
        return switch (kind) {
            case OAK -> new Vec3(0.22, 0.40, 0.15);
            case WALNUT -> new Vec3(0.28, 0.46, 0.17);
            case BIRCH -> new Vec3(0.38, 0.54, 0.22);
            case POPLAR -> new Vec3(0.26, 0.46, 0.18);
            case WILLOW -> new Vec3(0.44, 0.56, 0.24);
            case PLANE -> new Vec3(0.30, 0.48, 0.18);
            case RAIN_TREE -> new Vec3(0.20, 0.42, 0.18);
            case PINE -> new Vec3(0.13, 0.30, 0.17);
        };
    }
}
