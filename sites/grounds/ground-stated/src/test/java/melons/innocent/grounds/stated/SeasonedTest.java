package melons.innocent.grounds.stated;

import melons.innocent.grounds.climate.Climate;
import melons.innocent.grounds.climate.Here;
import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.climate.Month;
import melons.innocent.grounds.climate.Months;
import melons.innocent.grounds.climate.Perhaps;
import melons.innocent.grounds.climate.Working;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Grown;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.attributes.Source;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.plants.mocks.InLeaf;
import melons.innocent.plants.mocks.Look;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** How trees look by the month: about as in a high valley of the Alps, 16 degrees in July and -5 in January. */
class SeasonedTest {

    private static final double BASE = 1_000;

    private final Climes climes = new Climes(new Working(new Here(new Source.Usual(new Perhaps(new Climate(
            new Months(-5, 16), 1_250, new Months(50, 120)))))), new Location(46.7, 12.1));

    private Stated in(final int month) {
        return new Stated().month(Optional.of(new Month(month)));
    }

    private Grown tree(final Growing sort, final double metres, final double turned) {
        return new Grown(new Spot(0, (metres - BASE) * 100, 0), new Spot(0, 1, 0), turned, 1.2, sort);
    }

    private Grown now(final Stated stated, final Grown tree) {
        return new Seasoned(() -> climes.of(stated), BASE, stated.raised()).now(tree, 0);
    }

    private InLeaf leaf(final int month, final Growing sort) {
        return now(in(month), tree(sort, 1_600, 180)).look().leaf();
    }

    @Test
    void aLarchGoesThroughItsYear() {
        assertEquals(InLeaf.BARE, leaf(1, Growing.LARCH));
        assertEquals(InLeaf.OPENING, leaf(5, Growing.LARCH));
        assertEquals(InLeaf.FULL, leaf(7, Growing.LARCH));
        assertEquals(InLeaf.TURNING, leaf(10, Growing.LARCH));
        assertEquals(InLeaf.BARE, leaf(12, Growing.LARCH));
    }

    @Test
    void aSpruceIsGreenAllYear() {
        for (int month = 1; month <= Month.ALL; month++) {
            assertEquals(InLeaf.FULL, leaf(month, Growing.SPRUCE), "month " + month);
        }
    }

    @Test
    void withNoMonthAndInJulyItIsAsItWas() {
        final Grown larch = tree(Growing.LARCH, 1_600, 40);

        assertEquals(larch, now(new Stated(), larch));
        assertEquals(larch, now(new Stated().fresh(30), larch), "snow falls in no month in particular");
        assertEquals(larch, now(in(7), larch));
    }

    @Test
    void onlyItsLookIsAnother() {
        final Grown larch = tree(Growing.LARCH, 1_600, 40);

        assertEquals(larch, now(in(1).fresh(30), larch).looking(larch.look()));
    }

    @Test
    void onlyFreshSnowLiesOnATreeAndOnlyWhereItIsCold() {
        final Grown spruce = tree(Growing.SPRUCE, 1_600, 0);

        assertFalse(now(in(1), spruce).look().snowed());
        assertTrue(now(in(1).fresh(20), spruce).look().snowed());
        assertFalse(now(in(7).fresh(20), spruce).look().snowed());
    }

    @Test
    void aWoodTurnsTreeByTree() {
        final Set<Set<InLeaf>> looks = IntStream.rangeClosed(12, 24).mapToObj(high -> IntStream.range(0, 36).mapToObj(
                one -> now(in(5), tree(Growing.LARCH, high * 100, one * 10)).look().leaf()).collect(Collectors
                        .toSet())).collect(Collectors.toSet());

        assertTrue(looks.stream().anyMatch(these -> these.size() > 1), "at some height two looks are mixed: " + looks);
    }

    private Seasoned seasoned(final Stated stated) {
        return new Seasoned(() -> climes.of(stated), BASE, stated.raised());
    }

    private Ground grass(final int month) {
        return seasoned(in(month)).grass(60_000, () -> 0);
    }

    @Test
    void grassDriesByTheFrostsAndIsGreenAgainInSummer() {
        assertEquals(Ground.DRY_GRASS, grass(1));
        assertEquals(Ground.GRASS, grass(7));
        assertEquals(Ground.FADED_GRASS, grass(10));
        assertEquals(Ground.GRASS, seasoned(new Stated()).grass(60_000, () -> 0), "where no month is said");
    }

    @Test
    void grassInTheShadeIsDrySooner() {
        final Set<Ground> autumn = IntStream.rangeClosed(-26, 26).mapToObj(high -> seasoned(in(10)).grass(60_000,
                () -> high * 10)).collect(Collectors.toSet());
        assertTrue(autumn.size() > 1, "in autumn some of it is further on than the rest: " + autumn);
    }

    @Test
    void whatGrowsLowGoesWithTheGrassAndHasNoSnowOnIt() {
        final Grown grass = now(in(1).fresh(20), tree(Growing.GRASS, 1_600, 0));

        assertEquals(new Look(InLeaf.BARE, false), grass.look());
        assertEquals(tree(Growing.GRASS, 1_600, 0), now(in(7), tree(Growing.GRASS, 1_600, 0)));
    }

    @Test
    void aWoodsFloorIsLitterOnceItsUndergrowthHasDied() {
        assertEquals(Ground.LITTER, seasoned(in(1)).floor(60_000));
        assertEquals(Ground.FOREST, seasoned(in(7)).floor(60_000));
        assertEquals(Ground.FOREST, seasoned(new Stated()).floor(60_000));
    }

    @Test
    void aCropIsOnItsFieldInSummerAlone() {
        assertTrue(seasoned(in(7)).there(now(in(7), tree(Growing.MAIZE, 1_100, 0))));
        assertFalse(seasoned(in(1)).there(now(in(1), tree(Growing.MAIZE, 1_100, 0))));
        assertTrue(seasoned(new Stated()).there(tree(Growing.MAIZE, 1_100, 0)));
    }
}
