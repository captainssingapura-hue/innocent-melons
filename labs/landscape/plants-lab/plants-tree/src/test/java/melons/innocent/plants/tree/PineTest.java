package melons.innocent.plants.tree;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A pine, grown as its kind is known to grow: one straight trunk clear for its lowest stretch, its boughs leaving it in
 * rings one over another and running out near level, the topmost nearly as long as the longest; a tuft of needles
 * round the end of every twig, and none anywhere else; and at each coarser stage fewer triangles, standing where the
 * tufts they stand for are.
 */
class PineTest {

    private final Tree pine = Kind.PINE.tree(1);

    @Test
    void itsBoughsLeaveItsTrunkInRingsAndRunOutNearLevel() {
        final Habit habit = Kind.PINE.habit();
        final Whorls whorls = habit.whorls().orElseThrow();
        for (int number = 1; number <= 5; number++) {
            final Tree tree = Kind.PINE.tree(number);
            final List<Bough> boughs = tree.boughs();
            final Bough trunk = boughs.getFirst();
            assertTrue(Math.hypot(trunk.ends().x(), trunk.ends().z()) < 0.12 * trunk.ends().y(), "straight");
            final List<Bough> limbs = boughs.stream().filter(bough -> bough.forks() == 1).toList();
            assertTrue(limbs.stream().allMatch(bough -> bough.from() == 0 && bough.begins().y() > 0.9
                    * habit.trunkTall()), "every bough from the trunk, and none from its clear stretch");
            final Map<Integer, List<Tuft>> rings = new TreeMap<>(tree.tufts().stream()
                    .collect(Collectors.groupingBy(Tuft::ring)));
            assertEquals(whorls.count() + 1, rings.size(), "its rings, and the short boughs that close its top");
            final double lost = 1 - (double) (limbs.size() - 3) / (whorls.count() * whorls.many());
            assertTrue(lost >= 0 && lost < 0.35, "a few of each ring's boughs gone: " + lost);
            double below = 0;
            for (int ring = 0; ring < whorls.count(); ring++) {
                final double high = rings.get(ring).stream().mapToInt(Tuft::bough).distinct()
                        .mapToDouble(bough -> boughs.get(bough).begins().y()).average().orElseThrow();
                assertTrue(high > below + 0.4 * habit.step(), "ring " + ring + " over the last: " + high);
                below = high;
            }
            final double rises = limbs.subList(0, limbs.size() / 2).stream().mapToDouble(bough ->
                    (bough.ends().y() - bough.begins().y()) / bough.length()).average().orElseThrow();
            assertTrue(Math.abs(rises) < 0.25, "the lower ones near level: " + rises);
        }
    }

    @Test
    void aTuftIsRoundTheEndOfEveryTwigAndOfNothingElse() {
        final List<Bough> boughs = pine.boughs();
        final List<Tuft> tufts = pine.tufts();
        final List<Vec3> ends = boughs.stream().skip(1).map(Bough::ends).toList();
        assertEquals(ends.size(), tufts.size(), "a tuft to each bough but the trunk");
        final List<Vec3> left = new ArrayList<>(ends);
        for (final Tuft tuft : tufts) {
            assertTrue(left.remove(tuft.at()), "it is at an end no other is at");
            assertTrue(tuft.holds(tuft.at()) && !tuft.holds(tuft.at().plus(new Vec3(0, 1.01 * tuft.reach(), 0))));
        }
        System.out.println("PINE: " + tufts.size() + " tufts");
    }

    @Test
    void eachStageStandsWhereItsTuftsAreAndIsSolid() {
        final double reach = pine.reach() + 40;
        final double high = pine.height() + 60;
        final Vec3 tufts = middle(pine.tufts().stream().map(Tuft::at).toList());
        for (final Stage stage : Stage.values()) {
            final Mesh needles = new Needled(pine, stage).formed();
            System.out.printf(Locale.ROOT, "PINE %s: %,d of needles, %,d of wood%n", stage, needles.triangles(),
                    new Pruned(pine, stage).wood().triangles());
            final Vec3 middle = middle(needles.points());
            assertTrue(middle.minus(tufts).length() < 60, stage + ": about the tufts' own middle");
            assertTrue(needles.points().stream().allMatch(point -> Math.hypot(point.x(), point.z()) < reach
                    && point.y() < high && point.y() > 0.7 * Kind.PINE.habit().trunkTall()));
        }
        assertEquals(0, new Needled(Kind.OAK.tree(1), Stage.FINE).formed().triangles(), "a bare tree has none");
    }

    @Test
    void itsNeedlesAreReckonedWithItsBoughs() {
        final List<Bough> all = pine.reckoned();
        final long needles = all.stream().filter(bough -> bough.forks() == Needled.NEEDLE).count();
        assertEquals(pine.boughs().size(), all.size() - needles);
        final double bare = new Screen(pine.boughs()).from(0);
        final double whole = new Screen(all).from(0);
        assertTrue(whole > 1.8 * bare, "with its needles it hides far more: " + whole / bare);
        assertEquals(Kind.OAK.tree(1).boughs(), Kind.OAK.tree(1).reckoned());
    }

    private Vec3 middle(final List<Vec3> points) {
        return points.stream().reduce(new Vec3(0, 0, 0), Vec3::plus).times(1.0 / points.size());
    }
}
