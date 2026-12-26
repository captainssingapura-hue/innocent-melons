package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import melons.innocent.core.driving.four.Car;
import melons.innocent.core.driving.four.Wheels;
import melons.innocent.glm.model.Santana;
import org.junit.jupiter.api.Test;

/**
 * The retro saloon as the road's car: on the same platform as the large SUV, in its own body, its wheels found as the
 * platform's are; lighter and lower, all its wheels driven, its brakes the stronger; its axles and its width its own
 * model's.
 */
class SantanaDrivenTest {

    private final GlmCar saloon = new GlmCar(true);
    private final GlmCar suv = new GlmCar(false);

    @Test
    void itIsTheSaloonInItsOwnBodyOnFourWheelsLighterAndLowerThanTheSuv() {
        final long tyres = saloon.built().placed().keySet().stream().filter(p -> p.part().name().equals("tyre"))
                .count();
        // the platform lists a wheel once for each axle, the other side its mirror
        assertEquals(new GlmCar(false).built().placed().keySet().stream().filter(p -> p.part().name().equals("tyre"))
                .count(), tyres, "its tyres are the platform's");
        assertTrue(saloon.built().placed().size() > suv.built().placed().size(), "it has a body the platform has not");
        final Car car = saloon.car();
        System.out.println(String.format(Locale.ROOT, "the saloon: %d parts (the SUV %d); wheelbase %.3f m, track"
                + " %.3f m, %.2f m long, %.2f m wide, %.0f kg", saloon.built().placed().size(), suv.built().placed()
                .size(), car.wheelbase(), car.track(), car.length(), 2 * car.reach(), car.mass()));
        assertTrue(car.mass() < suv.car().mass() && car.high() < suv.car().high());
        assertEquals(Wheels.ALL, car.driven());
        assertTrue(car.stops() > suv.car().stops() && car.grip() > suv.car().grip(), "it stops harder than the SUV");
        assertEquals(new Santana().proportions().wheelbase() / 100, car.wheelbase(), 1e-9);
        assertTrue(car.length() > car.wheelbase() && car.reach() > car.track() / 2, "its body is round its wheels");
        assertTrue(saloon.eyes().ahead().y() < suv.eyes().ahead().y(), "its driver sits lower");
    }

    @Test
    void theRunSaysWhichCarItIs() {
        System.setProperty("ride.car", "santana");
        try {
            assertTrue(new GlmCar().saloon());
        } finally {
            System.clearProperty("ride.car");
        }
        assertTrue(!new GlmCar().saloon());
    }
}
