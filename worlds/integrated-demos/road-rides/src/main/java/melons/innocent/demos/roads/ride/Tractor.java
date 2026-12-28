package melons.innocent.demos.roads.ride;

import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.List;
import java.util.Set;
import melons.innocent.bodyshop.fitted.BonnetOnTruck;
import melons.innocent.bodyshop.fitted.BumperOnTruck;
import melons.innocent.bodyshop.fitted.CabOnFrame;
import melons.innocent.bodyshop.fitted.StepsOnTruck;
import melons.innocent.bodyshop.spec.CabInside;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.core.driving.four.Car;
import melons.innocent.core.driving.four.Wheels;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.extended.controls.HandWheel;
import melons.innocent.extended.running.Vehicle;
import melons.innocent.extended.running.Works;
import melons.innocent.extended.seats.DriversEyes;
import melons.innocent.frame.running.TruckHaul;
import melons.innocent.frame.running.TruckUnit;
import melons.innocent.frame.truck.TruckChassis;
import melons.innocent.frame.truck.axles.TruckRiding;
import melons.innocent.frame.truck.spec.CabKind;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.glm.model.MadeOf;
import melons.innocent.parts.core.Assembled;
import melons.innocent.powertrain.alone.PowerUnit;
import melons.innocent.vehicles.mocks.Sheets;

/**
 * The road tractor by itself, its sleeper cab on and no trailer behind it, as the road's car has it: two pairs of
 * driven wheels at the back taken for one axle halfway between them, which is how the car's engine knows a car. What
 * is closed in, in its engine, its gearbox and its axles, is left out: nobody sees it from the road.
 *
 * <p>Where its axles are is its frame's to say, how heavy it is and how hard it stops its hauling model's. Estimated:
 * its middle of mass 1.15 m up, as on the rack; 55 in a hundred of its weight on the front, there being no trailer on
 * the back; tyres holding 0.7 of their load, as hard ones made to last do; its front springs as its leaves are made,
 * 204 kN a metre at the wheel, and 133 at the back, which is what the air has with so little on it; its driven axles
 * leaning little, as stiff as they are made, 1,140 kN m a radian; a lock of 38 degrees; and its turning following in
 * 0.25 s.
 *
 * @param frame   its frame
 * @param cell    its cab's safety cell
 * @param built   it, put together, as it is seen
 * @param cab     where its cab's own nought is
 * @param riding  it on its axles
 * @param vehicle all of it but what drives it
 * @param unit    its engine, and the gearbox behind it
 */
record Tractor(TruckFrame frame, SafetyCell cell, Assembled built, Vec3 cab, TruckRiding riding, Vehicle vehicle,
               PowerUnit<?> unit) implements CarOnRoad {

    private static final double CM = 100;
    private static final double LOCK = 38;
    /** How many times its steering wheel turns to its front wheels' once: about five turns from lock to lock. */
    private static final double GEARS = 23;
    /** How far its cab reaches either side, in metres, its mirrors not counted. */
    private static final double REACH = 1.25;

    /**
     * How low what hangs under its frame is, how high its cab's roof, and how far its bumper reaches ahead of its
     * frame, in metres: as it is made, measured.
     */
    private static final double LOW = 0.3;
    private static final double ROOF = 4;
    private static final double BUMPER = 0.48;

    /** The long one, with what it comes with to drive it. */
    Tractor() {
        this(new TruckFrame(TruckKind.TRACTOR).carrying(CabKind.SLEEPER));
    }

    private Tractor(final TruckFrame frame) {
        this(frame, new SafetyCell(frame.carries()), new TruckChassis(frame).made());
    }

    private Tractor(final TruckFrame frame, final SafetyCell cell, final TruckChassis.Made truck) {
        this(frame, cell, truck, new BonnetOnTruck(frame).on(new BumperOnTruck(frame).joined(new StepsOnTruck(frame)
                .joined(new CabOnFrame(frame).skinned().joined(truck.platform())))));
    }

    private Tractor(final TruckFrame frame, final SafetyCell cell, final TruckChassis.Made truck,
                    final Assembled whole) {
        this(frame, cell, new TractorLooks().seen(whole), new CabPlace(cell).in(whole), truck.truck().riding(),
                new TruckHaul().alone(), new TruckUnit().unit());
    }

    @Override
    public OnShow shown() {
        return new OnShow(new TractorLooks().finishes(built), Set.of(), new MadeOf());
    }

    @Override
    public Leaf<?> kind() {
        return new Vehicles.Truck();
    }

    @Override
    public Sheet sheet() {
        return new Sheets().of(kind()).taking(figures()).within(new Spot(-REACH, LOW,
                frame.back() / CM), new Spot(REACH, ROOF, frame.front() / CM + BUMPER));
    }

    private Car figures() {
        final List<Double> driven = frame.axles();
        final double wheelbase = -(driven.getFirst() + driven.getLast()) / 2;
        final double track = 2 * riding.middles().getLast().x();
        return new Car(vehicle.road().mass(), 1.15, wheelbase / CM, track / CM, 0.55, Wheels.REAR, 0.7, 0.1, 0.65,
                vehicle.brakes() / vehicle.road().mass(), 204_000, 133_000, 0, 1_140_000, 0.5,
                (frame.front() - frame.back()) / CM + BUMPER, Math.toRadians(LOCK), 2, 6, 0.25, REACH);
    }

    @Override
    public Powered drive() {
        return new Powered(new Works(vehicle, unit.powertrain()));
    }

    @Override
    public DriversEyes eyes() {
        final Place eye = new CabInside(cell).driver().eye().mirrored();
        return new DriversEyes(cab.plus(new Vec3(eye.across(), eye.up(), eye.along())));
    }

    @Override
    public AtWheels wheels() {
        final HandWheel its = new HandWheel(new CabInside(cell).steering(), GEARS).onTheLeft();
        return new TractorAtWheels(riding, new HandWheel(cab.plus(its.middle()), its.toward(), its.gears()));
    }

    @Override
    public double looked() {
        return 260;
    }

    @Override
    public double followed() {
        return 1_700;
    }
}
