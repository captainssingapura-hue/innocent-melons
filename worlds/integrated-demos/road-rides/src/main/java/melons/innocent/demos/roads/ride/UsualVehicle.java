package melons.innocent.demos.roads.ride;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.List;
import java.util.OptionalDouble;
import java.util.Set;
import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Steering;
import melons.innocent.core.offroad.FromSheet;
import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Springs;
import melons.innocent.core.vehicles.Tyre;
import com.example.fxsuite.existence.Vehicles;
import melons.innocent.extended.running.Road;
import melons.innocent.extended.running.Vehicle;
import melons.innocent.extended.running.Works;
import melons.innocent.extended.seats.DriversEyes;
import melons.innocent.frame.running.TruckUnit;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Group;
import melons.innocent.vehicles.mocks.Mock;
import melons.innocent.vehicles.mocks.Parted;
import melons.innocent.vehicles.mocks.Sheets;

/**
 * A vehicle there is no model of yet, driven all the same: what is usual of its kind, and the mock made to that. Where
 * whoever drives it sits, how it is followed and what its keys ask of it are worked out from its sheet.
 *
 * <p>It is heard by an engine of those there are, geared for how fast it goes: the truck's diesel in what is heavy, the
 * motorcycle's V twin in what is light. That engine moves nothing: what moves it is the power its sheet says.
 *
 * @param kind  which kind it is
 * @param sheet what is usual of that
 * @param parts its mock, put together
 */
record UsualVehicle(Leaf<?> kind, Sheet sheet, Parted parts) implements Driveable {

    private static final double CM = 100;
    private static final double G = 9.81;
    /** Heavier than this it has the truck's diesel, in kilograms. */
    private static final double HEAVY = 2_000;
    /** How many turns a minute that makes in its highest gear as the vehicle goes its fastest. */
    private static final double TURNS = 1_500;
    /** How much of what goes into the gearbox comes to the wheels; how hard its wheels roll, for each kilogram. */
    private static final double PASSES = 0.93;
    /**
     * How hard a key held asks it across at the most, as a share of its weight; and, with what it is let come
     * to, of what it stays upright and on its way at.
     */
    private static final double ASKS = 0.55;
    private static final double OF_THAT = 0.5;
    private static final double DARES = 0.6;
    /** How far its driver's eyes are under their roof, behind the glass and to the left in a wide cab, in metres. */
    private static final double UNDER = 0.65;
    private static final double BEHIND = 0.75;
    private static final double LEFT = 0.6;
    private static final double WIDE = 2;
    /** With its middle of mass so far to one side, in metres, it has a sidecar. */
    private static final double ASIDE = 0.05;
    /** And is ridden so much nearer to tipping than others are driven, the sidecar's wheel let come up a little. */
    private static final double NEARER = 1.25;

    /** What is usual of {@code kind}. */
    UsualVehicle(final Leaf<?> kind) {
        this(kind, new Sheets().of(kind));
    }

    private UsualVehicle(final Leaf<?> kind, final Sheet sheet) {
        this(kind, sheet, new Parted(new Mock(kind, sheet)));
    }

    @Override
    public Assembled built() {
        return parts.built();
    }

    @Override
    public OnShow shown() {
        return new MockSeen(parts).shown();
    }

    /** Without its windows, which no mock's are seen out of. */
    @Override
    public OnShow within() {
        final OnShow all = shown();
        return new OnShow(all.finishes(), Set.of(Group.GLASS), all.madeOf());
    }

    @Override
    public AtWheels wheels() {
        return new MockAtWheels(parts.shapes());
    }

    private boolean heavy() {
        return sheet.weight().mass() > HEAVY;
    }

    private Carried.OnWheels on() {
        return (Carried.OnWheels) sheet.carried();
    }

    @Override
    public Drive drive() {
        if (!heavy()) {
            return new Geared();
        }
        final Power power = sheet.power().orElseThrow();
        final double mass = sheet.weight().mass();
        final Tyre tyre = on().axles().getLast().tyre();
        final double wheel = power.fastest() / tyre.radius() * 60 / (2 * Math.PI);
        return new Powered(new Works(new Vehicle(OptionalDouble.of(TURNS / wheel), tyre.radius(), new Road(mass,
                power.drag(), power.rolling() * mass * G, on().handling().grip() * mass * G), on().handling().stops()
                        * mass, PASSES), new TruckUnit().unit().powertrain()));
    }

    @Override
    public Voices voices() {
        return heavy() ? new Voices(new TruckUnit().unit()) : new Voices();
    }

    /** As a car's is, but no more than some of what it stays upright and on its way at. */
    @Override
    public Steering steering() {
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
        final double aside = Math.abs(new FromSheet(sheet).build().middle().across());
        if (aside > ASIDE) {
            return NEARER * aside / sheet.weight().high();
        }
        final Axle front = on().axles().getFirst();
        final double before = front.springs().hung() == Springs.Hung.ROCKING ? 0 : front.track();
        return (on().front() * before + (1 - on().front()) * on().axles().getLast().track()) / 2 / sheet.weight()
                .high();
    }

    @Override
    public double dares() {
        return DARES * stays();
    }

    /** In its cab, or its rider's own. */
    @Override
    public DriversEyes eyes() {
        final Block in = first(Block.Sort.CABIN, Block.Sort.RIDER);
        final boolean cab = in.sort() == Block.Sort.CABIN;
        final double across = cab && in.most().across() - in.least().across() > WIDE ? -LEFT : 0;
        return new DriversEyes(new Vec3(across, in.most().up() - (cab ? UNDER : UNDER / 5), in.most().along() - (cab
                ? BEHIND : 0)).times(CM));
    }

    /** The first of its boxes of the first of {@code sorts} it has any of. */
    private Block first(final Block.Sort... sorts) {
        return List.of(sorts).stream().flatMap(sort -> sheet.blocks().stream().filter(block -> block.sort() == sort))
                .findFirst().orElseGet(sheet.blocks()::getFirst);
    }

    @Override
    public double looked() {
        return 0.8 * sheet.most().up() * CM;
    }

    /** From further behind a longer one, and a higher. */
    @Override
    public double followed() {
        final double behind = -sheet.least().along();
        return (4.5 + behind + 0.8 * sheet.most().up()) * CM;
    }
}
