package melons.innocent.road.standard;

import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Which standard a road is built to: a made-up country's, sorting roads its own way; its province's, which changes one
 * thing of it and is otherwise it; the edition in force in the year said, whatever has come since; and the common
 * standard for whoever has none. And the common standard itself, answering for every class it knows.
 */
class StandardsTest {

    private static final double BANKED = 6;

    /** The country's classes: how many lanes a road has, and nothing else. */
    private sealed interface Melonian extends Requirement {

        /** A trunk road. */
        record Trunk(int lanes) implements Melonian {
        }
    }

    /** The country's standard, an edition of it. */
    private record Edition(Authority authority, Year from, double headroom) implements Standard<Melonian> {

        @Override
        public String name() {
            return "the country's, " + from;
        }

        @Override
        public Class<Melonian> knows() {
            return Melonian.class;
        }

        @Override
        public List<Melonian> every() {
            return List.of(new Melonian.Trunk(2), new Melonian.Trunk(4));
        }

        @Override
        public Rules rules(final Melonian asked) {
            final Rules like = new CommonStandard().rules(new CommonRoad.Highway(CommonRoad.Standing.NATIONAL,
                    CommonRoad.Highway.Speed.KMH_80));
            return switch (asked) {
                case Melonian.Trunk trunk -> like.with(new Room(headroom, like.room().corner(),
                        like.room().landing(), like.room().nose()));
            };
        }
    }

    private final Authority country = new Authority("the country", Optional.of(CommonStandard.ANYONE), Side.RIGHT);
    private final Authority province = new Authority("the province", Optional.of(country), Side.RIGHT);
    private final Edition first = new Edition(country, Year.of(2003), 450);
    private final Edition second = new Edition(country, Year.of(2014), 500);
    private final Amended<Melonian> provinces = new Amended<>("the province's", province, Year.of(2010), first,
            (asked, rules) -> rules.with(new Falls(rules.falls().steepest() + 1, rules.falls().camber(),
                    rules.falls().footway(), rules.falls().banking(), rules.falls().drained())));
    private final Standards standards = new Standards(List.of(new CommonStandard(), first, second, provinces));
    private final Melonian trunk = new Melonian.Trunk(2);

    @Test
    void theEditionInForceInTheYearSaid() {
        assertEquals(450, headroom(country, 2013));
        assertEquals(500, headroom(country, 2014));
        assertEquals(500, headroom(country, 2050));
        assertTrue(standards.rules(trunk, new Governed(country, Year.of(2002))).isEmpty());
    }

    @Test
    void aProvincesTheCountrysButForWhatItChanges() {
        final Rules ofProvince = standards.rules(trunk, new Governed(province, Year.of(2020))).orElseThrow();
        final Rules ofCountry = first.rules(trunk);
        assertEquals(ofCountry.falls().steepest() + 1, ofProvince.falls().steepest());
        assertEquals(ofCountry.with(ofProvince.falls()), ofProvince);
        // before its own it keeps to the country's
        assertEquals(first.rules(trunk), standards.rules(trunk, new Governed(province, Year.of(2009))).orElseThrow());
    }

    @Test
    void theCommonStandardForWhoeverHasNoneOfTheirOwn() {
        final CommonRoad lane = new CommonRoad.Lane(CommonRoad.Lane.Speed.KMH_30);
        assertEquals(new CommonStandard().rules(lane),
                standards.rules(lane, new Governed(province, Year.of(2020))).orElseThrow());
        assertTrue(standards.rules(trunk, new Governed(CommonStandard.ANYONE, Year.of(2020))).isEmpty());
    }

    @Test
    void noTwoEditionsInForceAtOnceNorOneMadeOverBeforeItIs() {
        assertThrows(IllegalArgumentException.class, () -> new Standards(List.of(first, new Edition(country,
                Year.of(2003), 480))));
        assertThrows(IllegalArgumentException.class, () -> new Amended<>("early", province, Year.of(2000), first,
                (asked, rules) -> rules));
    }

    @Test
    void theCommonStandardAnswersForEveryClassItKnows() {
        final CommonStandard common = new CommonStandard();
        assertEquals(3 + 4 * 4 + 3 * 4 + 4 + 3 + 1, common.every().size());
        assertEquals(common.every().size(), common.every().stream().distinct().count());
        for (final CommonRoad asked : common.every()) {
            final Rules rules = common.rules(asked);
            assertEquals(asked.speed(), rules.motion().speed());
            assertTrue(rules.falls().steepest() >= 3 && rules.falls().steepest() <= 14, asked.toString());
            assertTrue(rules.limits().land().or(0.0) > 0, asked.toString());
        }
        // a curve at 60 km/h, banked 6%, is 123 m round at the tightest
        assertEquals(12_300, common.rules(new CommonRoad.Highway(CommonRoad.Standing.COUNTY,
                CommonRoad.Highway.Speed.KMH_60)).motion().tightest(BANKED), 50);
    }

    @Test
    void fasterNeverSteeperNorMoreSharplyBent() {
        final CommonStandard common = new CommonStandard();
        for (final CommonRoad one : common.every()) {
            for (final CommonRoad other : common.every()) {
                if (one.getClass() == other.getClass() && one.speed() > other.speed() && alike(one, other)) {
                    final Rules fast = common.rules(one);
                    final Rules slow = common.rules(other);
                    assertTrue(fast.falls().steepest() <= slow.falls().steepest(), one + " " + other);
                    assertTrue(fast.motion().tightest(BANKED) > slow.motion().tightest(BANKED), one + " " + other);
                }
            }
        }
    }

    private boolean alike(final CommonRoad one, final CommonRoad other) {
        return !(one instanceof CommonRoad.Highway a && other instanceof CommonRoad.Highway b
                && a.standing() != b.standing()) && !(one instanceof CommonRoad.Street c
                && other instanceof CommonRoad.Street d && c.role() != d.role());
    }

    private double headroom(final Authority by, final int in) {
        return standards.rules(trunk, new Governed(by, Year.of(in))).orElseThrow().room().headroom();
    }
}
