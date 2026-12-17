package melons.innocent.lifts.spec;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Cars derived from shafts: the ones there are, worked backwards; doors by what there is room for; and what is refused.
 */
class DerivingTest {

    private Bank bank(final double wide, final double deep, final int cars, final double storey, final Stated stated) {
        return new Bank(new Shaft(wide, deep), IntStream.range(0, 12)
                .mapToObj(at -> new Landing(String.valueOf(at + 1), at * storey)).toList(), cars, stated);
    }

    @Test
    void republicPlazasShaftGivesTheCarItWasWorkedOutFrom() {
        final List<Deriving.Placed> lifts = new Deriving(bank(870, 230, 3, 465, new Stated())).lifts();
        assertEquals(3, lifts.size());
        assertEquals(260, lifts.getFirst().lift().car().wide(), 1e-9);
        assertEquals(210, lifts.getFirst().lift().car().deep(), 1e-9);
        assertEquals(List.of(-295.0, 0.0, 295.0), lifts.stream().map(Deriving.Placed::across).toList());
        assertEquals(new Doorway(0, 110, 210, Doors.PARTING), lifts.getFirst().lift().doorway());
    }

    @Test
    void twoCarsInAPointBlocksShaftHaveDoorsThatSlideToOneSide() {
        final Lift lift = new Deriving(bank(360, 210, 2, 280, new Stated())).lifts().getFirst().lift();
        assertEquals(152.5, lift.car().wide(), 1e-9);
        assertEquals(Doors.ONE_SIDE, lift.doorway().doors());
        assertTrue(lift.doorway().wide() > 95, lift.doorway() + "");
        assertTrue(lift.doorway().middle() + lift.doorway().wide() / 2 <= lift.car().wide() / 2 - Car.WALL + 1e-9);
    }

    @Test
    void whatIsStatedIsKeptAndWhatCannotBeIsRefusedInWords() {
        final Lift fast = new Deriving(bank(280, 230, 1, 465, new Stated(Optional.of(Doors.ONE_SIDE),
                Optional.of(600.0)))).lifts().getFirst().lift();
        assertEquals(600, fast.works().speed());
        assertEquals(Doors.ONE_SIDE, fast.doorway().doors());
        assertTrue(assertThrows(IllegalArgumentException.class, () -> new Deriving(bank(360, 210, 3, 280,
                new Stated())).lifts()).getMessage().contains("fewer cars"));
        assertTrue(assertThrows(IllegalArgumentException.class, () -> new Deriving(bank(360, 210, 2, 280,
                new Stated(Optional.of(Doors.PARTING), Optional.empty()))).lifts()).getMessage().contains("PARTING"));
        assertThrows(IllegalArgumentException.class, () -> new Deriving(bank(280, 230, 1, 190, new Stated())).lifts());
    }

    @Test
    void aCarIsNoHigherThanThereIsRoomForOverTheHighestLanding() {
        final List<Landing> landings = List.of(new Landing("1", 0), new Landing("2", 305));
        assertEquals(240, new Deriving(new Bank(new Shaft(280, 230), landings, 1, new Stated())).lifts().getFirst()
                .lift().car().high(), 1e-9);
        assertEquals(230, new Deriving(new Bank(new Shaft(280, 230, 240), landings, 1, new Stated())).lifts().getFirst()
                .lift().car().high(), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> new Deriving(new Bank(new Shaft(280, 230, 215), landings, 1,
                new Stated())).lifts());
    }

    @Test
    void theLiningGoesByWhatTheLiftsAreForUnlessItIsStated() {
        final Linings linings = new Linings();
        assertEquals(linings.plain(), lined(new Stated()));
        assertEquals(linings.plain(), lined(new Stated(Use.OFFICES)));
        assertEquals(linings.luxury(), lined(new Stated(Use.HOTEL)));
        assertEquals(linings.industrial(), lined(new Stated(Use.INDUSTRY)));
        assertEquals(linings.luxury(), lined(new Stated(Optional.empty(), Optional.empty(), Optional.of(Use.OFFICES),
                Optional.of(linings.luxury()))));
    }

    @Test
    void aLiningChangesNothingElseOfALift() {
        final Lift plain = new Deriving(bank(280, 230, 1, 400, new Stated())).lifts().getFirst().lift();
        final Lift rich = new Deriving(bank(280, 230, 1, 400, new Stated(Use.HOTEL))).lifts().getFirst().lift();
        assertEquals(new Lift(plain.shaft(), plain.landings(), plain.car(), plain.doorway(), plain.opening(),
                plain.works(), rich.lining()), rich);
    }

    private Lining lined(final Stated stated) {
        return new Deriving(bank(280, 230, 1, 400, stated)).lifts().getFirst().lift().lining();
    }

    @Test
    void aFloorIsFoundByItsNameHoweverItIsWritten() {
        final Lift lift = new Deriving(new Bank(new Shaft(200, 200), List.of(new Landing("B1", -300),
                new Landing("G", 0), new Landing("2", 400)), 1, new Stated())).lifts().getFirst().lift();
        assertEquals(OptionalInt.of(0), lift.named(" b1"));
        assertEquals(OptionalInt.empty(), lift.named("3"));
        assertEquals(700, lift.travel());
    }
}
