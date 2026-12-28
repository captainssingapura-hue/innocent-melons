package melons.innocent.rack.vehicles;

import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Vehicle;
import melons.innocent.frame.axles.Stood;
import melons.innocent.frame.driveline.Chassis;
import melons.innocent.frame.driveline.DrivenPickup;
import melons.innocent.frame.driveline.FrontDrive;
import melons.innocent.frame.driveline.RearDrive;
import melons.innocent.frame.driveline.TurningParts;
import melons.innocent.frame.pickup.axles.RollingFrame;
import melons.innocent.frame.pickup.axles.SprungOn;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.running.PickupAlone;
import melons.innocent.frame.running.PickupHaul;
import melons.innocent.frame.spec.Station;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Spinning;
import melons.innocent.parts.moving.Turns;
import melons.innocent.powertrain.alone.PowerUnit;
import melons.innocent.rack.loads.Axle;
import melons.innocent.rack.loads.Resting;
import melons.innocent.rack.loads.Weighed;
import melons.innocent.rack.spec.Foot;
import melons.innocent.rack.spec.Hold;
import melons.innocent.rack.spec.Stance;
import melons.innocent.rack.spec.Stand;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A pickup's chassis on the rack, light or heavy: on its four wheels, and held by its rails where they are level, under
 * the cab and behind the rear axle.
 *
 * @param made the chassis, made
 * @param unit what drives it, as figures and as it is heard
 */
public record PickupOnRack(Chassis.Made made, PowerUnit<?> unit) implements Running {

    /** Where the middle of what is in its bed is: ahead of the rear axle, and over the ground. */
    private static final double AHEAD = 19.4;
    private static final double HIGH = 110;

    /** One driven by what it comes with: the engine in the chassis, and the gearbox made for that. */
    public PickupOnRack(final Chassis.Made made) {
        this(made, new PickupAlone(made.chassis().engine()).unit());
    }

    private PickupFigures figures() {
        return new PickupFigures().of(made.chassis().frame().size());
    }

    private DrivenPickup driven() {
        return made.chassis().driven();
    }

    @Override
    public Stance stance() {
        final PickupFrame frame = made.chassis().frame();
        return new Stance("The " + frame.size().title().toLowerCase(Locale.ROOT), driven().rolling().wheels().stream()
                .map(this::foot).toList(),
                List.of(hold("front", frame, figures().frontHold()),
                        hold("rear", frame, figures().rearHold() - frame.wheelbase())));
    }

    @Override
    public Platform platform() {
        return made.platform();
    }

    @Override
    public Assembled assembled() {
        return made.assembled();
    }

    @Override
    public Posture posed(final Resting resting) {
        return driven().posed(wheels(resting, 0), wheels(resting, 1));
    }

    @Override
    public Vehicle vehicle() {
        return new PickupHaul(made.chassis().frame().size(), stance().feet().getLast().radius() / 100).hauler().empty();
    }

    @Override
    public PickupOnRack with(final PowerUnit<?> other) {
        return new PickupOnRack(made, other);
    }

    @Override
    public double air() {
        return figures().air();
    }

    /** The rear one always, the front one where the transfer case is told to. */
    @Override
    public boolean drives(final int axle, final Axles axles) {
        return axle > 0 || axles != Axles.REAR;
    }

    @Override
    public List<Spinning> spinning() {
        return new TurningParts(driven()).spinning();
    }

    @Override
    public Posture shafts(final Resting resting, final Turns turns) {
        return new TurningParts(driven()).shafts(wheels(resting, 0), wheels(resting, 1), turns);
    }

    /** What is in front stands with only the rear axle driven: the front wheels let go of their shafts. */
    @Override
    public Map<String, Double> speeds(final Turning turning) {
        final Map<String, Double> all = new LinkedHashMap<>();
        all.put(TurningParts.CRANK, turning.revs());
        all.put(TurningParts.FAN, driven().fans(turning.revs(), turning.fires()));
        all.put(RearDrive.SHAFT, turning.propeller());
        final boolean both = turning.axles() != Axles.REAR;
        all.put(FrontDrive.SHAFT, both ? turning.propeller() : 0);
        for (final String side : List.of("left front", "right front")) {
            all.put(side + TurningParts.INNER, both ? turning.wheels().get(side + " wheel") : 0);
        }
        return all;
    }

    private DrivenPickup.Wheels wheels(final Resting resting, final int axle) {
        return new DrivenPickup.Wheels(resting.left().get(axle).travel(), resting.right().get(axle).travel());
    }

    /** In its bed: its middle a little ahead of the rear axle, and as high as goods in a bed are. */
    @Override
    public Weighed.Cargo laden(final double kilograms) {
        return new Weighed.Cargo(kilograms, AHEAD - made.chassis().frame().size().wheelbase(), HIGH);
    }

    /** Each wheel's load is a real pickup's, so its springs are as they would be under one. */
    @Override
    public Weighed weighed() {
        final RollingFrame rolling = driven().rolling();
        final List<Foot> feet = stance().feet();
        final PickupFigures is = figures();
        final double rear = made.chassis().springs() == SprungOn.LEAVES ? is.live() : is.rearWheel();
        return new Weighed(List.of(new Axle(feet.getFirst().out(), feet.getFirst().along(), is.front(),
                is.frontWheel(), is.tyre(), rolling::frontSprings), new Axle(feet.getLast().out(),
                feet.getLast().along(), is.rear(), rear, is.tyre(), rolling.rear()::springing)), is.high());
    }

    private Foot foot(final Stood wheel) {
        return new Foot(wheel.name(), wheel.middle().x(), wheel.middle().z(), wheel.middle().y(), wheel.size().wide());
    }

    /** Under the rail {@code along}, as high as the lowest of it that the stand's jaw is under. */
    private Hold hold(final String name, final PickupFrame frame, final double along) {
        final Station across = frame.across().at(along);
        return new Hold(name, (across.near() + across.far()) / 2, along, Math.min(low(frame, along - Stand.LONG / 2),
                low(frame, along + Stand.LONG / 2)),
                across.far() - across.near());
    }

    private double low(final PickupFrame frame, final double along) {
        return frame.upright().at(along).near();
    }
}
