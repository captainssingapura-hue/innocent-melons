package melons.innocent.demos.roads.ride;

import com.example.fxsuite.avatar.sound.Engine;
import com.example.fxsuite.avatar.sound.Turbo;
import com.example.fxsuite.avatar.sound.Vehicle;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.Optional;
import java.util.Set;
import melons.innocent.core.driving.four.Car;
import melons.innocent.core.driving.four.Wheels;
import melons.innocent.extended.seats.DriversEyes;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.glm.model.BodyFigures;
import melons.innocent.glm.model.EngineBay;
import melons.innocent.glm.model.Finishes;
import melons.innocent.glm.model.GlmPlatform;
import melons.innocent.glm.model.MadeOf;
import melons.innocent.glm.model.Proportions;
import melons.innocent.glm.model.Santana;
import melons.innocent.glm.testdrive.Wheeling;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.powertrain.petrol.EngineRange;

/**
 * The GLM large SUV as the road's car has it: put together as its test drive puts it, its V6 in its bay, seen in its
 * own finishes; its axles, wheels, length and width as its own figures say them, for the car's engine; and its
 * drivetrain, a V6's gearbox stepping as the old engine's sound steps one ({@link Geared}), in a vehicle of its weight
 * on its wheels, its gears and final drive a saloon's.
 *
 * <p>Or, where the run says {@code -Dride.car=santana}, the retro saloon on the same platform ({@link Santana}), in
 * its own body and finishes, built as a fast saloon of its kind is: the platform's own V6, turbocharged, driving all
 * four wheels through six gears; lower and stiffer on its springs, its brakes larger. What neither states of itself,
 * how heavy it is, how high its middle, how its springs and brakes are, is estimated here.
 *
 * @param built       it, put together
 * @param proportions its axles, wheels and tyres
 * @param body        its body's figures
 * @param finishes    what it is seen in
 * @param saloon      whether it is the retro saloon, and not the large SUV
 */
record GlmCar(Assembled built, Proportions proportions, BodyFigures body, Finishes finishes, boolean saloon) {

    private static final double CM = 100;
    /** Its weight with its driver, as its test drive has it; its drag area and its gearing, estimates. */
    private static final double MASS = 2_100;
    private static final double TORQUE = 330;
    private static final double DRAG = 0.95;
    private static final double LAST = 3.6;

    /** The car the run asks for: the retro saloon where {@code -Dride.car=santana}, else the large SUV. */
    GlmCar() {
        this("santana".equalsIgnoreCase(System.getProperty("ride.car", "")));
    }

    /** The retro saloon where {@code saloon}, else the large SUV; either with the platform's V6 in its bay. */
    GlmCar(final boolean saloon) {
        final EngineBay bay = new EngineRange().all().stream().filter(e -> e.name().equalsIgnoreCase("V6"))
                .findFirst().map(e -> new EngineBay(e, true)).orElse(null);
        final Proportions proportions = saloon ? new Santana().proportions() : new Proportions();
        final BodyFigures body = saloon ? new Santana().figures() : new BodyFigures();
        final GlmPlatform platform = saloon ? new Santana().platform(bay) : new GlmPlatform(proportions, body, bay);
        this(new Assembly(platform.platform()).assembled(), proportions, body, saloon ? new Santana().finishes()
                : new Finishes(), saloon);
    }

    /** How the car's engine knows it: its own wheelbase, track, length and width, the rest the engine's estimates. */
    Car car() {
        final Car of = saloon ? new Car(1_650, 0.52, 2.9, 1.6, 0.58, Wheels.ALL, 1.05, 0.12, 0.64, 11.5, 36_000,
                34_000, 48_000, 30_000, 0.65, 4.9, Math.toRadians(36), 2, 6, 0.13, 0.9) : new Car();
        return of.framed(proportions.wheelbase() / CM, proportions.track() / CM).sized((body.nose()
                + proportions.wheelbase() + body.tail()) / CM, body.wide() / 2 / CM);
    }

    /** How far its middle of mass is behind its front axle, in centimetres. */
    double ahead() {
        return car().ahead() * CM;
    }

    /** How it is seen: in its own finishes, nothing hidden. */
    OnShow shown() {
        return new OnShow(finishes, Set.of(), new MadeOf());
    }

    /** Its driver's eyes in its own frame, on its left: over the saloon's seat; in the SUV an estimate. */
    DriversEyes eyes() {
        return new DriversEyes(saloon ? new Santana().eyes() : new Vec3(-40, 128, -0.45 * proportions.wheelbase()));
    }

    /** How its wheels turn, and its steering wheel with them where it has one. */
    Wheeling wheeling() {
        return new Wheeling(proportions, saloon ? Optional.of(new Santana().steering()) : Optional.empty());
    }

    /** Its drivetrain, as a vehicle the old engine's gearbox steps. */
    Vehicle vehicle() {
        if (saloon) {
            return new Vehicle("GLM retro saloon", Engine.V6.with(Turbo.STANDARD), 1_650, 260, new double[] {3.5, 2.09,
                    1.48, 1.13, 0.92, 0.77}, 4.11, proportions.tyre() / CM, 0.7, 1.1, 0.22, 0, 0, 0, 0);
        }
        return new Vehicle("GLM SUV", Engine.V6, MASS, TORQUE, new double[] {3.9, 2.3, 1.5, 1.15, 0.92, 0.75}, LAST,
                proportions.tyre() / CM, DRAG, 1.0, 0.3, 0, 0, 0, 0);
    }
}
