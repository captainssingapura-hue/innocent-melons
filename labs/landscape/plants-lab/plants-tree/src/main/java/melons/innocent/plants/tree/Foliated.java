package melons.innocent.plants.tree;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.leaf.LeafSheet;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * A tree in leaf: where every leaf of it hangs. Leaves grow on its slender wood: all along a twig, the bough nothing
 * forks from, and along as much of any other bough as is no thicker than a finger; one after another going round it
 * as a spiral, each reaching out and a little up and forward, its upper side toward the sky; and one at the tip.
 * The same tree has the same leaves. In the tree's own frame, centimetres.
 *
 * @param tree  the tree
 * @param sheet its leaf's sheet, which says how large a leaf is
 */
public record Foliated(Tree tree, LeafSheet sheet) {

    /** How far along a twig its leaves begin, of its length; and how far apart they are, of a leaf's length. */
    private static final double BEGIN = 0.08;
    private static final double APART = 0.17;
    private static final int MOST = 60;
    /** How thick wood may be, from its middle to its bark, and still bear leaves. */
    private static final double SLENDER = 0.9;
    /** How short a last stretch of leafy wood may be and still be a spray of its own, of a spray's length. */
    private static final double SHORTEST = 0.3;
    /** How far round the twig the next leaf is, degrees: the angle most plants keep. */
    private static final double ROUND = 137.5;
    private static final double SMALLEST = 0.7;
    private static final double BIGGEST = 1.1;

    /**
     * A leaf where it hangs.
     *
     * @param at    where its stalk leaves the twig
     * @param along the way it runs, from its stalk's foot to its tip, one long
     * @param faces the way its upper side faces, one long and square to that
     * @param times how large it is, of its sheet's size
     */
    public record Hung(Vec3 at, Vec3 along, Vec3 faces, double times) {
    }

    /**
     * A stretch of leafy wood taken as one thing: what a card with a spray of leaves pictured on it stands for.
     *
     * @param at    where the stretch begins
     * @param along the way it runs, one long
     * @param faces the way its leaves' upper sides mostly face, one long and square to that
     * @param times how long it is, of the length a spray is pictured at
     */
    public record Spray(Vec3 at, Vec3 along, Vec3 faces, double times) {
    }

    /** The leaves of one straight twig lying level, {@code length} long, as any twig's: a spray, to be pictured. */
    public List<Hung> spray(final double length) {
        final List<Hung> leaves = new ArrayList<>();
        twig(leaves, new Bough(List.of(new Vec3(0, 0, 0), new Vec3(length, 0, 0)), List.of(0.4, 0.2), 9, 0), 0,
                new Random(tree.number()));
        return leaves;
    }

    /** The tree's leafy wood in stretches some {@code length} long, each to be shown as one spray. */
    public List<Spray> sprays(final double length) {
        final List<Bough> boughs = tree.boughs();
        final Set<Integer> forked = new HashSet<>();
        boughs.forEach(bough -> forked.add(bough.from()));
        final List<Spray> sprays = new ArrayList<>();
        for (int which = 0; which < boughs.size(); which++) {
            final Bough bough = boughs.get(which);
            final double whole = bough.length();
            double from = forked.contains(which) ? slender(bough) : BEGIN * whole;
            while (whole - from > length * SHORTEST) {
                final double to = Math.min(whole, from + length);
                final Vec3 begins = at(bough, from)[0];
                final Vec3 runs = at(bough, to)[0].minus(begins);
                if (runs.length() > 0) {
                    final Vec3 along = runs.unit();
                    final Vec3 sky = new Vec3(0, 1, 0).minus(along.times(along.y()));
                    sprays.add(new Spray(begins, along, sky.length() < 0.2
                            ? along.cross(new Vec3(1, 0, 0)).unit() : sky.unit(), (to - from) / length));
                }
                from = to;
            }
        }
        return sprays;
    }

    /** Every leaf of the tree. */
    public List<Hung> leaves() {
        final List<Bough> boughs = tree.boughs();
        final Set<Integer> forked = new HashSet<>();
        boughs.forEach(bough -> forked.add(bough.from()));
        final List<Hung> leaves = new ArrayList<>();
        for (int which = 0; which < boughs.size(); which++) {
            final Bough bough = boughs.get(which);
            final double from = forked.contains(which) ? slender(bough) : BEGIN * bough.length();
            if (from < bough.length()) {
                twig(leaves, bough, from, new Random(tree.number() * 7_919L + which));
            }
        }
        return leaves;
    }

    /** How far along {@code bough} it becomes slender enough to bear leaves: its whole length, if it never does. */
    private double slender(final Bough bough) {
        double gone = 0;
        for (int point = 0; point < bough.points().size(); point++) {
            if (bough.thick().get(point) <= SLENDER) {
                return gone;
            }
            if (point + 1 < bough.points().size()) {
                gone += bough.points().get(point + 1).minus(bough.points().get(point)).length();
            }
        }
        return bough.length();
    }

    private void twig(final List<Hung> leaves, final Bough twig, final double from, final Random chance) {
        final double length = twig.length();
        final double step = sheet.tall() * APART;
        final int many = (int) Math.max(2, Math.min(MOST, (length - from) / step));
        double round = chance.nextDouble() * 360;
        for (int leaf = 0; leaf <= many; leaf++) {
            final double far = from + (length - from) * leaf / many;
            final Vec3[] there = at(twig, far);
            final Vec3 runs = there[1];
            final Vec3 aside = runs.cross(Math.abs(runs.y()) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0)).unit();
            final Vec3 other = runs.cross(aside);
            final double turned = Math.toRadians(round);
            final Vec3 out = aside.times(Math.cos(turned)).plus(other.times(Math.sin(turned)));
            final double tip = leaf == many ? 0.2 : 0.85;
            final Vec3 along = runs.times(0.55).plus(out.times(tip)).plus(new Vec3(0, 0.2, 0)).unit();
            final Vec3 sky = new Vec3((chance.nextDouble() - 0.5) * 0.7, 1, (chance.nextDouble() - 0.5) * 0.7);
            Vec3 faces = sky.minus(along.times(sky.dot(along)));
            faces = faces.length() < 1e-6 ? out : faces.unit();
            leaves.add(new Hung(there[0], along, faces,
                    SMALLEST + chance.nextDouble() * (BIGGEST - SMALLEST)));
            round += ROUND;
        }
    }

    /** Where a twig is so {@code far} along it, and which way it runs there. */
    private Vec3[] at(final Bough twig, final double far) {
        double gone = 0;
        for (int point = 1; point < twig.points().size(); point++) {
            final Vec3 piece = twig.points().get(point).minus(twig.points().get(point - 1));
            final double length = piece.length();
            if (gone + length >= far || point == twig.points().size() - 1) {
                final double share = length <= 0 ? 0 : Math.min(1, (far - gone) / length);
                return new Vec3[] {twig.points().get(point - 1).plus(piece.times(share)),
                    length <= 0 ? new Vec3(0, 1, 0) : piece.unit()};
            }
            gone += length;
        }
        return new Vec3[] {twig.ends(), new Vec3(0, 1, 0)};
    }
}
