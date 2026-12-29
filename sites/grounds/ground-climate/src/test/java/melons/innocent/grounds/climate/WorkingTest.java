package melons.innocent.grounds.climate;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Source;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What comes of what is said over a land. */
class WorkingTest {

    private final Climate mild = new Climate(new Months(-2, 26), 100, new Months(60, 60));
    private final Climate hard = new Climate(new Months(-12, 14), 100, new Months(60, 60));
    private final Here here = new Here(new Source.Usual(new Perhaps(mild)));
    private final Working working = new Working(here);
    private final Leaves leaves = new Leaves(new Location(40, 100));

    private Optional<Climate> climate(final Attribute attribute, final Leaves of) {
        return working.of(of).value(working.ask(attribute), Climate.class);
    }

    private Warmth warmth(final Leaves of) {
        return working.of(of).value(working.ask(here.warmth()), Warmth.class).orElseThrow();
    }

    private Snow snow(final Leaves of) {
        return working.of(of).value(working.ask(here.snow()), Snow.class).orElseThrow();
    }

    private Leaves in(final int month) {
        return leaves.with(new Season().month(), new Month(month));
    }

    @Test
    void theGlobesClimateGoesUnlessOneIsSaid() {
        assertEquals(Optional.of(mild), climate(here.climate(), leaves));
        assertEquals(Optional.of(hard), climate(here.climate(), leaves.with(here.said(), new Perhaps(hard))));
    }

    @Test
    void withNeitherItIsSaidWhatIsMissing() {
        final Working alone = new Working(new Here());
        final Resolved resolved = alone.of(leaves);
        assertEquals(1, resolved.problems().size());
        assertTrue(resolved.problems().getFirst().endsWith("there is none of [the climate as said of a place, the"
                + " climate by the globe of a place]"));
        assertTrue(alone.of(leaves.with(here.said(), new Perhaps(hard))).problems().isEmpty());
    }

    @Test
    void itIsJulyUnlessItIsSaid() {
        assertEquals(26, warmth(leaves).at(100), 1e-9);
        assertEquals(-2, warmth(in(1)).at(100), 1e-9);
        assertEquals(12, warmth(in(4)).at(100), 1e-9);
        assertEquals(-8.5, warmth(in(1)).at(1_100), 1e-9);
    }

    @Test
    void theShiftMovesWhicheverClimateItIs() {
        final Leaves shifted = leaves.with(new Shift().warmer(), new Warmer(3)).with(new Shift().wetter(),
                new Wetter(2));
        assertEquals(Optional.of(new Climate(new Months(1, 29), 100, new Months(120, 120))), climate(here.moved(),
                shifted));
        assertEquals(Optional.of(new Climate(new Months(-9, 17), 100, new Months(120, 120))), climate(here.moved(),
                shifted.with(here.said(), new Perhaps(hard))));
        assertEquals(Optional.of(mild), climate(here.climate(), shifted), "the climate itself stays");
    }

    @Test
    void snowComesInWinterAndGoesBySummer() {
        final double january = snow(in(1)).from().orElseThrow();
        final double july = snow(in(7)).from().orElseThrow();
        assertTrue(january < 1_000 && july > 3_000, january + ", " + july);
        assertTrue(snow(in(1).with(new Shift().warmer(), new Warmer(3))).from().orElseThrow() > january);
        assertTrue(snow(in(1).with(new Shift().wetter(), new Wetter(0.1))).at(1_500) < snow(in(1)).at(1_500));
    }

    @Test
    void whatHasJustFallenLiesOnlyWhereItIsColdEnough() {
        final Fresh fresh = new Fresh(20);
        final double more = snow(in(1).with(new Weather().fresh(), fresh)).at(2_000) - snow(in(1)).at(2_000);
        assertEquals(20, more, 1);
        assertEquals(0, snow(in(7).with(new Weather().fresh(), fresh)).at(100), 1e-9);
    }

    @Test
    void whatHasJustFallenIsToldApartFromWhatLay() {
        final Leaves winter = in(1);
        final Resolved none = working.of(winter);
        final Resolved fresh = working.of(winter.with(new Weather().fresh(), new Fresh(20)));
        assertEquals(0, none.value(working.ask(here.fallen()), Snow.class).orElseThrow().at(2_000), 1e-9);
        assertEquals(20, fresh.value(working.ask(here.fallen()), Snow.class).orElseThrow().at(2_000), 1);
    }

    @Test
    void howTheYearHasBeenGoesByTheClimateAsItIsShifted() {
        final YearSoFar may = working.of(in(5)).value(working.ask(here.soFar()), YearSoFar.class).orElseThrow();
        final YearSoFar warmer = working.of(in(5).with(new Shift().warmer(), new Warmer(3))).value(working.ask(here
                .soFar()), YearSoFar.class).orElseThrow();
        assertTrue(warmer.warmth().at(500) > may.warmth().at(500));
    }

    @Test
    void iceGoesByTheMonthAndByTheClimateAsItIsShifted() {
        final Ice january = ice(in(1));
        assertTrue(january.at(500, 3) > 0 && january.at(500, 3) > ice(in(1).with(new Shift().warmer(), new Warmer(2)))
                .at(500, 3));
        assertEquals(0, ice(in(7)).at(500, 3));
    }

    private Ice ice(final Leaves of) {
        return working.of(of).value(working.ask(here.ice()), Ice.class).orElseThrow();
    }

    @Test
    void whatComesOutTheSameIsEqual() {
        assertEquals(snow(in(1)), snow(in(1).with(here.said(), new Perhaps(mild))));
        assertNotEquals(snow(in(1)), snow(in(2)));
        final Leaves dry = leaves.with(new Shift().wetter(), new Wetter(0));
        assertEquals(snow(dry.with(new Season().month(), new Month(1))), snow(dry), "no snow is no snow in any month");
    }

    @Test
    void whyGoesDownToWhatWasSaid() {
        final String why = working.of(in(1)).why(working.ask(here.snow()));
        assertTrue(why.contains("the month of season here is Month[number=1], given"), why);
        assertTrue(why.contains("the climate as said of place here is nothing, as is usual"), why);
        assertEquals(List.of(), working.of(in(1)).problems());
    }
}
