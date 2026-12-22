package melons.innocent.maps.aotai.road;

import melons.innocent.grounds.works.Base;
import melons.innocent.maps.aotai.AoTai;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The roads that wind up the mountain's side: each by itself, and over the land. */
class WindingTest {

    private final List<Winding> windings = new RidgeRoads().windings();
    private final RidgeStandard standard = new RidgeStandard();

    @Test
    void eachPieceGoesOnFromTheOneBeforeAndBothCarriagewaysMeetItsEnds() {
        assertEquals(5, windings.size(), "in place of every ramp");
        windings.forEach(this::goesOn);
    }

    private void goesOn(final Winding winding) {
        final List<Trace> pieces = winding.traces("winding");
        assertEquals(winding.legs().size() + winding.hairpins().size(), pieces.size());
        for (int k = 1; k < pieces.size(); k++) {
            same(pieces.get(k - 1).whole().works().out(Way.MAIN), pieces.get(k).from());
        }
        final End last = pieces.getLast().whole().works().out(Way.MAIN);
        final double wide = standard.lanes().width();
        for (final boolean west : new boolean[] {false, true}) {
            final double off = west ? wide : wide + standard.apart();
            same(pieces.getFirst().from().across(off), winding.westward(west).at());
            same(last.across(off), winding.eastward(west).at());
        }
    }

    private void same(final End one, final End other) {
        same(one.at(), other.at());
        assertEquals(one.slope().percent(), other.slope().percent(), 1e-6);
        assertEquals(one.fall().percent(), other.fall().percent(), 1e-6);
        assertEquals(one.lanes(), other.lanes());
    }

    private void same(final Pose one, final Pose other) {
        assertEquals(one.x(), other.x(), 0.05);
        assertEquals(one.z(), other.z(), 0.05);
        assertEquals(one.up(), other.up(), 0.05);
    }

    @Test
    void itIsNoSteeperAndBendsNoTighterThanItsClassesHaveIt() {
        assertEquals(8, standard.rules(RidgeRoad.CLIMBING).falls().steepest());
        assertEquals(40, standard.rules(RidgeRoad.CLIMBING).motion().speed());
        assertEquals(30, standard.rules(RidgeRoad.HAIRPIN).motion().speed());
        windings.forEach(this::keepsToItsClasses);
    }

    private void keepsToItsClasses(final Winding winding) {
        final double half = standard.bothWays().width() / 2;
        for (final Trace piece : winding.traces("winding")) {
            final boolean hairpin = piece.name().contains("hairpin");
            final PlainSection whole = piece.whole();
            whole.line().bends().stream().filter(bend -> bend.to() != 0).forEach(bend -> {
                // told along its left edge: round to the right the middle goes less far round than that
                final double middle = 1 / Math.abs(bend.to()) - Math.signum(bend.to()) * half;
                assertTrue(middle > (hairpin ? 2_499 : 4_300), piece.name() + ": " + middle);
            });
            // along its middle, and in either lane
            final double middle = steepest(whole.works(), 2);
            assertTrue(middle < (hairpin ? 5.6 : 8), piece.name() + " is as steep as " + middle);
            assertTrue(Math.max(steepest(whole.works(), 1), steepest(whole.works(), 3)) < 8.01, piece.name());
        }
        winding.hairpins().forEach(one -> assertTrue(Math.abs(one.turn()) > 160, "right round: " + one));
    }

    private double steepest(final Works works, final int lane) {
        final List<Pose> path = works.path(new Way(Way.MAIN, lane, Way.MAIN, lane), 500);
        double steepest = 0;
        // the last is wherever it ends, maybe next to nothing on
        for (int k = 1; k < path.size() - 1; k++) {
            final Pose one = path.get(k - 1);
            final Pose next = path.get(k);
            steepest = Math.max(steepest, 100 * Math.abs(next.up() - one.up()) / Math.hypot(next.x() - one.x(), next.z()
                    - one.z()));
        }
        return steepest;
    }

    @Test
    void whatIsWrittenIsReadAsItWasAndWhatIsNotSaidOfOneIsRefused() {
        final WindingText text = new WindingText();
        windings.forEach(winding -> assertEquals(winding, text.told(text.text(winding, "again"))));
        final Winding winding = windings.getFirst();
        assertThrows(IllegalArgumentException.class, () -> text.told("lifts 3"));
        assertThrows(IllegalStateException.class, () -> text.read("winding-0.txt"));
        assertThrows(IllegalArgumentException.class, () -> new Winding(winding.from(), winding.legs(), List.of(),
                winding.to(), winding.heights()));
    }

    @Test
    void itLiesOnTheLandOnceItHasComeDownToIt() {
        final Path cache = Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30"));
        Assumptions.assumeTrue(Files.isRegularFile(cache.resolve("Copernicus_DSM_COG_10_N33_00_E107_00_DEM.tif")),
                "the elevation cache has not the file");
        final Base ridge = new AoTai().chart().base();
        final OverLand over = new OverLand(ridge.natural(), ridge.called().datum());
        for (final Winding winding : windings) {
            final Deck deck = over.deck("winding", winding.traces("winding"));
            // but the one down to the crest's km 9.9, where gullies break the land and it is mostly on bridges
            final boolean broken = winding.to().up() < winding.from().up();
            for (final Deck.Stop stop : deck.stops()) {
                assertTrue(stop.over() > -12, "too deep at " + stop);
                // and by either end, where the road it comes from or goes on to may be high over the land
                final boolean end = Math.min(stop.gone(), deck.length() - stop.gone()) < 150;
                assertTrue(stop.over() < (end || broken ? 60 : 20), "too high at " + stop);
            }
            assertTrue(broken || deck.where(metres -> Math.abs(metres) < 4) > deck.length() * 0.7);
        }
    }
}
