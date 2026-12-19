package melons.innocent.maps.aotai.road;

import melons.innocent.maps.aotai.AoTai;
import melons.innocent.maps.land.Profile;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.MapChecks;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Side;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The carriageways from the west end to the first ramp: as they are specified, and over the land. */
class RidgeRoadsTest {

    private final RidgeRoads roads = new RidgeRoads();
    private final RidgeStandard standard = new RidgeStandard();

    @Test
    void nothingIsWrongWithWhatIsSpecified() {
        final MapWorks works = new MapWorks(roads.map());
        assertEquals(List.of(), checks(works).found());
        // two ways, each gone through from its one end to its other
        assertEquals(2, works.courses(RidgeRoads.NAME).size());
        assertEquals(roads.map().sections().size(), works.courses(RidgeRoads.NAME).stream().mapToInt(course -> course
                .steps().size()).sum());
    }

    @Test
    void eachComesToTheRampAsThatHasIt() {
        final Trace east = roads.eastbound().trace(roads.ramp());
        meets(roads.ramp().westward(false), east.cut(List.of(), new Owned.Owner.OfRoad(RidgeRoads.NAME)).out());
        meets(roads.ramp().westward(true), roads.westbound().trace(roads.ramp()).from());
    }

    private void meets(final End ramp, final End road) {
        assertEquals(ramp.at().x(), road.at().x(), 0.05);
        assertEquals(ramp.at().z(), road.at().z(), 0.05);
        assertEquals(ramp.at().up(), road.at().up(), 0.05);
        assertEquals(0, Math.IEEEremainder(ramp.at().heading() - road.at().heading(), 360), 1e-6);
        assertEquals(ramp.slope().percent(), road.slope().percent(), 0.001);
        assertEquals(ramp.bend().value(), road.bend().value(), 1e-9);
        assertEquals(ramp.lanes(), road.lanes());
    }

    @Test
    void noBendIsTighterThanAHundredAndFiftyMetres() {
        // but round the ramp
        roads.map().sections().stream().filter(one -> one.asked().stated().isEmpty()).forEach(one ->
                assertTrue(Math.abs(one.section().works().out(Way.MAIN).bend().value()) <= 1 / 15_000.0,
                        one.section().name()));
    }

    @Test
    void itIsBuiltToAStandardOfItsOwn() {
        assertEquals(Side.RIGHT, standard.authority().keeps());
        assertEquals(5, standard.rules(RidgeRoad.ALONG).falls().steepest());
        assertEquals(60, standard.rules(RidgeRoad.ALONG).motion().speed());
        assertEquals(40, standard.rules(RidgeRoad.WINDING).motion().speed());
        // the ramp's rings can be gone round at that, and are no steeper than the road may be
        final double bank = standard.rules(RidgeRoad.WINDING).falls().banking();
        assertTrue(standard.rules(RidgeRoad.WINDING).motion().tightest(bank) < 5_600);
        for (final boolean westbound : new boolean[] {false, true}) {
            assertTrue(Math.abs(roads.ramp().slope(westbound)) <= 5);
        }
    }

    @Test
    void whatIsWrongIsFoundOrRefused() {
        final Carriageway east = roads.eastbound();
        // a corner moved aside so that there is no room to go round it; and the road raised by a tenth of its way
        final List<Carriageway.Place> moved = new ArrayList<>(east.corners());
        final Carriageway.Place next = moved.get(6);
        moved.set(5, new Carriageway.Place(next.x() + 10, next.z() + 60));
        final Carriageway sharp = new Carriageway(east.name(), false, east.begins(), moved, east.straight(), east
                .heights());
        assertThrows(IllegalArgumentException.class, () -> sharp.trace(roads.ramp()));
        final List<Carriageway.Height> raised = new ArrayList<>(east.heights());
        raised.set(20, new Carriageway.Height(raised.get(20).along(), raised.get(20).up() + 10));
        final Carriageway steep = new Carriageway(east.name(), false, east.begins(), east.corners(), east.straight(),
                raised);
        assertThrows(IllegalArgumentException.class, () -> steep.trace(roads.ramp()));
    }

    @Test
    void whatIsWrittenIsReadAsItWas() {
        for (final Carriageway way : List.of(roads.eastbound(), roads.westbound())) {
            assertEquals(way, new Written().told(new Written().text(way, "again"), way.name(), way.westbound()));
        }
    }

    @Test
    void overTheLandEachKeepsToItsSideOfTheCrestAndNearTheGround() {
        Assumptions.assumeTrue(hasLand(), "the elevation cache has not the files");
        final AoTai ridge = new AoTai();
        final OverLand over = new OverLand(ridge.chart().base().natural(), ridge.chart().base().called().datum());
        for (final Carriageway way : List.of(roads.eastbound(), roads.westbound())) {
            final Deck deck = over.deck(way.name(), List.of(way.trace(roads.ramp())));
            for (final Deck.Stop stop : deck.stops()) {
                final double left = left(ridge.crest(), stop);
                assertTrue(way.westbound() ? left > 0 : left < 0, way.name() + " is over the crest at " + stop);
                // but where it comes to the ramp, which stands as high as it winds
                final double ramp = way.westbound() ? stop.gone() : deck.length() - stop.gone();
                assertTrue(stop.over() < 100 || ramp < 300, way.name() + " is too high at " + stop);
                assertTrue(stop.over() > -30, way.name() + " is too deep at " + stop);
            }
            assertTrue(deck.where(metres -> metres < Lines.CUT) < deck.length() / 20);
            assertTrue(deck.where(metres -> metres > Lines.BRIDGED) > deck.length() / 2);
        }
    }

    /** How far to the left of whoever goes east along the crest a place is, as to its sign. */
    private double left(final Profile crest, final Deck.Stop stop) {
        int nearest = 1;
        double best = Double.POSITIVE_INFINITY;
        for (int k = 1; k < crest.stops().size() - 1; k++) {
            final double far = Math.hypot(crest.stops().get(k).at().x() - stop.x(), crest.stops().get(k).at().z() - stop
                    .z());
            if (far < best) {
                best = far;
                nearest = k;
            }
        }
        final var from = crest.stops().get(nearest - 1).at();
        final var to = crest.stops().get(nearest + 1).at();
        return (to.x() - from.x()) * (stop.z() - from.z()) - (to.z() - from.z()) * (stop.x() - from.x());
    }

    private boolean hasLand() {
        final Path cache = Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30"));
        return Files.isRegularFile(cache.resolve("Copernicus_DSM_COG_10_N33_00_E107_00_DEM.tif")) && Files
                .isRegularFile(cache.resolve("Copernicus_DSM_COG_10_N34_00_E107_00_DEM.tif"));
    }

    private MapChecks checks(final MapWorks works) {
        return new MapChecks(works, asked -> standard.rules((RidgeRoad) asked));
    }

    @Test
    void theRampLiesAcrossTheCrestWithEitherWayOnItsOwnSide() {
        final Ramp ramp = roads.ramp();
        assertFalse(ramp.westward(false).at().heading() == ramp.westward(true).at().heading());
        final double way = Math.toRadians(ramp.way());
        for (final boolean westbound : new boolean[] {false, true}) {
            final End end = ramp.westward(westbound);
            final double right = (end.at().x() / 100 - ramp.x()) * Math.cos(way) - (end.at().z() / 100 - ramp.z())
                    * Math.sin(way);
            assertTrue(westbound ? right < -60 : right > 50, "" + right);
        }
    }
}
