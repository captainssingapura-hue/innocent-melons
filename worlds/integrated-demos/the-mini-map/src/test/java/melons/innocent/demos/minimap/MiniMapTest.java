package melons.innocent.demos.minimap;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.demos.aotai.ValleyBase;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.growing.Grounds;
import melons.innocent.grounds.real.LandCover;
import melons.innocent.grounds.real.MappedWaters;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.villages.Home;
import melons.innocent.grounds.villages.Homes;
import melons.innocent.grounds.villages.Oblong;
import melons.innocent.grounds.villages.Village;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Opened;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The mini map with no window: a piece cut out of the valley and the same land there, a village's houses standing on
 * it, and figures that go about it, into its houses and up onto its roofs. Passed over where the data is not in the
 * cache.
 */
@Tag("slow")
class MiniMapTest {

    private static final double APART = 100;

    private final MiniMap map = new MiniMap();

    @BeforeEach
    void theDataIsThere() {
        final Place valley = new ValleyBase().place();
        Assumptions.assumeTrue(new MappedWaters(valley).had() && new LandCover().had(valley.north(), valley.east()),
                "the valley's data is not in the cache");
    }

    @Test
    void aPieceIsTheSameLandAsTheValleyThereAndAPieceOfItIsToo() {
        final RealLand valley = new RealLand(new ValleyBase().place(), List.of(), 5);
        final Heights whole = valley.shape();
        final Heights piece = map.cut().land(5).shape();
        final Heights smaller = map.cut().cut("a square of it", 250, -250, 500, 500).land(5).shape();
        final double east = 100 * map.cut().east();
        final double north = 100 * map.cut().north();
        for (double x = -20_000; x <= 20_000; x += 3_700) {
            for (double z = -20_000; z <= 20_000; z += 3_700) {
                final double high = whole.high(x + east + 25_000, z + north - 25_000);
                assertEquals(high, piece.high(x + 25_000, z - 25_000), 1e-6);
                assertEquals(high, smaller.high(x, z), 1e-6);
            }
        }
        assertTrue(map.cut().land(5).said().contains("highest point 12"), "its own highest and not the valley's: " + map
                .cut().land(5).said());
        final Relief small = map.cut().cut("a square of it", 250, -250, 500, 500).land(5).relief();
        final Relief large = map.cut().land(5).relief();
        final Set<String> there = large.heights().orElseThrow().grown(large::high).stream().filter(one -> Math.abs(one
                .foot().across() - 25_000) <= 25_000 && Math.abs(one.foot().along() + 25_000) <= 25_000).map(
                        one -> said(one, 25_000, -25_000)).collect(Collectors.toSet());
        final Set<String> here = small.heights().orElseThrow().grown(small::high).stream().map(one -> said(one, 0, 0))
                .collect(Collectors.toSet());
        assertTrue(here.size() > 1_000, "much grows on it: " + here.size());
        assertEquals(there, here, "and the very same things");
    }

    private String said(final Grown one, final double across, final double along) {
        return one.sort() + " " + Math.round(one.foot().across() - across) + " " + Math.round(one.foot().along()
                - along);
    }

    private Village village(final Opened opened) {
        return (Village) opened.besides().getFirst();
    }

    @Test
    void mostStandInsAreHousesNoneOverAnotherAndEachStandsOnTheLandAndNotOverItNorInIt() {
        final Opened opened = map.walk().opened();
        final Village village = village(opened);
        final Relief land = village.land();
        final List<Housed> standIns = land.heights().orElseThrow().houses(land::high);
        final Map<Homes.Came, Long> came = standIns.stream().collect(Collectors.groupingBy(village.homes()::came,
                Collectors.counting()));
        System.out.println("MINI MAP " + standIns.size() + " stand-ins: " + came);
        final List<Home> homes = village.homes().all();
        assertTrue(homes.size() > 400, "houses: " + homes.size());
        double shown = 0;
        double buried = 0;
        for (final Home home : homes) {
            final Oblongs ground = new Oblongs(home.plinth());
            final double top = home.stands().at().up() - 12;
            for (final Spot spot : ground.spots(APART)) {
                final double high = land.high(spot.across(), spot.along());
                shown = Math.max(shown, top - high);
                buried = Math.max(buried, high - top);
            }
            homes.stream().filter(other -> other != home && other.stands().at().minus(home.stands().at()).length()
                    < 3_000).forEach(other -> ground.spots(APART).forEach(spot -> assertTrue(other.ground().off(spot)
                            > 0, home.name() + " and " + other.name())));
        }
        System.out.printf("MINI MAP the most of a plinth that shows is %.0f cm, and the land comes over none by more"
                + " than %.1f%n", shown, buried);
        assertTrue(buried <= 0.5, "no house is in the land: " + buried);
        assertTrue(shown < 185, "nor stands higher over it than is let: " + shown);
    }

    @Test
    void whatStandsNearASpotIsWhatStandsThereOfAll() {
        final Homes homes = village(map.walk().opened()).homes();
        final Homes afresh = village(map.walk().opened()).homes();
        final Set<String> all = homes.all().stream().filter(home -> Math.abs(home.stands().at().across() + 19_000)
                <= 8_000 && Math.abs(home.stands().at().along() + 9_400) <= 8_000).map(Home::name).collect(Collectors
                        .toSet());
        final Set<String> near = afresh.near(-19_000, -9_400, 8_000).stream().map(Home::name).collect(Collectors
                .toSet());
        assertTrue(all.size() > 20);
        assertEquals(all, near);
    }

    @Test
    void nothingGrowsInAHouseNorOnWhatIsTakenForAnythingElseAndNoHouseStandsThere() {
        final MiniMap.Whole whole = map.whole();
        final Opened opened = whole.walk().opened();
        final Relief lived = opened.composed().sited().relief();
        final List<Home> homes = village(opened).homes().all();
        final List<Grown> all = lived.heights().orElseThrow().grown(lived::high);
        final List<Oblong> taken = whole.ground().values().stream().flatMap(List::stream).toList();
        homes.forEach(home -> taken.forEach(ground -> assertTrue(!home.ground().meets(ground, 0), home.name() + " on "
                + ground)));
        for (final Grown one : all) {
            final double off = homes.stream().mapToDouble(home -> home.ground().off(one.foot())).min().orElseThrow();
            assertTrue(off > (one.sort().tree() ? 249 : 0), one + " is " + off + " cm from a house");
        }
        final List<Grown> seen = opened.composed().blocks().all();
        final Grounds grounds = opened.composed().blocks().grounds();
        assertTrue(grounds.rounds().size() > whole.ground().size(), "the road, the shops, the towers and the pitch");
        // on what is built only what is low, on the sides of what is dug or banked up, and lying on them
        seen.forEach(one -> assertTrue(grounds.at(one.foot().across(), one.foot().along(), lived.natural(one.foot()
                .across(), one.foot().along())).map(Grounds.Owned::left).filter(left -> one.sort().tree() || left
                        .leans().isEmpty() || Math.abs(left.up() - one.foot().up()) > 1e-6).isEmpty(), one
                                + " grows on what is built"));
        assertTrue(seen.size() > 0.9 * all.size(), "but for that all is as it was: " + seen.size() + " of " + all
                .size());
        assertEquals(List.of(), lived.heights().orElseThrow().houses(lived::high), "and no stand-in is left");
        // and what is near a spot is the same
        final Set<String> near = new HashSet<>();
        lived.heights().orElseThrow().grown(-19_000, -9_400, 6_000, lived::high).forEach(one -> near.add(said(one, 0,
                0)));
        assertEquals(all.stream().filter(one -> Math.abs(one.foot().across() + 19_000) <= 6_000 && Math.abs(one.foot()
                .along() + 9_400) <= 6_000).map(one -> said(one, 0, 0)).collect(Collectors.toSet()), near);
    }

    @Test
    void theVillageIsOneThingWhoseHousesAreFoundByWhereTheyAreAndByName() {
        final BaseWalk walk = map.walk();
        final Opened opened = walk.opened();
        final Umbrella things = opened.setting().scene().thing(Village.NAME).umbrella();
        final Home home = village(opened).homes().all().getFirst();
        final Spot in = home.stands().outward(new Spot(0, 100, 0));
        assertEquals(List.of(home.name()), things.parts(new Bounds(in, in)));
        assertEquals(new Path(Village.NAME, home.name(), "house", "room 1 of storey 1"), opened.setting().scene().space(
                in).orElseThrow());
    }

    @Test
    void figuresGoIntoAHouseUpItsStairAndAboutTheVillageAndAStepIsCheap() {
        final BaseWalk walk = map.walk();
        final GoneAbout about = new GoneAbout(walk);
        final List<Home> homes = village(walk.opened()).homes().all().stream().filter(home -> Math.hypot(home.stands()
                .at().across() + 19_000, home.stands().at().along() + 9_400) < 25_000).toList();
        final Home low = homes.stream().filter(home -> home.kind() == 0).findFirst().orElseThrow();
        final Home high = homes.stream().filter(home -> home.kind() == 5).findFirst().orElseThrow();
        for (final boolean dog : new boolean[] {false, true}) {
            final String down = dog ? "F;:0.8;" : "CONTROL:0.6;";
            final GoneAbout.Went in = about.went(dog, about.at(low, 0, 900, 180, 20), down + "SHIFT+W:" + (dog ? 8 : 3)
                    + ";:0.5;SHIFT+W+@720:8", "into a timber house and round in it");
            assertTrue(in.in().getLast().filter(path -> path.toString().contains(low.name() + " / house / room 1"))
                    .isPresent(), "it is in the room: " + in.in().getLast());
            assertEquals(low.stands().at().up(), in.last().up(), 1, "on its floor");
            final GoneAbout.Went roof = about.went(dog, about.at(low, 200, 200, 180, 700), (dog ? "F;:1.5"
                    : "CONTROL:2.5") + ";SHIFT+W:0.6;:0.5", "on a roof");
            assertTrue(roof.last().up() > low.stands().at().up() + 300, "on its roof: " + roof.last());
            final GoneAbout.Went lane = about.went(dog, "-214.4,-17,-10,0.3", down
                    + "W:4.5;@-70:1;W:5;@100:1;W:6;@60:1;W:5", "running between the houses");
            assertTrue(lane.last().minus(lane.feet().getFirst()).length() > 1_500, "it gets about");
            for (final GoneAbout.Went went : List.of(in, roof, lane)) {
                assertTrue(went.mean() < 1.5, "a step took " + went.mean());
            }
        }
        // in at the door to near the back, to the right and up the stair along the left end, to the upper floor
        final GoneAbout.Went up = about.went(false, about.at(high, 0, 900, 180, 20), "CONTROL:0.6;SHIFT+W:3.65;@90:0.5"
                + ";:0.2;SHIFT+W:1.45;@90:0.5;:0.2;SHIFT+W:1.9;@90:0.5;SHIFT+W:1;:0.5", "up a stair");
        assertEquals(high.stands().at().up() + 300, up.last().up(), 2, "on the upper floor: " + up.last() + " in " + up
                .in().getLast());
    }
}
