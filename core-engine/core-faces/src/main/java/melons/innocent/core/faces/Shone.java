package melons.innocent.core.faces;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * What of a thing's faces gives light of its own, as oblongs ({@link Shining}): of each sheet of a material that
 * glows, its patches taken together as they lie, those that face alike and lie in one plane as one oblong round
 * them all; and of each flat piece of such a material, its two broadest faces, one each way.
 */
record Shone(Faces faces, Predicate<Node> glows) {

    /** How nearly alike two patches must face to be taken as one light: within some twenty degrees. */
    private static final double ALIKE = 0.94;
    /** How far apart two planes may lie and be taken as one, in centimetres. */
    private static final double PLANE = 10;
    private static final int CORNERS = 4;

    List<Shining> shining() {
        final List<Shining> all = new ArrayList<>();
        for (final Panel panel : faces.panels()) {
            if (glows.test(panel.cover().material())) {
                all.addAll(broadest(panel));
            }
        }
        for (final Sheet sheet : faces.sheets()) {
            if (glows.test(sheet.cover().material())) {
                all.addAll(grouped(sheet));
            }
        }
        return all;
    }

    /** A flat piece's two broadest faces, each giving light its own way. */
    private List<Shining> broadest(final Panel panel) {
        final Bounds box = panel.box();
        final Spot size = box.most().minus(box.least());
        final double[] sizes = {size.across(), size.up(), size.along()};
        int thin = 0;
        for (int way = 1; way < sizes.length; way++) {
            thin = sizes[way] < sizes[thin] ? way : thin;
        }
        final Spot[] ways = {new Spot(1, 0, 0), new Spot(0, 1, 0), new Spot(0, 0, 1)};
        final Spot first = ways[(thin + 1) % 3].times(sizes[(thin + 1) % 3] / 2);
        final Spot second = ways[(thin + 2) % 3].times(sizes[(thin + 2) % 3] / 2);
        final Spot middle = box.middle();
        final Spot off = ways[thin].times(sizes[thin] / 2);
        // across crossed with up is the way it faces: so for the far face across one way, for the near the other
        return List.of(new Shining(middle.plus(off), first, second, panel.cover(), 1),
                new Shining(middle.minus(off), second, first, panel.cover(), 1));
    }

    /** A sheet's patches as oblongs: those that face alike and lie in one plane, together. */
    private List<Shining> grouped(final Sheet sheet) {
        final List<List<Patch>> groups = new ArrayList<>();
        final List<Spot> normals = new ArrayList<>();
        for (final Patch patch : sheet.patches()) {
            final Spot normal = normal(patch);
            if (normal.length() == 0) {
                continue;
            }
            int found = -1;
            for (int group = 0; group < groups.size() && found < 0; group++) {
                final Spot other = normals.get(group);
                final Spot there = groups.get(group).getFirst().corners().getFirst();
                if (other.dot(normal) > ALIKE
                        && Math.abs(patch.corners().getFirst().minus(there).dot(other)) < PLANE) {
                    found = group;
                }
            }
            if (found < 0) {
                groups.add(new ArrayList<>());
                normals.add(normal);
                found = groups.size() - 1;
            }
            groups.get(found).add(patch);
        }
        final List<Shining> all = new ArrayList<>();
        for (int group = 0; group < groups.size(); group++) {
            all.add(oblong(groups.get(group), normals.get(group), sheet.cover()));
        }
        return all;
    }

    /** The way a patch faces, one long, as its corners lie and its facings say; nothing, for one of no room. */
    private Spot normal(final Patch patch) {
        final List<Spot> corners = patch.corners();
        final Spot crossed = corners.get(2).minus(corners.get(0)).cross(corners.get(3).minus(corners.get(1)));
        if (crossed.length() == 0) {
            return crossed;
        }
        Spot facing = new Spot(0, 0, 0);
        for (final Spot one : patch.facings()) {
            facing = facing.plus(one);
        }
        final Spot unit = crossed.unit();
        return unit.dot(facing) < 0 ? unit.times(-1) : unit;
    }

    /** The oblong round {@code patches}, all facing {@code normal}: across and up in its plane, filled as they fill. */
    private Shining oblong(final List<Patch> patches, final Spot normal, final Cover cover) {
        final List<Spot> corners = patches.getFirst().corners();
        Spot right = corners.get(1).minus(corners.get(0));
        right = right.minus(normal.times(right.dot(normal)));
        right = right.length() == 0 ? normal.cross(new Spot(0, 1, 0)) : right;
        right = right.length() == 0 ? new Spot(1, 0, 0) : right.unit();
        final Spot up = normal.cross(right);
        final double[] reach = {Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE};
        double depth = 0;
        double area = 0;
        for (final Patch patch : patches) {
            final List<Spot> four = patch.corners();
            for (final Spot corner : four) {
                reach[0] = Math.min(reach[0], corner.dot(right));
                reach[1] = Math.max(reach[1], corner.dot(right));
                reach[2] = Math.min(reach[2], corner.dot(up));
                reach[3] = Math.max(reach[3], corner.dot(up));
                depth += corner.dot(normal) / CORNERS;
            }
            area += four.get(2).minus(four.get(0)).cross(four.get(3).minus(four.get(1))).length() / 2;
        }
        depth /= patches.size();
        final double wide = Math.max(reach[1] - reach[0], 1e-3);
        final double tall = Math.max(reach[3] - reach[2], 1e-3);
        final Spot middle = right.times((reach[0] + reach[1]) / 2).plus(up.times((reach[2] + reach[3]) / 2))
                .plus(normal.times(depth));
        return new Shining(middle, right.times(wide / 2), up.times(tall / 2), cover,
                Math.min(1, area / (wide * tall)));
    }
}
