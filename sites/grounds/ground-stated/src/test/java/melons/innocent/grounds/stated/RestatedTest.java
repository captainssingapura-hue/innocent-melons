package melons.innocent.grounds.stated;

import melons.innocent.building.mocks.Housing;
import melons.innocent.core.attributes.Source;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.climate.Climate;
import melons.innocent.grounds.climate.Here;
import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.climate.Month;
import melons.innocent.grounds.climate.Months;
import melons.innocent.grounds.climate.Perhaps;
import melons.innocent.grounds.climate.Working;
import melons.innocent.grounds.core.Ground;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.core.Woods;
import melons.innocent.grounds.real.Covering;
import melons.innocent.grounds.real.Settled;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** A slope from 1,000 m over the sea in the west up to 5,000 m in the east, stated otherwise. */
class RestatedTest {

    private static final double BASE = 1_000;

    private final Covering natural = new Covering(4_500, 3_500, 3_000);
    /** 20 degrees in July and 0 in January at 1,000 m, and 80 mm falling in every month. */
    private final Climes climes = new Climes(new Working(new Here(new Source.Usual(new Perhaps(new Climate(
            new Months(0, 20), 1_000, new Months(80, 80)))))), new Location(46, 12));

    /** By its lines, but for a meadow measured in its woods between 2,000 and 2,100 m, wet from 2,080 m up. */
    private final Heights slope = new Heights() {

        @Override
        public double high(final double across, final double along) {
            return across + 200_000;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            final double metres = BASE + high / 100;
            return metres > 2_000 && metres < 2_100 ? Ground.GRASS : natural.cover(metres, upward);
        }

        @Override
        public boolean wet(final double across, final double along, final double high, final double upward) {
            final double metres = BASE + high / 100;
            return metres > 2_080 && metres < 2_100;
        }

        @Override
        public Optional<Woods> woods() {
            return Optional.of(new Woods() {

                @Override
                public double over(final double across, final double along) {
                    return 1_500;
                }

                @Override
                public List<Grown> standing(final double across, final double along, final double reach,
                                            final DoubleBinaryOperator high) {
                    return List.of(tree(1_200), tree(2_000), tree(2_800));
                }

                @Override
                public List<Grown> low(final double across, final double along, final double reach,
                                       final DoubleBinaryOperator high) {
                    return List.of(low(2_000, Growing.UNDERGROWTH), low(2_800, Growing.UNDERGROWTH), low(1_200,
                            Growing.GRASS), low(2_800, Growing.GRASS));
                }

                private Grown low(final double metres, final Growing sort) {
                    return new Grown(RestatedTest.this.foot(metres), new Spot(0, 1, 0), 0, 1, sort);
                }
            });
        }
    };

    private Restated by(final Stated stated) {
        return new Restated(slope, BASE, natural, stated, () -> new Sea(slope::high, 400_000, 400_000, 5_000),
                new Snowed(() -> climes.of(stated), BASE, stated.raised(), new Settled(46)), new Seasoned(() -> climes
                        .of(stated), BASE, stated.raised()));
    }

    private Stated in(final int month) {
        return new Stated().month(Optional.of(new Month(month)));
    }

    /** Whether snow lies under the trees of level ground so many metres over the sea. */
    private boolean floored(final Stated stated, final double metres) {
        final double high = (metres - BASE) * 100;
        return by(stated).beneath(high - 200_000, 0, high, 1) == Ground.SNOW;
    }

    @Test
    void inJanuaryAMeadowIsUnderSnowAndAWoodIsStillAWoodWithSnowOnItsFloor() {
        assertEquals(Ground.SNOW, at(in(1), 2_050), "a meadow");
        assertEquals(Ground.FOREST, at(in(1), 2_500), "a wood, seen from over it");
        assertTrue(floored(in(1), 2_500));
        assertFalse(floored(new Stated(), 2_500), "no month is said");
    }

    @Test
    void inJulyItIsAsItIsOfItself() {
        for (double metres = 1_000; metres <= 3_400; metres += 50) {
            // so high the days are hardly over 5 degrees even now, and the grass is only coming up
            if (metres <= 3_000 || at(new Stated(), metres) != Ground.GRASS) {
                assertEquals(at(new Stated(), metres), at(in(7), metres), metres + " m");
            }
            assertFalse(floored(in(7), metres), metres + " m");
        }
    }

    @Test
    void theWarmerItIsTheHigherUpItsSnowBegins() {
        final double cold = begins(in(1).warmer(6));

        assertTrue(cold > 1_000 && cold < begins(in(1).warmer(9)), cold + " m");
    }

    private double begins(final Stated stated) {
        double metres = 1_000;
        while (at(stated, metres) != Ground.SNOW && !floored(stated, metres)) {
            metres += 25;
        }
        return metres;
    }

    @Test
    void noSnowLiesOnAFaceNorOnWaterNorUnderTheSea() {
        assertEquals(Ground.ROCK, by(in(1)).cover(0, 0, 200_000, 0.1));
        assertEquals(Ground.DRY_GRASS, at(in(1), 2_090), "it is wet there");
        assertNotEquals(Ground.SNOW, at(in(1).sea(Optional.of(1_500.0)), 1_400));
        assertFalse(floored(in(1).sea(Optional.of(1_500.0)), 1_400));
    }

    @Test
    void whatGrowsLowIsUnderTheSnowAndTheTreesAreNot() {
        final Woods woods = by(in(1)).woods().orElseThrow();

        assertEquals(List.of("GRASS " + foot(1_200)), woods.low(0, 0, 400_000, slope::high).stream().map(one -> one
                .sort() + " " + one.foot()).toList(), "low down is so little that so steep a slope keeps none");
        assertEquals(3, woods.standing(0, 0, 400_000, slope::high).size());
    }

    @Test
    void itsWoodsStandAsTheMonthHasThem() {
        assertTrue(by(in(1).fresh(20)).growing(List.of(tree(2_000))).getFirst().look().snowed());
    }

    /** What covers level ground so many metres over the sea. */
    private Ground at(final Stated stated, final double metres) {
        final double high = (metres - BASE) * 100;
        return by(stated).cover(high - 200_000, 0, high, 1);
    }

    @Test
    void withNothingStatedItIsAsItWas() {
        for (double metres = 1_000; metres <= 5_000; metres += 50) {
            assertEquals(natural.cover(metres, 1) == Ground.FOREST && metres > 2_000 && metres < 2_100 ? Ground.GRASS
                    : natural.cover(metres, 1), at(new Stated(), metres));
        }
    }

    @Test
    void underTheSeaIsItsBedAndTheClimateHasMovedUpWithIt() {
        final Stated flooded = new Stated().sea(Optional.of(1_500.0));

        assertEquals(Ground.SCREE, at(flooded, 1_400));
        assertEquals(Ground.FOREST, at(flooded, 4_000), "trees end 1,500 m further up");
        assertEquals(Ground.FOREST, at(flooded, 4_490), "and the snow that was there has gone");
        assertEquals(Ground.SNOW, at(flooded.follows(false), 4_600));
    }

    @Test
    void aTreeLineRaisedWoodsOnlyWhatWasOverIt() {
        final Stated raised = new Stated().trees(Optional.of(3_800.0));

        assertEquals(Ground.FOREST, at(raised, 3_700));
        assertEquals(Ground.SCREE, at(raised, 3_900));
        assertEquals(Ground.GRASS, at(raised, 2_050), "a meadow measured in the woods stays one");
        assertEquals(Ground.ROCK, by(raised).cover(70_000, 0, 270_000, 0.3), "nothing grows on a cliff");
    }

    @Test
    void aTreeLineLoweredLeavesMeadowOverIt() {
        final Stated lowered = new Stated().trees(Optional.of(2_500.0));

        assertEquals(Ground.GRASS, at(lowered, 2_600));
        assertEquals(Ground.FOREST, at(lowered, 2_400));
    }

    @Test
    void snowLiesFromItsLineUpAndNotOnCliffs() {
        final Stated snowed = new Stated().snow(Optional.of(2_000.0));

        assertEquals(Ground.SNOW, at(snowed, 2_050));
        assertEquals(Ground.FOREST, at(snowed, 1_950));
        assertEquals(Ground.ROCK, by(snowed).cover(0, 0, 200_000, 0.3));
    }

    @Test
    void snowRaisedMeltsToWhatWouldBeThere() {
        assertEquals(Ground.SCREE, at(new Stated().snow(Optional.of(4_900.0)), 4_600));
    }

    @Test
    void nothingStandsOrGrowsUnderTheSeaAndNoTreeOverItsLine() {
        final Restated flooded = by(new Stated().follows(false).sea(Optional.of(1_500.0)).trees(Optional.of(2_500.0)));

        assertEquals(List.of(house(1_800)), flooded.standing(List.of(house(1_200), house(1_800))));
        assertEquals(List.of(tree(2_000)), flooded.growing(List.of(tree(1_200), tree(2_000), tree(2_800))));
    }

    @Test
    void itsWoodsReachUpOnlyWhereTheyStandStill() {
        final Woods woods = by(new Stated().follows(false).sea(Optional.of(1_500.0)).trees(Optional.of(2_500.0)))
                .woods().orElseThrow();

        assertEquals(0, woods.over(foot(1_200).across(), 0), "under the sea");
        assertEquals(1_500, woods.over(foot(2_000).across(), 0));
        assertEquals(0, woods.over(foot(2_800).across(), 0), "over the line of trees");
        assertEquals(List.of(tree(2_000)), woods.standing(0, 0, 400_000, slope::high));
        assertEquals(List.of("UNDERGROWTH " + foot(2_000), "GRASS " + foot(2_800)), woods.low(0, 0, 400_000,
                slope::high).stream().map(one -> one.sort() + " " + one.foot()).toList(),
                "what is under trees goes with them, and grass stays");
    }

    private Spot foot(final double metres) {
        final double high = (metres - BASE) * 100;
        return new Spot(high - 200_000, high, 0);
    }

    private Housed house(final double metres) {
        return new Housed(foot(metres), 0, 1, Housing.COTTAGE);
    }

    private Grown tree(final double metres) {
        return new Grown(foot(metres), new Spot(0, 1, 0), 0, 1, Growing.CONIFER);
    }
}
