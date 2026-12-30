package melons.innocent.demos.roads.ride;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Steering;
import melons.innocent.core.offroad.Drivetrain;
import melons.innocent.core.offroad.FromSheet;
import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Springs;
import melons.innocent.extended.seats.DriversEyes;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Group;
import melons.innocent.powertrain.mocks.MockUnit;
import melons.innocent.vehicles.driven.Behind;
import melons.innocent.vehicles.driven.Hauling;
import melons.innocent.vehicles.driven.Pushing;
import melons.innocent.vehicles.mocks.Parted;
import melons.innocent.vehicles.mocks.Proxy;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * A vehicle there is no model of yet, driven all the same: what is usual of its kind, and the mock made to that. Where
 * whoever drives it sits, how it is followed and what its keys ask of it are worked out from its sheet().
 *
 * <p>It is moved and heard by the engine its proxy has, through the gears behind that, till there is a made one for it.
 *
 * @param of    what stands in for it
 * @param parts its mock, put together
 */
record UsualVehicle(Proxy of, Parted parts) implements Driveable {

    private static final double CM = 100;
    private static final double G = 9.81;
    /**
     * How hard a key held asks it across at the most, as a share of its weight; and, with what it is let come
     * to, of what it stays upright and on its way at.
     */
    private static final double ASKS = 0.55;
    private static final double OF_THAT = 0.5;
    private static final double DARES = 0.6;
    /** With its middle of mass so far to one side, in metres, it has a sidecar. */
    private static final double ASIDE = 0.05;
    /** And is ridden so much nearer to tipping than others are driven, the sidecar's wheel let come up a little. */
    private static final double NEARER = 1.25;
    /** With one wheel ahead it is driven so much further from tipping: it goes over that all at once. */
    private static final double FURTHER = 0.75;

    /** What is usual of {@code kind}. */
    UsualVehicle(final Leaf<?> kind) {
        this(new Proxy(kind));
    }

    /** What {@code of} stands in for. */
    UsualVehicle(final Proxy of) {
        this(of, new Parted(of.mock()));
    }

    @Override
    public Leaf<?> kind() {
        return of.kind();
    }

    @Override
    public Sheet sheet() {
        return of.sheet();
    }

    @Override
    public Assembled built() {
        return parts.built();
    }

    @Override
    public OnShow shown() {
        return new MockSeen(parts).shown();
    }

    /** Without its windows, which no mock's are seen out of, and its rider's head, which nobody sees of their own. */
    @Override
    public OnShow within() {
        final OnShow all = shown();
        return new OnShow(all.finishes(), Set.of(Group.GLASS, Group.ROOF), all.madeOf());
    }

    @Override
    public AtWheels wheels() {
        return new MockAtWheels(parts.shapes());
    }

    private Carried.OnWheels on() {
        return (Carried.OnWheels) sheet().carried();
    }

    private MockUnit unit() {
        return of.engine().orElseThrow().unit();
    }

    /**
     * With one wheel driven, whoever rides it lets that push no harder than its sheet says; anything else may, and
     * spins its wheels. What flies is pushed by a propeller.
     */
    @Override
    public Optional<Drivetrain> drivetrain() {
        final Power power = sheet().power().orElseThrow();
        if (on().rotary().isPresent()) {
            return Optional.of(new Pushing(unit().engine().motor(), power.most() * sheet().weight().mass()));
        }
        final List<Axle> driven = on().axles().stream().filter(Axle::driven).toList();
        final boolean one = driven.stream().mapToInt(axle -> axle.across().size()).sum() == 1;
        return Optional.of(new Hauling(new Behind(unit(), driven.getLast().tyre().radius(), power.fastest(), one
                ? power.most() * sheet().weight().mass() : Double.POSITIVE_INFINITY)));
    }

    @Override
    public Drive drive() {
        return new WheelsTurned(drivetrain().orElseThrow());
    }

    @Override
    public Voices voices() {
        return new Voices(unit().engine().runs());
    }

    /** As a car's is, but no more than some of what it stays upright and on its way at. */
    @Override
    public Steering steering() {
        if (on().rotary().isPresent()) {
            return new Steering(ASKS, 0, 45, 0.5, 0.3, 2.5);
        }
        return new Steering(Math.min(ASKS, OF_THAT * stays()), 0.5, 45, 0.35, 0.6, 2.5);
    }

    /** How hard it is pushed across before it tips over or slides, whichever is first, as a share of its weight. */
    private double stays() {
        return Math.min(tips(), on().handling().grip());
    }

    /**
     * How hard it is pushed across before it tips over, as a share of its weight, were it stiff as a box: about its
     * wheels on one side; where its front axle rocks, about the middle of that and a back wheel; with a sidecar, about
     * the two wheels the sidecar is not beside. What leans does not.
     */
    private double tips() {
        if (on().leaning().isPresent()) {
            return Double.POSITIVE_INFINITY;
        }
        final double aside = Math.abs(new FromSheet(sheet()).build().middle().across());
        if (aside > ASIDE) {
            return NEARER * aside / sheet().weight().high();
        }
        final Axle front = on().axles().getFirst();
        if (front.across().size() == 1) {
            final double half = on().axles().getLast().track() / 2;
            return FURTHER * (1 - on().front()) * half * Math.cos(Math.atan(half / on().axles().getLast().behind()))
                    / sheet().weight().high();
        }
        final double before = front.springs().hung() == Springs.Hung.ROCKING ? 0 : front.track();
        return (on().front() * before + (1 - on().front()) * on().axles().getLast().track()) / 2 / sheet().weight()
                .high();
    }

    @Override
    public double dares() {
        return DARES * stays();
    }

    @Override
    public DriversEyes eyes() {
        return new DriversEyes(new Vec3(of.eyes().across(), of.eyes().up(), of.eyes().along()).times(CM));
    }

    @Override
    public double looked() {
        return 0.8 * sheet().most().up() * CM;
    }

    /** From further behind a longer one, and a higher. */
    @Override
    public double followed() {
        final double behind = -sheet().least().along();
        return (4.5 + behind + 0.8 * sheet().most().up()) * CM;
    }
}
