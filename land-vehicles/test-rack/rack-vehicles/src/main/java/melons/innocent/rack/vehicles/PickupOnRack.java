package melons.innocent.rack.vehicles;

import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Works;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Spinning;
import melons.innocent.extended.travel.Turns;
import melons.innocent.frame.axles.RollingFrame;
import melons.innocent.frame.axles.SprungOn;
import melons.innocent.frame.axles.Stood;
import melons.innocent.frame.driveline.Chassis;
import melons.innocent.frame.driveline.DrivenFrame;
import melons.innocent.frame.driveline.FrontDrive;
import melons.innocent.frame.driveline.RearDrive;
import melons.innocent.frame.driveline.TurningParts;
import melons.innocent.frame.running.PickupVoice;
import melons.innocent.frame.running.PickupWorks;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.frame.spec.Station;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Platform;
import melons.innocent.rack.loads.Axle;
import melons.innocent.rack.loads.Resting;
import melons.innocent.rack.loads.Weighed;
import melons.innocent.rack.spec.Foot;
import melons.innocent.rack.spec.Hold;
import melons.innocent.rack.spec.Stance;
import melons.innocent.sound.voices.PistonSpec;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The light pickup's chassis on the rack: on its four wheels, and held by its rails where they are level, under the
 * cab and between the crossmembers the spare wheel hangs from.
 *
 * @param made the chassis, made
 */
public record PickupOnRack(Chassis.Made made) implements Running {

    /** Where the front stands hold, clear of where the rail's pieces lap; and the rear ones, behind the rear axle. */
    private static final double FRONT = -145;
    private static final double REAR = -57;
    /**
     * What each wheel carries, the whole truck empty: a comparable pickup's, as its maker's layout book has it, with a
     * cab for five, a 6.5 ft bed and both axles driven: 2,945 lb in front and 1,969 lb behind.
     */
    private static final double FRONT_CARRIES = 668;
    private static final double REAR_CARRIES = 447;
    /** What goes up and down with a wheel, or with half a live axle; a tyre's stiffness; how high the body's middle. */
    private static final double FRONT_WHEEL = 60;
    private static final double REAR_WHEEL = 60;
    private static final double LIVE = 100;
    private static final double TYRE = 2_600;
    private static final double HIGH = 80;
    /** How much air it pushes, as a crew cab pickup does: an estimate. How fast its radiator's fans turn. */
    private static final double AIR = 1.35;
    private static final double FANS = 2_100;

    @Override
    public Stance stance() {
        final PickupFrame frame = made.chassis().frame();
        return new Stance("The light pickup", made.chassis().driven().rolling().wheels().stream()
                .map(this::foot).toList(),
                List.of(hold("front", frame, FRONT), hold("rear", frame, REAR - frame.wheelbase())));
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
        return made.chassis().driven().posed(wheels(resting, 0), wheels(resting, 1));
    }

    @Override
    public Works works() {
        return new PickupWorks(made.chassis().engine(), stance().feet().getLast().radius() / 100).works();
    }

    @Override
    public PistonSpec voice() {
        return new PickupVoice(made.chassis().engine()).spec();
    }

    @Override
    public double air() {
        return AIR;
    }

    /** The rear one always, the front one where the transfer case is told to. */
    @Override
    public boolean drives(final int axle, final Axles axles) {
        return axle > 0 || axles != Axles.REAR;
    }

    @Override
    public List<Spinning> spinning() {
        return new TurningParts(made.chassis().driven()).spinning();
    }

    @Override
    public Posture shafts(final Resting resting, final Turns turns) {
        return new TurningParts(made.chassis().driven()).shafts(wheels(resting, 1), turns);
    }

    /** Its front shaft stands with only the rear axle driven: the front wheels let go of theirs. */
    @Override
    public Map<String, Double> speeds(final Turning turning) {
        final Map<String, Double> all = new LinkedHashMap<>();
        all.put(TurningParts.CRANK, turning.revs());
        all.put(TurningParts.FAN, turning.fires() ? FANS : 0);
        all.put(RearDrive.SHAFT, turning.propeller());
        all.put(FrontDrive.SHAFT, turning.axles() == Axles.REAR ? 0 : turning.propeller());
        return all;
    }

    private DrivenFrame.Wheels wheels(final Resting resting, final int axle) {
        return new DrivenFrame.Wheels(resting.left().get(axle).travel(), resting.right().get(axle).travel());
    }

    /** Each wheel's load is a real pickup's, so its springs are as they would be under one; the rest are estimates. */
    @Override
    public Weighed weighed() {
        final RollingFrame rolling = made.chassis().driven().rolling();
        final List<Foot> feet = stance().feet();
        final double rear = made.chassis().springs() == SprungOn.LEAVES ? LIVE : REAR_WHEEL;
        return new Weighed(List.of(new Axle(feet.getFirst().out(), feet.getFirst().along(), FRONT_CARRIES, FRONT_WHEEL,
                TYRE, rolling::frontSprings), new Axle(feet.getLast().out(), feet.getLast().along(), REAR_CARRIES, rear,
                TYRE, rolling.rear()::springing)), HIGH);
    }

    private Foot foot(final Stood wheel) {
        return new Foot(wheel.name(), wheel.middle().x(), wheel.middle().z(), wheel.middle().y(), wheel.size().wide());
    }

    /** Under the rail {@code along}. */
    private Hold hold(final String name, final PickupFrame frame, final double along) {
        final Station across = frame.across().at(along);
        return new Hold(name, (across.near() + across.far()) / 2, along, frame.upright().at(along).near(),
                across.far() - across.near());
    }
}
