package melons.innocent.maps.aotai.road;

import melons.innocent.maps.aotai.AoTai;
import melons.innocent.maps.land.Profile;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.MapChecks;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The carriageways as far as they are specified, stretch by stretch: by themselves, and over the land. */
class RidgeRoadsTest {

    private final RidgeRoads roads = new RidgeRoads();
    private final RidgeStandard standard = new RidgeStandard();
    /** How many stretches there are, each ending at a ramp but the last, where the road turns back. */
    private final int many = roads.landings().size();

    @Test
    void nothingIsWrongWithWhatIsSpecified() {
        final MapWorks works = new MapWorks(roads.map());
        assertEquals(List.of(), checks(works).found());
        // one way there and back, gone through from its one end to its other
        assertEquals(1, works.entries().size());
        assertEquals(1, works.exits().size());
        assertEquals(1, works.courses(RidgeRoads.NAME).size());
        // a section to each stretch and each way round a ramp, one to each leg and hairpin, and one where it turns back
        final int winds = roads.windings().stream().mapToInt(one -> one.legs().size() + one.hairpins().size()).sum();
        final int together = (int) roads.ramps().stream().filter(Ramp::together).count() + winds;
        assertEquals(2 * many + 2 * (roads.ramps().size() + winds) - together + 1, roads.map().sections().size());
        // and what both go along as one road is gone twice, once each way
        assertEquals(roads.map().sections().size() + together, works.courses(RidgeRoads.NAME).getFirst().steps()
                .size());
    }

    @Test
    void aSectionIsTheRoadItWouldBeCutUpWhereverItChanges() {
        for (final boolean westbound : new boolean[] {false, true}) {
            for (final Trace trace : roads.along(westbound)) {
                final Works whole = trace.whole().works();
                final Trace.Cut cut = trace.cut(List.of(), new Owned.Owner.OfRoad(RidgeRoads.NAME));
                assertEquals(cut.out(), whole.out(Way.MAIN));
                for (final Owned one : cut.sections()) {
                    for (final Pose at : one.section().works().outline(10_000)) {
                        assertTrue(whole.heights(at.x(), at.z()).stream().anyMatch(up -> Math.abs(up - at.up()) < 1e-6),
                                one.section().name() + " at " + at);
                    }
                }
            }
        }
    }

    @Test
    void eachComesToItsRampsAsTheyHaveIt() {
        for (int k = 1; k <= many; k++) {
            final Landing landing = roads.landings().get(k - 1);
            meets(landing.westward(false), out(roads.trace(k, false)));
            meets(landing.westward(true), roads.trace(k, true).from());
            if (landing instanceof Joining joining) {
                meets(joining.eastward(false), roads.trace(k + 1, false).from());
                meets(joining.eastward(true), out(roads.trace(k + 1, true)));
            }
        }
    }

    private End out(final Trace way) {
        return way.cut(List.of(), new Owned.Owner.OfRoad(RidgeRoads.NAME)).out();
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
                ((PlainSection) one.section()).line().bends().forEach(bend -> assertTrue(Math.abs(bend.to()) <= 1
                        / 15_000.0, one.section().name())));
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
            roads.ramps().forEach(ramp -> assertTrue(Math.abs(ramp.slope(westbound)) <= 5));
        }
    }

    @Test
    void whatIsWrongIsFoundOrRefused() {
        final Carriageway east = roads.stretch(1, false);
        final Ramp ramp = roads.ramps().getFirst();
        // a corner moved aside so that there is no room to go round it; and the road raised by a tenth of its way
        final List<Carriageway.Place> moved = new ArrayList<>(east.corners());
        final Carriageway.Place next = moved.get(6);
        moved.set(5, new Carriageway.Place(next.x() + 10, next.z() + 60));
        final Carriageway sharp = new Carriageway(east.name(), false, east.begins(), 0, moved, east.before(), east
                .heights());
        assertThrows(IllegalArgumentException.class, () -> sharp.trace(Optional.empty(), ramp));
        final List<Carriageway.Height> raised = new ArrayList<>(east.heights());
        raised.set(20, new Carriageway.Height(raised.get(20).along(), raised.get(20).up() + 10));
        final Carriageway steep = new Carriageway(east.name(), false, east.begins(), 0, east.corners(), east.before(),
                raised);
        assertThrows(IllegalArgumentException.class, () -> steep.trace(Optional.empty(), ramp));
        // and one that begins at a ramp where there is none
        assertThrows(IllegalStateException.class, () -> roads.stretch(2, false).trace(Optional.empty(), ramp));
    }

    @Test
    void whatIsWrittenIsReadAsItWas() {
        for (final Carriageway way : stretches()) {
            assertEquals(way, new Written().told(new Written().text(way, "again"), way.name(), way.westbound()));
        }
    }

    private List<Carriageway> stretches() {
        return IntStream.rangeClosed(1, many).boxed().flatMap(k -> Stream.of(roads.stretch(k, false), roads.stretch(k,
                true))).toList();
    }

    @Test
    void overTheLandEachKeepsToItsSideOfTheCrestAndNearTheGround() {
        Assumptions.assumeTrue(hasLand(), "the elevation cache has not the files");
        final AoTai ridge = new AoTai();
        final OverLand over = new OverLand(ridge.chart().base().natural(), ridge.chart().base().called().datum());
        for (int k = 1; k <= many; k++) {
            for (final boolean westbound : new boolean[] {false, true}) {
                final Deck deck = over.deck((westbound ? "Westbound " : "Eastbound ") + k, List.of(roads.trace(k,
                        westbound)));
                // to the top of a winding road the westbound goes beside the eastbound, once it has come over the
                // crest; and from there it climbs on the land, which rises faster than it may
                final boolean beside = westbound && k > 1 && roads.landings().get(k - 2) instanceof Winding;
                final double crossed = beside ? deck.stops().stream().filter(stop -> left(ridge.crest(), stop) > 0)
                        .mapToDouble(Deck.Stop::gone).max().orElse(0) : Double.POSITIVE_INFINITY;
                for (final Deck.Stop stop : deck.stops()) {
                    final Profile.Stop crest = nearest(ridge.crest(), stop);
                    final double left = left(ridge.crest(), stop);
                    final boolean own = westbound ? left > 0 : left < 0;
                    assertTrue(own || stop.gone() > crossed || westbound && comesOver(stop), deck.name()
                            + " is over the crest at " + stop);
                    // but by a ramp: from the top of one it is some way to the mountain
                    final double ramp = Math.min(stop.gone(), deck.length() - stop.gone());
                    assertTrue(stop.up() - crest.metres() < 115 || ramp < 400, deck.name() + " is too high at " + stop);
                    // but before the first ramp, where the westbound comes over in a tunnel under the crest
                    final boolean under = westbound && k == 1 && stop.gone() < 1_100;
                    assertTrue(stop.over() > (under ? -60 : -30), deck.name() + " is too deep at " + stop);
                }
                // before the first ramp the westbound comes over under the crest, and is in it for half a kilometre
                final boolean dug = westbound && k == 1 || beside;
                assertTrue(deck.where(metres -> metres < Lines.CUT) < deck.length() / (dug ? 12 : 20));
                assertTrue(deck.where(metres -> metres > Lines.BRIDGED) > deck.length() / (beside ? 3 : 2));
            }
        }
    }

    /** Whether a place is by the end of one road for both ways, where the westbound comes over to the eastbound. */
    private boolean comesOver(final Deck.Stop stop) {
        return roads.landings().stream().filter(Joining.class::isInstance).map(Joining.class::cast).filter(
                Joining::together).flatMap(one -> Stream.of(one.westward(true), one.eastward(true))).anyMatch(end ->
                        Math.hypot(end.at().x() / 100 - stop.x(), end.at().z() / 100 - stop.z()) < 800);
    }

    private Profile.Stop nearest(final Profile crest, final Deck.Stop stop) {
        return crest.stops().stream().min(Comparator.comparingDouble(one -> Math.hypot(one.at().x() - stop.x(), one.at()
                .z() - stop.z()))).orElseThrow();
    }

    /** How far to the left of whoever goes east along the crest a place is, as to its sign. */
    private double left(final Profile crest, final Deck.Stop stop) {
        final int nearest = Math.clamp(crest.stops().indexOf(nearest(crest, stop)), 1, crest.stops().size() - 2);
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
    void aRampLiesAcrossTheCrestWithEitherWayOnItsOwnSide() {
        for (final Ramp ramp : roads.ramps()) {
            final double way = Math.toRadians(ramp.way());
            for (final boolean westbound : new boolean[] {false, true}) {
                for (final End end : List.of(ramp.westward(westbound), ramp.eastward(westbound))) {
                    final double right = (end.at().x() / 100 - ramp.x()) * Math.cos(way) - (end.at().z() / 100 - ramp
                            .z()) * Math.sin(way);
                    assertTrue(westbound && !ramp.together() ? right < -60 : right > 50, "" + right);
                }
            }
        }
    }

    @Test
    void itTurnsBackBelowTheTopAndShortOfIt() {
        final Turn turn = roads.turn();
        final Trace round = turn.turned("round");
        meets(turn.westward(false), round.from());
        meets(turn.westward(true), out(round));
        Assumptions.assumeTrue(hasLand(), "the elevation cache has not the files");
        final AoTai ridge = new AoTai();
        final Profile.Stop top = ridge.crest().stops().getLast();
        final Deck deck = new OverLand(ridge.chart().base().natural(), ridge.chart().base().called().datum()).deck(
                "round", List.of(round));
        for (final Deck.Stop stop : deck.stops()) {
            assertTrue(Math.hypot(stop.x() - top.at().x(), stop.z() - top.at().z()) > 200, "too near the top: " + stop);
            assertTrue(stop.up() < top.metres() - 9, "too high by the top: " + stop);
            assertTrue(stop.over() > 2, "in the ground: " + stop);
        }
    }
}
