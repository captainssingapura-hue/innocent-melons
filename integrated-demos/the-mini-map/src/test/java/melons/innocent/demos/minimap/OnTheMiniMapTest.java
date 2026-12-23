package melons.innocent.demos.minimap;

import melons.innocent.core.motion.Spot;
import melons.innocent.demos.aotai.ValleyBase;
import melons.innocent.grounds.core.Still;
import melons.innocent.grounds.real.LandCover;
import melons.innocent.grounds.real.MappedWaters;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.roofs.Installed;
import melons.innocent.grounds.villages.Oblong;
import melons.innocent.grounds.works.Borne;
import melons.innocent.grounds.works.Opened;
import melons.innocent.grounds.works.Sited;
import melons.innocent.road.sections.MapChecks;
import melons.innocent.road.sections.MapWorks;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What is put on the mini map beside its houses, with no window: two rows of shops, three towers, a garden on a roof,
 * a pitch and a road, each sound by its own check and clear of the others and of the river; and figures that go about
 * them. Passed over where the data is not in the cache.
 */
class OnTheMiniMapTest {

    private static final double SPOTS = 100;

    @BeforeEach
    void theDataIsThere() {
        final Place valley = new ValleyBase().place();
        Assumptions.assumeTrue(new MappedWaters(valley).had() && new LandCover().had(valley.north(), valley.east()),
                "the valley's data is not in the cache");
    }

    @Test
    void everythingIsSoundByItsOwnCheck() {
        final MiniMap.Whole whole = new MiniMap().whole();
        final Opened opened = whole.walk().opened();
        final Sited sited = opened.composed().sited();
        assertEquals(5, sited.plots().size(), "two rows and three towers");
        for (final Sited.Plot plot : sited.plots()) {
            assertEquals(List.of(), new Borne(sited.bears(plot), sited.anchors(plot), sited.relief(), plot.site())
                    .problems(), plot.name() + " is borne");
        }
        assertEquals(List.of(), whole.walk().base().lettings().problems(whole.walk().base().kinds(), whole.walk()
                .base().composed().stream().map(Sited.Asked::building).toList()), "every letting is sound");
        assertTrue(whole.walk().base().lettings().all().stream().anyMatch(let -> let.address().equals(Centre.RESTAURANT)
                && let.storeys() == 2), "the restaurant is let on two storeys");
        final Installed garden = (Installed) opened.besides().get(1);
        assertEquals(List.of(), garden.install().problems(0, 0), "the garden fits the roof");
        assertEquals(List.of(), whole.laid().problems(), "the road is carried");
        assertEquals(List.of(), new MapChecks(new MapWorks(whole.laid().map()), any -> null).meeting(),
                "its sections meet");
    }

    @Test
    void whatIsPutOnTheMapStandsClearOfEverythingElseAndOfTheRiver() {
        final MiniMap.Whole whole = new MiniMap().whole();
        final Map<String, List<Oblong>> ground = whole.ground();
        ground.forEach((name, own) -> ground.forEach((other, theirs) -> {
            // the shops' paving comes up to the road's kerb, over where its banks would be; that is looked at below
            final boolean kerb = List.of(name, other).containsAll(List.of("the shops", "the road"));
            if (name.compareTo(other) < 0 && !kerb) {
                own.forEach(one -> theirs.forEach(two -> assertTrue(!one.meets(two, 0), name + " " + one + " and "
                        + other + " " + two)));
            }
        }));
        final List<Oblong> shops = ground.get("the shops");
        shops.forEach(row -> assertEquals(VillageRoad.HALF + 15, Math.abs(row.middle().along() - 100
                * VillageRoad.MIDDLE) - row.deep(), 1e-6, "paved to the kerb"));
        final List<Oblong> towers = ground.get("the towers");
        for (int one = 0; one < towers.size(); one++) {
            for (int two = one + 1; two < towers.size(); two++) {
                assertTrue(!towers.get(one).meets(towers.get(two), 500), "towers " + one + " and " + two);
            }
        }
        final List<Spot> wet = new Still(whole.walk().opened().composed().sited().relief()).waters().stream().flatMap(
                water -> water.pieces().stream()).flatMap(piece -> piece.corners().stream()).toList();
        assertTrue(wet.size() > 1_000, "the river is there: " + wet.size());
        ground.forEach((name, own) -> own.forEach(one -> wet.forEach(spot -> assertTrue(one.off(spot) > 0, name
                + " is in the water at " + spot))));
    }

    @Test
    void figuresGoAlongTheStreetIntoTheRestaurantUpItsStairAndAboutTheRoofGardenAndThePitch() {
        final MiniMap.Whole whole = new MiniMap().whole();
        final GoneAbout about = new GoneAbout(whole.walk());
        final double level = whole.walk().base().composed().getFirst().level().orElseThrow();
        for (final boolean dog : new boolean[] {false, true}) {
            final String down = dog ? "F;:0.8;" : "CONTROL:0.6;";
            final GoneAbout.Went street = about.went(dog, "-262,72.5,90,0.3", down + "W:5;@30:0.5;W:0.8;@-30:0.5;W:4",
                    "along the street");
            assertTrue(street.last().across() > -26_200 + 2_000, "along it: " + street.last());
            // in at the middle, along to the stair at the east end, and up that
            final double slower = dog ? 2.7 : 1;
            final GoneAbout.Went meal = about.went(dog, "-223.3,69,180,0.3", String.format(Locale.ROOT, "%s"
                    + "SHIFT+W:%.2f;:0.3;@-90:0.6;:0.2;SHIFT+W:%.2f;:0.3;@90:0.6;:0.2;SHIFT+W:%.2f;:0.4", down, 1.72
                            * slower, 1.68 * slower, (dog ? 10.5 : 3.4)), "into the restaurant and up its stair");
            assertEquals(level + 420, meal.last().up(), 2, "on its upper floor: " + meal.last());
            assertTrue(meal.in().getLast().filter(path -> path.thing().equals(Centre.RESTAURANT)).isPresent(),
                    "in it: " + meal.in().getLast());
            final GoneAbout.Went garden = about.went(dog, "-95,36,0,30", (dog ? "F;:3.5;" : "CONTROL:5;")
                    + "SHIFT+W:3;@120:1;SHIFT+W:4", "about the roof garden");
            assertTrue(garden.last().up() > 14_554 + 2_700, "on the roof: " + garden.last());
            final GoneAbout.Went pitch = about.went(dog, "-312,12,0,2.5", (dog ? "F;:1.5;" : "CONTROL:1;")
                    + "W:2;@170:1;W:2", "on the pitch");
            assertTrue(pitch.last().up() > 14_800, "on it: " + pitch.last());
            for (final GoneAbout.Went went : List.of(street, meal, garden, pitch)) {
                assertTrue(went.mean() < 1.5, "a step took " + went.mean());
            }
        }
    }
}
