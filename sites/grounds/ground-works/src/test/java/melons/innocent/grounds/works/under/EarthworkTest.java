package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.core.Trench;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.grounds.core.growing.GroundBlocks;
import melons.innocent.grounds.core.growing.Grounds;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Told;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * An earthwork has its surface from whatever it supports, a road or a building alike, unless it states one; and is
 * proposed, written, read and checked the same way. Nothing here is a road.
 */
class EarthworkTest {

    private static final double DATUM = 10_000;

    /** A hillside that falls three metres in ten, and is not quite even. */
    private record Hillside() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 5_000 - 0.3 * along + 50 * Math.sin(across / 700);
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private final Relief land = new Relief(new Hillside(), 400_000, 400_000, 100_000, 1_000);
    /** The underside of a house of ten metres by eight, level. */
    private final Strip house = new Strip(List.of(new Spot(0, DATUM + 5_000, 800), new Spot(1_000, DATUM + 5_000, 800)),
            List.of(new Spot(0, DATUM + 5_000, 0), new Spot(1_000, DATUM + 5_000, 0)));

    private Part part(final String of, final double to) {
        return new Part(of, 0, to);
    }

    private Earthwork work(final List<Part> supports, final Optional<Strip> surface) {
        final Sides sides = new Sides(List.of(new Sides.At(0, new Sides.Side(1, 3), new Sides.Side(0.667, 6))));
        return new Earthwork("an earthwork", supports, surface, sides, sides, 4);
    }

    @Test
    void itsSurfaceIsHadFromWhatItSupports() {
        final Strip bed = new Bed(work(List.of(part("a house", 10)), Optional.empty()), List.of(house)).strip();
        // the house is set into it by 30 cm, and it goes half a metre beyond the house every way
        bed.round().forEach(corner -> assertEquals(DATUM + 5_030, corner.up(), 1e-9));
        assertEquals(-50, bed.left().getFirst().across(), 1e-9);
        assertEquals(850, bed.left().getFirst().along(), 1e-9);
        assertEquals(1_050, bed.right().getLast().across(), 1e-9);
        assertEquals(-50, bed.right().getLast().along(), 1e-9);
    }

    @Test
    void thingsThatGoOnOneFromAnotherHaveOneSurfaceAndOthersHaveNone() {
        final Strip next = new Strip(List.of(new Spot(1_000, DATUM + 5_000, 800), new Spot(1_600, DATUM + 5_040, 800)),
                List.of(new Spot(1_000, DATUM + 5_000, 0), new Spot(1_600, DATUM + 5_040, 0)));
        final List<Part> both = List.of(part("a house", 10), part("a ramp", 6));
        final Strip bed = new Bed(work(both, Optional.empty()), List.of(house, next)).strip();
        assertEquals(5, bed.left().size(), "its ends, and where the one goes on from the other, and a verge");
        assertEquals(1_700, bed.along().getLast(), 1);
        final Strip apart = next.from(new Spot(-300, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Bed(work(both, Optional.empty()), List.of(house, apart))
                .strip());
        // but a surface may be stated for the two of them, if it is even under both
        final Strip level = new Strip(List.of(new Spot(-100, DATUM + 5_030, 900), new Spot(2_500, DATUM + 5_030, 900)),
                List.of(new Spot(-100, DATUM + 5_030, -100), new Spot(2_500, DATUM + 5_030, -100)));
        final List<String> problems = new ArrayList<>(new Fitted(work(both, Optional.of(level)), List.of(house, apart),
                land, DATUM).problems());
        assertTrue(problems.removeIf(one -> one.contains("a ramp") && one.contains("cm into it")), "the ramp is not");
        assertTrue(problems.stream().noneMatch(one -> one.contains("a house")), problems.toString());
    }

    @Test
    void aSurfaceThatIsStatedIsKeptAndOneThatSupportsNothingHasToStateIt() {
        final Strip stated = house.raised(700);
        assertEquals(stated, new Bed(work(List.of(), Optional.of(stated)), List.of()).strip());
        assertThrows(IllegalArgumentException.class, () -> work(List.of(), Optional.empty()));
    }

    @Test
    void oneIsProposedThatFitsAndIsReadAsItIsWritten() {
        final List<Part> supports = List.of(part("a house", 10));
        final Earthwork found = new Proposed("under a house", supports, List.of(house), land, DATUM).found();
        assertEquals(List.of(), new Fitted(found, List.of(house), land, DATUM).problems());
        assertEquals(found, new EarthworkText().read(new EarthworkText().text(found, "found")));
        final Earthwork stated = work(supports, Optional.of(house.raised(30).wider(50)));
        final String written = new EarthworkText().text(stated, "stated");
        assertEquals(written, new EarthworkText().text(new EarthworkText().read(written), "stated"));
        // the same surface, had and stated, is the same to whoever asks
        final Trench had = new Trench(new Sided(found).dug(new Bed(found, List.of(house)).strip()).flats());
        final Trench told = new Trench(new Sided(new Earthwork(found.name(), supports, stated.surface(), found.left(),
                found.right(), found.deep())).dug(stated.surface().orElseThrow()).flats());
        for (double x = -200; x <= 1_200; x += 37) {
            assertEquals(had.high(x, 400), told.high(x, 400), 1e-9);
        }
    }

    @Test
    void oneWithNarrowSidesIsSteeperAndTakesLessGround() {
        // set two metres lower than the hill is there, so that it is dug in
        final Strip lower = house.raised(-200);
        final List<Part> supports = List.of(part("a house", 10));
        final Earthwork wide = new Proposed("dug in", supports, List.of(lower), land, DATUM).found();
        final Earthwork narrow = new Proposed("dug in", supports, List.of(lower), land, DATUM, spot -> false, 1)
                .found();
        assertEquals(List.of(), new Fitted(narrow, List.of(lower), land, DATUM).problems());
        assertTrue(furthest(narrow) <= 1, "as far out as it may: " + furthest(narrow));
        assertTrue(furthest(wide) > 1, "it need not be steep: " + furthest(wide));
    }

    private double furthest(final Earthwork work) {
        return work.left().all().stream().mapToDouble(one -> one.dug().out()).max().orElseThrow();
    }

    @Test
    void oneThatDoesNotFitIsSaidNotTo() {
        final List<Part> supports = List.of(part("a house", 10));
        final Sides near = new Sides(List.of(new Sides.At(0, new Sides.Side(1, 0.1), new Sides.Side(0.667, 0.1))));
        final List<String> found = new Fitted(new Earthwork("short", supports, Optional.empty(), near, near, 0.5), List
                .of(house), land, DATUM).problems();
        assertTrue(found.stream().anyMatch(one -> one.startsWith("where it is dug its sides end")), found.toString());
        assertTrue(found.stream().anyMatch(one -> one.startsWith("where it is banked up its sides end")), "banked");
        assertTrue(found.stream().anyMatch(one -> one.startsWith("its earth ends")), "too shallow");
    }

    @Test
    void theRoutesMatchOrItIsSaidWhereTheyDoNot() {
        final Map<String, Double> built = Map.of("east", 100.0, "west", 80.0);
        final Earthwork one = work(List.of(new Part("east", 0, 60)), Optional.empty());
        // one that carries a part of either, as a shared one does
        final Earthwork both = work(List.of(new Part("east", 60, 100), new Part("west", 10, 80)),
                Optional.empty());
        assertEquals(List.of(), new Matching(built, List.of(one, both)).problems());
        assertEquals(List.of(new Part("west", 0, 10)), new Matching(built, List.of(one, both)).missing());
        final Earthwork over = work(List.of(new Part("east", 50, 120), new Part("north", 0, 5)),
                Optional.empty());
        final List<String> wrong = new Matching(built, List.of(one, over)).problems();
        assertEquals(3, wrong.size(), "twice, too far and of nothing there is: " + wrong);
    }

    @Test
    void theGroundIsItsOwnAsFarAsItIsDugInOrBankedUpAndNoFurther() {
        final Earthwork work = work(List.of(part("a house", 10)), Optional.empty());
        final Strip bed = new Bed(work, List.of(house)).strip();
        final Attribute none = new Attribute(new Kind("none"), "none");
        final Claim takes = (Claim) new EarthShapeOf(none, none, none, none, EarthShapeOf.Which.TAKES).computed(
                new Told(List.of(List.of(new Surfaces(List.of(bed)), work))));
        final Grounds grounds = new GroundBlocks(land, Map.of("it", takes.from(new Spot(0, DATUM, 0).minus(bed.left()
                .getFirst())))).grounds();
        int bare = 0;
        int sides = 0;
        for (double x = -900; x <= 1_900; x += 50) {
            for (double z = -900; z <= 1_700; z += 50) {
                final double natural = land.natural(x, z);
                final Optional<Grounds.Owned> whose = grounds.at(x, z, natural);
                final double off = Math.max(Math.max(-50 - x, x - 1_050), Math.max(-50 - z, z - 850));
                // its sides go up as much as out, for three metres, and down two for three out, for six
                final double dug = 5_030 + Math.max(0, off);
                final double banked = 5_030 - 0.667 * Math.max(0, off);
                if (off <= 0) {
                    assertTrue(whose.filter(one -> one.left().under() <= one.left().up()).isPresent(), x + ", " + z);
                    bare++;
                } else if (natural > dug + 30 && off < 299 || natural < banked - 30 && off < 599) {
                    // something low may grow on a side, which goes as steep as it does
                    assertTrue(whose.filter(one -> one.left().under() > one.left().up() && !one.left().woods() && one
                            .left().leans().isPresent()).isPresent(), x + ", " + z);
                    sides++;
                } else if (natural < dug - 60 && natural > banked + 60) {
                    assertEquals(Optional.empty(), whose, x + ", " + z);
                }
            }
        }
        assertEquals(23 * 19, bare, "its surface alone");
        assertTrue(sides > 100, "and its sides: " + sides);
    }
}
