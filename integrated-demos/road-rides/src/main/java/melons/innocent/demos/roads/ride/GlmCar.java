package melons.innocent.demos.roads.ride;

import com.example.fxsuite.avatar.sound.Engine;
import com.example.fxsuite.avatar.sound.Vehicle;
import java.util.Set;
import melons.innocent.core.driving.four.Car;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Assembly;
import melons.innocent.glm.engine.EngineRange;
import melons.innocent.glm.model.BodyFigures;
import melons.innocent.glm.model.EngineBay;
import melons.innocent.glm.model.Finishes;
import melons.innocent.glm.model.GlmPlatform;
import melons.innocent.glm.model.MadeOf;
import melons.innocent.glm.model.Proportions;

/**
 * The GLM large SUV as the road's car has it: put together as its test drive puts it, its V6 in its bay, seen in its
 * own finishes; its axles, wheels, length and width as its own figures say them, for the car's engine; and its
 * drivetrain, a V6's gearbox stepping as the old engine's sound steps one ({@link Geared}), in a vehicle of its weight
 * on its wheels, its gears and final drive a saloon's.
 *
 * @param built       it, put together
 * @param proportions its axles, wheels and tyres
 * @param body        its body's figures
 */
record GlmCar(Assembled built, Proportions proportions, BodyFigures body) {

    private static final double CM = 100;
    /** Its weight with its driver, as its test drive has it; its drag area and its gearing, estimates. */
    private static final double MASS = 2_100;
    private static final double TORQUE = 330;
    private static final double DRAG = 0.95;
    private static final double LAST = 3.6;

    GlmCar() {
        final Proportions proportions = new Proportions();
        final BodyFigures body = new BodyFigures();
        final EngineBay bay = new EngineRange().all().stream().filter(e -> e.name().equalsIgnoreCase("V6"))
                .findFirst().map(e -> new EngineBay(e, true)).orElse(null);
        this(new Assembly(new GlmPlatform(proportions, body, bay).platform()).assembled(), proportions, body);
    }

    /** How the car's engine knows it: its own wheelbase, track, length and width, the rest the engine's estimates. */
    Car car() {
        return new Car().framed(proportions.wheelbase() / CM, proportions.track() / CM).sized((body.nose()
                + proportions.wheelbase() + body.tail()) / CM, body.wide() / 2 / CM);
    }

    /** How far its middle of mass is behind its front axle, in centimetres. */
    double ahead() {
        return car().ahead() * CM;
    }

    /** How it is seen: in its own finishes, nothing hidden. */
    OnShow shown() {
        return new OnShow(new Finishes().coats(), Set.of(), new MadeOf());
    }

    /** Its drivetrain, as a vehicle the old engine's gearbox steps. */
    Vehicle vehicle() {
        return new Vehicle("GLM SUV", Engine.V6, MASS, TORQUE, new double[] {3.9, 2.3, 1.5, 1.15, 0.92, 0.75}, LAST,
                proportions.tyre() / CM, DRAG, 1.0, 0.3, 0, 0, 0, 0);
    }
}
