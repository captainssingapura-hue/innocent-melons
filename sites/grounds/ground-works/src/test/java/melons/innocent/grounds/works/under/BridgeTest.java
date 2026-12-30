package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.core.growing.GroundBlocks;
import melons.innocent.grounds.core.growing.Grounds;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A bridge over a valley: it has its surface from what it supports, and its piers stand in the land. */
class BridgeTest {

    /** A valley so deep, and nearly four times as wide as {@code half}, in centimetres. */
    private record Valley(double deep, double half) implements Heights {

        @Override
        public double high(final double across, final double along) {
            return -deep * Math.exp(-Math.pow(along / half, 2)) + 0.05 * across;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private final Relief land = new Relief(new Valley(4_000, 4_000), 400_000, 400_000, 100_000, 1_000);
    private final List<Part> part = List.of(new Part("a road", 0, 200));
    private final Strip under = road();

    /** The underside of two hundred metres of road, level all along and leaning a little. */
    private Strip road() {
        final List<Spot> left = new ArrayList<>();
        final List<Spot> right = new ArrayList<>();
        for (int z = -10_000; z <= 10_000; z += 400) {
            left.add(new Spot(0, -50, z));
            right.add(new Spot(700, -35, z));
        }
        return new Strip(left, right);
    }

    private final Bridge found = new ProposedBridge("over the valley", part, List.of(under), land, 0).found();

    @Test
    void oneIsProposedThatFitsAndIsReadAsItIsWritten() {
        assertEquals(List.of(), new FittedBridge(found, List.of(under), land, 0).problems());
        assertEquals(6, found.piers().size(), "seven spans of no more than thirty metres");
        final String written = new SupportingText().text(found, "found");
        assertInstanceOf(Bridge.class, new SupportingText().read(written));
        assertEquals(found, new SupportingText().read(written));
        // the deepest stand beside the middle of the valley, three metres into it
        assertTrue(found.piers().stream().mapToDouble(Bridge.Pier::down).max().orElseThrow() > 37);
    }

    @Test
    void itsSurfaceIsHadFromTheRoadAndEndsWhereThatDoes() {
        final Strip bed = new Bed(found, List.of(under)).strip();
        assertEquals(under.left().size(), bed.left().size());
        assertEquals(-50, bed.left().getFirst().across(), 0.1);
        assertEquals(-10_000, bed.left().getFirst().along(), 1e-9);
        // the road is set into it by thirty centimetres, and it leans as the road does
        assertEquals(-50 + 30 + 15 / 2.0, bed.left().getFirst().plus(bed.right().getFirst()).times(0.5).up(), 0.01);
    }

    @Test
    void aPierIsWhereItIsSaidAndGoesDownAsFarAsItIsSaid() {
        final Built built = new Built(found, new Bed(found, List.of(under)).strip());
        for (final Bridge.Pier pier : found.piers()) {
            final var stands = built.pier(pier);
            final Spot middle = stands.top().corners().stream().reduce(Spot::plus).orElseThrow().times(0.25);
            assertEquals(-10_000 + 100 * pier.along(), middle.along(), 1);
            assertEquals(350, middle.across(), 1, "under the middle of the road");
            final double surface = -50 + 30 + 7.5;
            assertEquals(surface - 100 * pier.down(), stands.foot().corners().getFirst().up(), 0.1);
            // set into the girder, whose underside is as far down as slab and girder are deep
            assertEquals(surface - 100 * found.deepAt(pier.along()) + 30, middle.up(), 0.1);
        }
    }

    @Test
    void overADeepValleyItsSpansAreLongAndItsGirderDeepOverItsPiers() {
        final Relief deep = new Relief(new Valley(20_000, 30_000), 400_000, 400_000, 100_000, 1_000);
        final List<Spot> left = new ArrayList<>();
        final List<Spot> right = new ArrayList<>();
        for (int z = -70_000; z <= 70_000; z += 400) {
            left.add(new Spot(0, -50, z));
            right.add(new Spot(700, -50, z));
        }
        final List<Strip> road = List.of(new Strip(left, right));
        final Bridge tall = new ProposedBridge("over a deep valley", List.of(new Part("a road", 0, 1_400)), road, deep,
                0).found();
        assertEquals(List.of(), new FittedBridge(tall, road, deep, 0).problems());
        assertEquals(tall, new BridgeText().read(new BridgeText().text(tall, "found")));
        double longest = 0;
        for (int k = 1; k < tall.piers().size(); k++) {
            final Bridge.Pier pier = tall.piers().get(k);
            final double before = tall.piers().get(k - 1).along();
            longest = Math.max(longest, pier.along() - before);
            assertTrue(tall.deepAt(pier.along()) >= tall.deepAt((pier.along() + before) / 2), "least midway");
        }
        assertTrue(longest > 110 && longest < 125, "" + longest);
        assertTrue(tall.piers().get(1).along() - tall.piers().getFirst().along() < 35, "and short near its ends");
        // the highest goes out to its foot by as much as is said, a metre on each side in eighty
        final Bridge.Pier highest = tall.piers().stream().max(Comparator.comparingDouble(Bridge.Pier::down))
                .orElseThrow();
        final Cast stands = new Built(tall, new Bed(tall, road).strip()).pier(highest);
        final double out = (highest.down() - tall.deepAt(highest.along()) + 0.3) * highest.spread();
        assertEquals(100 * (highest.wide() + 2 * out), stands.foot().corners().get(1).minus(stands.foot().corners()
                .getFirst()).length(), 0.1);
    }

    @Test
    void anEndThatHangsInTheAirIsSaidToAndSoIsAPierTooThin() {
        final Relief far = new Relief(new Valley(6_000, 1_000_000), 400_000, 400_000, 100_000, 1_000);
        final Bridge high = new ProposedBridge("all in the air", part, List.of(under), far, 0).found();
        assertEquals(List.of(), new FittedBridge(high, List.of(under), far, 0).problems());
        final List<Bridge.Pier> piers = high.piers().stream().map(pier -> new Bridge.Pier(pier.along(), pier.wide(), 1,
                pier.down())).toList();
        assertTrue(new FittedBridge(with(high, piers), List.of(under), far, 0).problems().getFirst().endsWith(
                "only 1.0 m thick"));
        assertTrue(new FittedBridge(with(high, high.piers().subList(1, high.piers().size())), List.of(under), far, 0)
                .problems().stream().anyMatch(one -> one.startsWith("its end at 0 m")));
    }

    private Bridge with(final Bridge bridge, final List<Bridge.Pier> piers) {
        return new Bridge(bridge.name(), bridge.supports(), bridge.slab(), bridge.girder(), piers, bridge.clears());
    }

    @Test
    void oneThatDoesNotFitIsSaidNotTo() {
        final List<Bridge.Pier> piers = new ArrayList<>(found.piers());
        final Bridge.Pier third = piers.get(2);
        piers.set(2, new Bridge.Pier(third.along(), third.wide(), third.thick(), third.down() - 10, third.spread()));
        assertTrue(problems(piers, found.clears()).getFirst().contains("m into the land"), "one that hangs in the air");
        piers.remove(2);
        assertTrue(problems(piers, found.clears()).getFirst().startsWith("its span from"), "one left out");
        assertTrue(problems(found.piers(), new Sides.Side(1, 0.1)).getFirst().contains("under the land"));
        assertThrows(IllegalArgumentException.class, () -> problems(found.piers().reversed(), found.clears()));
    }

    private List<String> problems(final List<Bridge.Pier> piers, final Sides.Side clears) {
        return new FittedBridge(new Bridge("otherwise", part, found.slab(), found.girder(), piers, clears), List.of(
                under), land, 0).problems();
    }

    @Test
    void itAndAnEarthworkMatchARoadBetweenThem() {
        final Sides sides = new Sides(List.of(new Sides.At(0, new Sides.Side(1, 1), new Sides.Side(1, 1))));
        final Earthwork bank = new Earthwork("a bank", List.of(new Part("a road", 200, 260)), Optional.empty(), sides,
                sides, 2);
        final Matching matching = new Matching(Map.of("a road", 300.0), List.of(found, bank));
        assertEquals(List.of(), matching.problems());
        assertEquals(List.of(new Part("a road", 260, 300)), matching.missing());
    }

    /** Whose a spot is, of the land's and its own. */
    private Optional<Grounds.Owned> whose(final double across, final double along) {
        final Built built = new Built(found, new Bed(found, List.of(under)).strip());
        return new GroundBlocks(land, Map.of("it", built.takes())).grounds().at(across, along, land.natural(across,
                along));
    }

    @Test
    void theGroundUnderItIsItsOwnBareAtItsPiersAndElseFreeUpToItsDeck() {
        for (final Bridge.Pier pier : found.piers()) {
            final Grounds.Owned foot = whose(350, -10_000 + 100 * pier.along()).orElseThrow();
            assertTrue(foot.left().under() <= foot.left().up(), "nothing in a pier");
        }
        final double between = -10_000 + 50 * (found.piers().get(2).along() + found.piers().get(3).along());
        for (final double across : new double[] {-40, 350, 740}) {
            final Grounds.Owned under = whose(across, between).orElseThrow();
            assertTrue(under.left().woods());
            assertEquals(land.natural(across, between), under.left().up(), 1e-9, "on the land as it lies");
            assertEquals(-12.5 - 100 * found.deepAt((between + 10_000) / 100), under.left().under(), 10, "to its deck");
        }
        assertEquals(Optional.empty(), whose(-60, between), "beside it the ground is the land's");
        assertEquals(Optional.empty(), whose(760, between));
    }
}
