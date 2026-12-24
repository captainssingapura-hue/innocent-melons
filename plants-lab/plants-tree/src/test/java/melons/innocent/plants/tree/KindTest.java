package melons.innocent.plants.tree;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The kinds of tree, each grown as its kind is known to grow. The oak is the oak it was. The walnut is as broad as
 * the oak for how high it is, or broader, and ends in twigs far stouter than the oak's. The birch stands tall and
 * narrow on a slender trunk, one leader running on up through it, and many of its twigs hang. And the wood of any
 * of them says, at each point, how far round and how far along its bough the point is, and how thick the wood is
 * there, so that a bark's marks can follow the wood and change as it thins: the trunk's way along it beginning from
 * nothing, and the next bough's from a stretch of its own.
 */
class KindTest {

    @Test
    void theOakIsTheOakItWas() {
        assertEquals(new Tree().boughs(), Kind.OAK.tree(1).boughs());
    }

    /** Each figure was taken before a kind that grows in rings was added, of the trees as they stood then. */
    @Test
    void everyKindThatForksIsToTheLastBitTheTreeItWas() {
        final Map<Kind, List<Long>> were = Map.of(Kind.OAK, List.of(8485844005267896283L, -8049066596968880719L),
                Kind.WALNUT, List.of(1562468272568609123L, -7853406467678773322L),
                Kind.BIRCH, List.of(2333655013812304546L, -3404376587425476523L),
                Kind.POPLAR, List.of(-6236665347738923502L, -6531929868152674372L),
                Kind.WILLOW, List.of(-928063465210782642L, 4386954809110173407L),
                Kind.PLANE, List.of(3479360023350752877L, 2497015965399087502L),
                Kind.RAIN_TREE, List.of(1394998125270054819L, 5005818628351400350L));
        were.forEach((kind, prints) -> {
            assertEquals(prints, List.of(print(kind.tree(1)), print(kind.tree(2))), kind.said());
            assertEquals(List.of(), kind.tree(1).tufts(), kind.said() + " is bare");
        });
        assertEquals(EnumSet.complementOf(EnumSet.copyOf(were.keySet())), EnumSet.of(Kind.PINE));
    }

    /** One number for every point, thickness and fork of a tree. */
    private long print(final Tree tree) {
        long print = 1;
        for (final Bough bough : tree.boughs()) {
            for (int point = 0; point < bough.points().size(); point++) {
                final Vec3 at = bough.points().get(point);
                for (final double one : new double[] {at.x(), at.y(), at.z(), bough.thick().get(point)}) {
                    print = 31 * print + Double.doubleToLongBits(one);
                }
            }
            print = 31 * (31 * print + bough.forks()) + bough.from();
        }
        return print;
    }

    @Test
    void theWalnutIsBroadAndBluntAndTheBirchTallAndNarrowWithHangingTwigs() {
        for (final Kind kind : Kind.values()) {
            final Tree tree = kind.tree(1);
            final List<Bough> boughs = tree.boughs();
            final long twigs = boughs.stream().filter(bough -> bough.thick().getLast() < kind.habit().twig()).count();
            final long hanging = boughs.stream().filter(bough -> bough.thick().getLast() < kind.habit().twig())
                    .filter(bough -> bough.ends().y() < bough.begins().y()).count();
            System.out.printf("KIND %s: %.1f m high, %.1f m reach, %d boughs, %d twigs, %d hanging, %d triangles%n",
                    kind.said(), tree.height() / 100, tree.reach() / 100, boughs.size(), twigs, hanging,
                    new Wooded(tree).formed().triangles());
        }
        final Tree oak = Kind.OAK.tree(1);
        final Tree walnut = Kind.WALNUT.tree(1);
        final Tree birch = Kind.BIRCH.tree(1);
        assertTrue(walnut.reach() / walnut.height() >= oak.reach() / oak.height() * 0.95, "the walnut is broad");
        assertTrue(Kind.WALNUT.habit().twig() > 2 * Kind.OAK.habit().twig(), "its twigs are stout");
        assertTrue(birch.height() > 2.2 * birch.reach(), "the birch is tall and narrow");
        assertTrue(birch.height() > oak.height(), "and taller than the oak");
        final List<Bough> twigs = birch.boughs().stream()
                .filter(bough -> bough.thick().getLast() < Kind.BIRCH.habit().twig()).toList();
        final long hanging = twigs.stream().filter(bough -> bough.ends().y() < bough.begins().y()).count();
        assertTrue(hanging > twigs.size() / 3, "many of its twigs hang: " + hanging + " of " + twigs.size());
    }

    @Test
    void theRainTreeIsWiderThanItIsHighAndClearOfTheRoadUnderIt() {
        for (int number = 1; number <= 30; number++) {
            final Tree rain = Kind.RAIN_TREE.tree(number);
            assertTrue(2 * rain.reach() > rain.height(), "as wide as it is high: " + number);
            final double low = rain.boughs().stream().flatMap(bough -> bough.points().stream())
                    .filter(point -> Math.hypot(point.x(), point.z()) > 200).mapToDouble(Vec3::y).min().orElseThrow();
            assertTrue(low > 550, "number " + number + " hangs to " + low);
        }
    }

    @Test
    void theBirchsTrunkRunsOnUpAsALeaderThroughItsCrown() {
        final List<Bough> boughs = Kind.BIRCH.tree(1).boughs();
        // from the trunk, follow the thicker of each fork: it runs on nearly straight up for many forks
        int at = 0;
        int forks = 0;
        while (true) {
            final int from = at;
            final int next = IntStream.range(0, boughs.size()).filter(bough -> boughs.get(bough).from() == from)
                    .boxed().max((one, other) -> Double.compare(boughs.get(one).thick().getFirst(),
                            boughs.get(other).thick().getFirst())).orElse(-1);
            if (next < 0) {
                break;
            }
            final Vec3 way = boughs.get(next).ends().minus(boughs.get(next).begins()).unit();
            if (way.y() < 0.8) {
                break;
            }
            at = next;
            forks++;
        }
        assertTrue(forks >= 5, "the leader runs on up through " + forks + " forks");
    }

    @Test
    void theWoodSaysOfEachPointHowFarRoundAndAlongItsBoughItIsAndHowThick() {
        final Tree birch = Kind.BIRCH.tree(1);
        final Mesh trunk = new Wooded(List.of(birch.boughs().getFirst())).formed();
        double furthest = 0;
        double widest = 0;
        final List<Double> thick = birch.boughs().getFirst().thick();
        final double trunkThinnest = thick.stream().mapToDouble(Double::doubleValue).min().orElseThrow();
        final double trunkThickest = thick.stream().mapToDouble(Double::doubleValue).max().orElseThrow();
        for (int point = 0; point < trunk.points().size(); point++) {
            final Vec3 on = trunk.ons().get(point);
            assertTrue(on.z() >= trunkThinnest - 1e-9 && on.z() <= trunkThickest + 1e-9, "as thick as it is: " + on);
            furthest = Math.max(furthest, on.y());
            widest = Math.max(widest, on.x());
        }
        assertEquals(birch.boughs().getFirst().length(), furthest, 1e-6, "along it, as far as it runs");
        assertEquals(2 * Math.PI * birch.boughs().getFirst().thick().getFirst(), widest, 1e-6,
                "round it, the whole way round its bark where it is thickest");
        final Mesh two = new Wooded(birch.boughs().subList(0, 2)).formed();
        assertTrue(two.ons().subList(trunk.ons().size(), two.ons().size()).stream().allMatch(on -> on.y() > 100),
                "the second bough set along a stretch of its own");
    }
}
