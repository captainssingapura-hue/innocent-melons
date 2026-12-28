package melons.innocent.core.vehicles;

import melons.innocent.core.driving.balance.Bike;
import melons.innocent.core.driving.four.Car;
import melons.innocent.core.driving.four.Wheels;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An engine is given what it goes by from the sheet, and a sheet can take what an engine already goes by. */
class SheetTest {

    private final Samples samples = new Samples();

    @Test
    void theCarsEngineIsGivenItsFiguresFromTheSheet() {
        final Car car = samples.car(2.8).car().orElseThrow();
        assertEquals(1_800, car.mass());
        assertEquals(2.8, car.wheelbase(), 1e-12);
        assertEquals(1.6, car.track(), 1e-12);
        assertEquals(Wheels.REAR, car.driven());
        assertEquals(4.5, car.length(), 1e-12);
        assertEquals(0.9, car.reach(), 1e-12);
        assertEquals(30_000, car.springRear());
    }

    @Test
    void severalAxlesAtTheBackAreOneHalfwayBetweenThemAndAsStiffAsAll() {
        final Car car = samples.car(4, 5.2).car().orElseThrow();
        assertEquals(4.6, car.wheelbase(), 1e-12);
        assertEquals(60_000, car.springRear());
    }

    @Test
    void aSheetThatHasTakenACarsFiguresGivesThemBack() {
        final Car wanted = new Car().driving(Wheels.ALL);
        for (final Sheet sheet : List.of(samples.car(2.8), samples.car(4, 5.2))) {
            final Car given = sheet.taking(wanted).car().orElseThrow();
            assertEquals(wanted.driven(), given.driven());
            assertAlike(figures(wanted), figures(given));
        }
    }

    @Test
    void aFrontAxleWiderThanTheBackOnesStaysSo() {
        final Sheet sheet = samples.car(4, 5.2);
        final Carried.OnWheels on = (Carried.OnWheels) sheet.carried();
        final Axle front = new Axle(0, 2, on.axles().getFirst().tyre(), on.axles().getFirst().springs()).steered(0.6);
        final Sheet wider = new Sheet(sheet.weight(), on.with(List.of(front, on.axles().get(1), on.axles().get(2))),
                sheet.power(), sheet.blocks());
        final Sheet taken = wider.taking(new Car().framed(5, 1.52));
        final List<Axle> axles = ((Carried.OnWheels) taken.carried()).axles();
        assertEquals(1.9, axles.getFirst().track(), 1e-9);
        assertEquals(1.52, axles.getLast().track(), 1e-9);
        assertEquals(1.2, axles.getLast().behind() - axles.get(1).behind(), 1e-9, "as far apart as they were");
    }

    @Test
    void aSheetThatHasTakenAMotorcyclesFiguresGivesThemBack() {
        final Bike wanted = new Bike();
        final Bike given = samples.bike().taking(wanted).bike().orElseThrow();
        assertEquals(wanted.wheelbase(), given.wheelbase(), 1e-12);
        assertEquals(wanted.reach(), given.reach(), 1e-12);
        assertEquals(wanted.leans(), given.leans());
        assertEquals(wanted.quick(), given.quick());
        assertEquals(wanted.stops(), given.stops());
    }

    private double[] figures(final Car car) {
        return new double[] {car.mass(), car.high(), car.wheelbase(), car.track(), car.front(), car.grip(),
            car.sensitivity(), car.bias(), car.stops(), car.springFront(), car.springRear(), car.barFront(),
            car.barRear(), car.damped(), car.length(), car.lock(), car.balanced(), car.steered(), car.lag(),
            car.reach()};
    }

    private void assertAlike(final double[] wanted, final double[] given) {
        for (int figure = 0; figure < wanted.length; figure++) {
            assertEquals(wanted[figure], given[figure], 1e-9 * Math.max(1, Math.abs(wanted[figure])), "figure "
                    + figure);
        }
    }

    @Test
    void whatLeansIsForTheMotorcyclesEngineAndNotTheCars() {
        assertEquals(Optional.empty(), samples.bike().car());
        assertEquals(Optional.empty(), samples.car(2.8).bike());
        final Bike bike = samples.bike().bike().orElseThrow();
        assertEquals(1.5, bike.wheelbase(), 1e-12);
        assertEquals(0.4, bike.reach(), 1e-12);
    }

    @Test
    void whatHasNothingToSteerItselfByIsForNeither() {
        final Carried.OnWheels on = (Carried.OnWheels) samples.car(2.8).carried();
        final Sheet drawn = new Sheet(samples.car(2.8).weight(), on.with(on.axles().subList(1, 2)), Optional.empty(),
                samples.car(2.8).blocks());
        assertTrue(drawn.car().isEmpty() && drawn.bike().isEmpty());
    }

    @Test
    void ladenItIsHeavierAndHigherAndNothingElse() {
        final Car car = samples.car(2.8).laden().car().orElseThrow();
        assertEquals(2_400, car.mass());
        assertEquals(0.8, car.high());
        assertEquals(2.8, car.wheelbase(), 1e-12);
    }

    @Test
    void madeToReachSomewhereItsBoxesKeepTheirPlacesInIt() {
        final Sheet longer = samples.car(2.8).within(new Spot(-1, 0.5, -7.2), new Spot(1, 1.95, 1.8));
        assertEquals(new Spot(-1, 0.5, -7.2), longer.least());
        assertEquals(1.8, longer.most().along(), 1e-12);
        assertEquals(-1.6, longer.blocks().getLast().most().along(), 1e-12);
    }
}
