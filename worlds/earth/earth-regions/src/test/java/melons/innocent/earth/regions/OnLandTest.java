package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Relief;
import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.globe.Unmeasured;
import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Region;
import melons.innocent.earth.studies.Study;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Borders drawn roughly go where the land has what they follow, still meet there, and shut their regions in. */
class OnLandTest {

    private static final double DEGREE = Math.toRadians(1) * Spot.RADIUS_KM;

    private final Made made = new Made();
    private final Study drawn = made.study();
    private final OnLand land = new OnLand(drawn, made);

    private Border border(final Study study, final String name) {
        return study.borders().stream().filter(border -> border.name().equals(name)).findFirst().orElseThrow();
    }

    /** How far off the river a line is on the average, in kilometres. */
    private double offRiver(final Border border) {
        return new Drawn(border.line()).legs().stream().map(leg -> leg.at(0.5)).mapToDouble(spot -> Math.abs(spot
                .north() - made.river(spot.east())) * DEGREE).average().orElseThrow();
    }

    private double offFoot(final Border border) {
        return new Drawn(border.line()).legs().stream().map(leg -> leg.at(0.5)).mapToDouble(spot -> Math.abs(spot.east()
                - made.foot(spot.north())) * DEGREE).average().orElseThrow();
    }

    @Test
    void aRiverIsFollowed() {
        assertTrue(offRiver(border(land.study(), "river")) < 2.5, "off the river " + offRiver(border(land.study(),
                "river")));
    }

    @Test
    void theFootOfMountainsIsFollowed() {
        assertTrue(offFoot(border(drawn, "foot")) > 20);
        assertTrue(offFoot(border(land.study(), "foot")) < 6, "off the foot " + offFoot(border(land.study(), "foot")));
    }

    /** A hollow below the level of the sea that is shut in is land, and in the region it lies in. */
    @Test
    void aLowHollowIsNotTheSea() {
        final Spot hollow = new Spot(0, 11);
        final Relief low = new Relief() {

            @Override
            public double metres(final double north, final double east, final double apart) {
                return new Spot(north, east).km(hollow) < 20 ? -100 : made.metres(north, east, apart);
            }

            @Override
            public boolean known() {
                return true;
            }

            @Override
            public int finest() {
                return made.finest();
            }
        };
        final OnLand there = new OnLand(drawn, low);
        assertEquals("south plain", there.at(hollow).orElseThrow().name());
        assertEquals(List.of(), there.gaps());
    }

    /** Land shut in by borders that is no region's, as Korea is by China's rivers and the sea, stays no region's. */
    @Test
    void landTheStudyIsNotAboutIsLeftOut() {
        final List<Region> two = drawn.regions().stream().filter(region -> !region.name().equals("south plain"))
                .toList();
        final OnLand there = new OnLand(new Study("less", "nothing", drawn.middle(), drawn.wide(), drawn.borders(), two,
                List.of(), List.of()), made);
        assertTrue(there.at(new Spot(0, 11)).isEmpty());
        assertEquals("north plain", there.at(new Spot(2, 11)).orElseThrow().name());
    }

    /** An island far outside every border is looked at too, and is its region's as far as the sea. */
    @Test
    void anIslandBeyondTheBordersIsFound() {
        final Spot island = new Spot(1, 20);
        final Relief wide = new Relief() {

            @Override
            public double metres(final double north, final double east, final double apart) {
                final boolean sea = east > 14 && new Spot(north, east).km(island) > 30;
                return sea ? -100 : Math.max(10, made.metres(north, east, apart));
            }

            @Override
            public boolean known() {
                return true;
            }

            @Override
            public int finest() {
                return made.finest();
            }
        };
        final Region far = made.region("far", 1, 20);
        final OnLand there = new OnLand(new Study("with an island", "nothing", drawn.middle(), drawn.wide(), drawn
                .borders(), Stream.concat(drawn.regions().stream(), Stream.of(far)).toList(), List.of(), List.of()),
                wide);
        assertEquals("far", there.at(island).orElseThrow().name());
        assertEquals(List.of(), there.gaps());
        assertTrue(there.at(new Spot(1, 17)).isEmpty());
    }

    /** Islands with no border at all are filled, and one past 180 degrees is found from either side of it. */
    @Test
    void anIslandPastTheOtherSideIsFound() {
        final Spot one = new Spot(1, 179);
        final Spot other = new Spot(1, 181);
        final Relief islands = new Relief() {

            @Override
            public double metres(final double north, final double east, final double apart) {
                final Spot spot = new Spot(north, east);
                return Math.min(spot.km(one), spot.km(other)) > 30 ? -100 : 10;
            }

            @Override
            public boolean known() {
                return true;
            }

            @Override
            public int finest() {
                return made.finest();
            }
        };
        final OnLand there = new OnLand(new Study("islands", "nothing", new Spot(1, 180), 900, List.of(), List.of(made
                .region("one", 1, 179), made.region("other", 1, 181)), List.of(), List.of()), islands);
        assertEquals(List.of(), there.gaps());
        assertEquals("one", there.at(new Spot(1, 179.1)).orElseThrow().name());
        assertEquals("other", there.at(new Spot(1, -179.1)).orElseThrow().name());
        assertEquals("other", there.at(new Spot(1, 180.9)).orElseThrow().name());
        assertTrue(there.at(new Spot(1, -120)).isEmpty());
    }

    /** Where borders were drawn to meet they meet, wherever that is now. */
    @Test
    void bordersMeetStill() {
        final List<Spot> foot = border(land.study(), "foot").line();
        final List<Spot> edge = border(land.study(), "edge").line();
        assertTrue(foot.contains(border(land.study(), "river").line().getFirst()));
        assertTrue(edge.contains(foot.getFirst()));
        assertTrue(edge.contains(foot.getLast()));
        assertTrue(edge.contains(border(land.study(), "river").line().getLast()));
    }

    @Test
    void theRegionsAreShutIn() {
        assertEquals(List.of(), land.gaps());
        assertEquals("mountains", land.at(new Spot(1.5, 9.6)).map(Region::name).orElseThrow());
        assertEquals("north plain", land.at(new Spot(1.4, 11.5)).map(Region::name).orElseThrow());
        assertEquals("south plain", land.at(new Spot(0.5, 11.5)).map(Region::name).orElseThrow());
        assertTrue(land.at(new Spot(3, 10)).isEmpty());
        assertTrue(land.at(new Spot(40, 100)).isEmpty());
        assertEquals(0xff806040, land.colour(1.5, 9.6));
        assertEquals(0, land.colour(3, 10));
    }

    /** Without the river's border the two plains are one, and that is said. */
    @Test
    void aGapIsSaid() {
        final Study open = new Study("open", "", drawn.middle(), drawn.wide(), drawn.borders().subList(0, 2), drawn
                .regions(), List.of(), List.of());
        assertEquals(List.of("south plain and north plain run together"), new OnLand(open, made).gaps());
    }

    /** One that follows nothing that can be found is as it was drawn; an end all but at another border is on it. */
    @Test
    void whatFollowsNothingStaysButReaches() {
        final Border over = made.border("over", Follows.GRADUAL, 2, 11, 1.5, 11.2, 0.95, 11.3);
        final Study study = new Study("reaching", "", drawn.middle(), drawn.wide(), List.of(drawn.borders().get(0),
                drawn.borders().get(1), drawn.borders().get(2), over), drawn.regions(), List.of(), List.of());
        final Study fitted = new OnLand(study, made).study();
        final List<Spot> line = border(fitted, "over").line();
        assertEquals(over.line(), line.subList(0, 3));
        assertEquals(4, line.size());
        assertTrue(new Drawn(border(fitted, "river").line()).off(line.getLast()) < 0.01);
    }

    @Test
    void anEarthNotMeasuredIsNotFittedTo() {
        assertThrows(IllegalArgumentException.class, () -> new OnLand(drawn, new Unmeasured()));
    }
}
