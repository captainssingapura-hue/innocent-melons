package melons.innocent.demos.roads.ride;

import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.driving.four.Car;
import melons.innocent.core.driving.four.Wheels;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Tyre;
import melons.innocent.extended.running.Works;
import melons.innocent.extended.seats.DriversEyes;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.glm.model.BodyFigures;
import melons.innocent.glm.model.EngineBay;
import melons.innocent.glm.model.Finishes;
import melons.innocent.glm.model.GlmPlatform;
import melons.innocent.glm.model.MadeOf;
import melons.innocent.glm.model.Proportions;
import melons.innocent.glm.model.Santana;
import melons.innocent.glm.running.PlatformCar;
import melons.innocent.glm.testdrive.Wheeling;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.powertrain.alone.PowerUnit;
import melons.innocent.powertrain.petrol.EngineRange;
import melons.innocent.vehicles.mocks.Sheets;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * The GLM large SUV as the road's car has it: put together as its test drive puts it, its V6 in its bay, seen in its
 * own finishes; its axles, wheels, length and width as its own figures say them, for the car's engine; and what drives
 * it, by its own works ({@link Powered}): the engine and gearbox it comes with ({@link PlatformCar}) unless it is given
 * others, which it takes as it is.
 *
 * <p>Or, where the run says {@code -Dride.car=santana}, the retro saloon on the same platform ({@link Santana}), in
 * its own body and finishes, built as a fast saloon of its kind is: the platform's own V6, turbocharged, driving all
 * four wheels; lower and stiffer on its springs, its brakes larger. What neither states of itself, how high its middle
 * is, how its springs and brakes are, is estimated here.
 *
 * @param built       it, put together
 * @param proportions its axles, wheels and tyres
 * @param body        its body's figures
 * @param finishes    what it is seen in
 * @param saloon      whether it is the retro saloon, and not the large SUV
 * @param unit        its engine, and the gearbox behind it
 * @param sheet       its figures: its own wheelbase, track, tyres, length, width and height, its springs, brakes and
 *                    weight as estimated here, and what else is usual of its kind
 */
record GlmCar(Assembled built, Proportions proportions, BodyFigures body, Finishes finishes, boolean saloon,
              PowerUnit<?> unit, Sheet sheet) implements CarOnRoad {

    private static final double CM = 100;

    /** The car the run asks for: the retro saloon where {@code -Dride.car=santana}, else the large SUV. */
    GlmCar() {
        this("santana".equalsIgnoreCase(System.getProperty("ride.car", "")));
    }

    /** The retro saloon where {@code saloon}, else the large SUV, with what it comes with to drive it. */
    GlmCar(final boolean saloon) {
        this(saloon, (saloon ? PlatformCar.RETRO_SALOON : PlatformCar.LARGE_SUV).unit());
    }

    /** The same driven by {@code unit}; either with the platform's V6 seen in its bay. */
    GlmCar(final boolean saloon, final PowerUnit<?> unit) {
        final EngineBay bay = new EngineRange().all().stream().filter(e -> e.name().equalsIgnoreCase("V6"))
                .findFirst().map(e -> new EngineBay(e, true)).orElse(null);
        final Proportions proportions = saloon ? new Santana().proportions() : new Proportions();
        final BodyFigures body = saloon ? new Santana().figures() : new BodyFigures();
        final GlmPlatform platform = saloon ? new Santana().platform(bay) : new GlmPlatform(proportions, body, bay);
        this(new Assembly(platform.platform()).assembled(), proportions, body, saloon ? new Santana().finishes()
                : new Finishes(), saloon, unit, new Figured(proportions, body, saloon).sheet());
    }

    /**
     * Its figures put together.
     *
     * @param proportions its axles, wheels and tyres
     * @param body        its body's figures
     * @param saloon      whether it is the retro saloon
     */
    private record Figured(Proportions proportions, BodyFigures body, boolean saloon) {

        /** How low its body is over the road: the platform's own floor, estimated. */
        private static final double LOW = 0.2;

        Sheet sheet() {
            final Car of = saloon ? new Car(1_650, 0.52, 2.9, 1.6, 0.58, Wheels.ALL, 1.05, 0.12, 0.64, 11.5, 36_000,
                    34_000, 48_000, 30_000, 0.65, 4.9, Math.toRadians(36), 2, 6, 0.13, 0.9) : new Car();
            final Sheet usual = new Sheets().of(saloon ? new Vehicles.RoadCar() : new Vehicles.OffRoadCar());
            final double half = body.wide() / 2 / CM;
            return usual.taking(of.framed(proportions.wheelbase() / CM, proportions.track() / CM))
                    .on(List.of(new Tyre(proportions.tyre() / CM, proportions.width() / 1_000)))
                    .within(new Spot(-half, LOW, -(proportions.wheelbase() + body.tail()) / CM),
                            new Spot(half, body.roof() / CM, body.nose() / CM));
        }
    }

    @Override
    public Leaf<?> kind() {
        return saloon ? new Vehicles.RoadCar() : new Vehicles.OffRoadCar();
    }

    /** How it is seen: in its own finishes, nothing hidden. */
    @Override
    public OnShow shown() {
        return new OnShow(finishes, Set.of(), new MadeOf());
    }

    /** Its driver's eyes in its own frame, on its left: over the saloon's seat; in the SUV an estimate. */
    @Override
    public DriversEyes eyes() {
        return new DriversEyes(saloon ? new Santana().eyes() : new Vec3(-40, 128, -0.45 * proportions.wheelbase()));
    }

    /** How its wheels turn, and its steering wheel with them where it has one. */
    @Override
    public AtWheels wheels() {
        return new GlmAtWheels(new Wheeling(proportions, saloon ? Optional.of(new Santana().steering())
                : Optional.empty()));
    }

    /** Its drivetrain, the car standing and its engine idling. */
    @Override
    public Powered drive() {
        return new Powered(new Works((saloon ? PlatformCar.RETRO_SALOON : PlatformCar.LARGE_SUV).vehicle(),
                unit.powertrain()));
    }
}
