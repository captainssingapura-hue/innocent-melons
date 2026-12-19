package melons.innocent.grounds.roads;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.Earthly;
import melons.innocent.grounds.works.Sited;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Run;
import melons.innocent.road.sections.Section;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A section of road that bends and climbs across a hillside, partly in it and partly over it, laid on a groundwork that
 * is specified apart from it.
 */
class LaidSectionTest {

    /** How high over the sea the land's height of nothing is. */
    private static final double DATUM = 20_000;

    /** A hillside that leans two metres in ten, and is not quite even. */
    private record Hillside() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 5_000 - 0.2 * along + 60 * Math.sin(across / 900);
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private final Relief land = new Relief(new Hillside(), 400_000, 400_000, 100_000, 1_000);
    private final Lanes lanes = new Lanes(1, 350, 150);
    private final Section section = new PlainSection("a bend on the hillside", new End(new Pose(0, 0, DATUM + 4_960,
            80), new Grade(3), new Crossfall(2.5), new Curvature(1.0 / 19_000), lanes), new Run(4_400, new Curvature(1.0
                    / 19_000), new Grade(3), new Crossfall(2.5)), lanes);
    private final Bed bed = new Bedding(section, land, DATUM).found();

    @Test
    void aGroundworkIsFoundForItThatFitsItAndTheLandAndIsReadAsItIsWritten() {
        assertEquals(List.of(), new Bedded(section, bed, land, DATUM).problems());
        assertEquals(bed, new BedText().read(new BedText().text(bed, "found")));
    }

    @Test
    void aGroundworkThatDoesNotFitIsSaidNotTo() {
        final Bed short1 = new Bed(bed.name(), bed.crosses(), new Bed.Side(1, 0.1), new Bed.Side(0.667, 0.1), bed
                .foot());
        assertEquals(2, new Bedded(section, short1, land, DATUM).problems().size(), "neither side meets the land");
        final List<Bed.Cross> sunk = bed.crosses().stream().map(cross -> new Bed.Cross(sunk(cross.left()), sunk(cross
                .right()))).toList();
        assertTrue(new Bedded(section, new Bed(bed.name(), sunk, bed.dug(), bed.banked(), bed.foot()), land, DATUM)
                .problems().stream().anyMatch(one -> one.contains("stands 25.0 cm over")), "5 cm too low");
        assertFalse(new Bedded(section, new Bed("another", bed.crosses(), bed.dug(), bed.banked(), bed.foot()), land,
                DATUM).problems().isEmpty());
    }

    private Bed.Place sunk(final Bed.Place place) {
        return new Bed.Place(place.x(), place.z(), place.up() - 0.05);
    }

    @Test
    void whatIsStoodOnIsTheRoadAndBesideItWhatTheGroundworkMakesOfTheLand() {
        final Stretch road = new LaidSection(section, bed, DATUM).on(land);
        final Composed composed = new Composed(new Sited(land, List.of(), List.of()), List.of(road));
        final Underneath below = new Underneath(new InScene(new Composed(new Sited(land.with(List.of(road.dug())),
                List.of(), List.of()), List.of(road)).scene(), false), -100_000);
        final Earthly earthly = composed.earthly();
        final Random chance = new Random(9);
        int dug = 0;
        int banked = 0;
        int on = 0;
        for (int k = 0; k < 6_000; k++) {
            final double x = -1_500 + 7_500 * chance.nextDouble();
            final double z = -3_000 + 5_500 * chance.nextDouble();
            final double top = below.under(x, z);
            final double natural = land.made(x, z);
            final var deck = section.works().height(x, z);
            if (deck.isPresent()) {
                // straight from place to place along it, where the section itself bends
                assertEquals(deck.getAsDouble() - DATUM, top, 2, "on the road, at " + x + ", " + z);
                on++;
            } else if (top < natural - 1) {
                dug++;
            } else if (top > natural + 1) {
                banked++;
            }
            if (Math.abs(top - 20 - road.dug().high(x, z)) > 2) {
                assertTrue(earthly.at(new Spot(x, top - 1, z)).solid());
                assertFalse(earthly.at(new Spot(x, top + 1, z)).solid());
            }
        }
        assertTrue(on > 300 && dug > 100 && banked > 100, on + " on the road, " + dug + " dug, " + banked + " banked");
    }

    @Test
    void ofItsEarthOnlyWhatIsAboveTheLandIsSeen() {
        final Stretch road = new LaidSection(section, bed, DATUM).on(land);
        final List<Patch> seen = road.banked().faces().sheets().getFirst().patches();
        assertFalse(seen.isEmpty());
        for (final Patch patch : seen) {
            for (final Spot own : patch.corners()) {
                final Spot spot = own.plus(road.banked().at());
                assertTrue(spot.up() >= land.made(spot.across(), spot.along()) - 1e-3);
            }
        }
    }
}
