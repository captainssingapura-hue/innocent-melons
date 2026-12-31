package melons.innocent.demos.roads.ride;

import melons.innocent.parts.panels.DashboardSheet;
import melons.innocent.core.scene.Frame;
import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Steering;
import melons.innocent.core.flying.Craft;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.MovedBy;
import melons.innocent.core.flying.Jets;
import melons.innocent.core.flying.Pistons;
import melons.innocent.core.flying.Supply;
import melons.innocent.core.flying.Turbines;
import melons.innocent.core.free.Moves;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.offroad.Build;
import melons.innocent.core.offroad.Drivetrain;
import melons.innocent.core.offroad.FromSheet;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.onboard.Airstrip;
import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Blown;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.FanJet;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Handling;
import melons.innocent.core.vehicles.Hinge;
import melons.innocent.core.vehicles.Hung;
import melons.innocent.core.vehicles.Piston;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Springs;
import melons.innocent.core.vehicles.Tyre;
import melons.innocent.core.vehicles.Wing;
import melons.innocent.extended.seats.DriversEyes;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Group;
import melons.innocent.powertrain.mocks.MotorSheet;
import melons.innocent.sound.voices.AirFacts;
import melons.innocent.sound.voices.FanJetSpec;
import melons.innocent.sound.voices.GasTurbine;
import melons.innocent.sound.voices.RotorFacts;
import melons.innocent.sound.voices.RotorSpec;
import melons.innocent.vehicles.driven.Generating;
import melons.innocent.vehicles.mocks.Parted;
import melons.innocent.vehicles.mocks.Proxy;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/**
 * An aircraft with no wheels there is no model of yet, flown all the same: what is usual of its kind, and the mock made
 * to that.
 *
 * @param of    what stands in for it
 * @param parts its mock, put together
 * @param strips what an aeroplane is stood on, where there are any
 * @param parked whether an aeroplane is left standing where it is set down, for someone to come to
 */
record Aircraft(Proxy of, Parted parts, Strips strips, boolean parked) implements Driveable {

    private static final double CM = 100;
    /** How high over where it would be set down an aeroplane is begun, in metres. */
    private static final double OVER = 300;
    /** How thick a wheel would be that it might be set down on, in metres. */
    private static final double SMALL = 0.05;
    /** How many times further off than it is a helicopter's rotor is heard from, for each metre it reaches. */
    private static final double FAR = 17;
    /** And an aeroplane's propeller, which is louder than what turns it. */
    private static final double NEAR = 6.5;
    /** How many teeth of its gears meet for each turn of its large rotor, and of the one at its tail. */
    private static final int MAIN_TEETH = 228;
    private static final int TAIL_TEETH = 53;
    /** And how many times as loud as a small motor those are. */
    private static final double GEARS = 4;

    /** What is usual of {@code kind}. */
    Aircraft(final Leaf<?> kind) {
        this(new Proxy(kind));
    }

    /** What stands in for one. */
    Aircraft(final Proxy of) {
        this(of, new Parted(of.mock()), new Strips(), false);
    }

    /** One for one person on four rotors. */
    Aircraft() {
        this(new Vehicles.Multicopter());
    }

    /** The same, where there are those {@code strips}. */
    Aircraft among(final Strips other) {
        return new Aircraft(of, parts, other, parked);
    }

    /** The same, an aeroplane standing wherever it is set down, and neither lined up nor in the air. */
    Aircraft standing() {
        return new Aircraft(of, parts, strips, true);
    }

    @Override
    public Optional<Frame> lines(final Spot at) {
        return parked && sheet().carried() instanceof Carried.OnWings ? strips.nearest(at).map(way -> new Frame(strips
                .stands(way).times(CM), new Turn(new Spot(0, 1, 0), way.heading()))) : Optional.empty();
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

    @Override
    public OnShow within() {
        final OnShow all = shown();
        return new OnShow(all.finishes(), Set.of(Group.GLASS, Group.ROOF), all.madeOf());
    }

    /** Without whoever is drawn in it. */
    @Override
    public OnShow empty() {
        final OnShow all = shown();
        return new OnShow(all.finishes(), Set.of(Group.CREW, Group.ROOF), all.madeOf());
    }

    @Override
    public AtWheels wheels() {
        return new MockAtWheels(parts.shapes());
    }

    /** What stands in the air can carry something under it, but not what then flies on its wings, nor what gas holds
     * up. */
    @Override
    public boolean hooks() {
        return open() > 0 && switch (sheet().carried()) {
            case Carried.ByRotors by -> false;
            case Carried.ByGas by -> false;
            default -> true;
        };
    }

    @Override
    public double open() {
        final Craft craft = new melons.innocent.core.flying.FromSheet(sheet()).craft();
        return craft.by() instanceof MovedBy.Winged ? 0 : craft.reach();
    }

    /**
     * It standing as {@code set}, its rotors stopped; an aeroplane, at the nearest end of a strip, its engine running,
     * or where there is none, in the air over there, flying straight on, but for what needs hardly any way to take off.
     */
    Flight flight(final Rough set) {
        final Craft craft = new melons.innocent.core.flying.FromSheet(sheet()).craft();
        final Flight stands = new Flight(craft, set.moves().at().minus(set.moves().turned().turned(craft.middle())),
                set.moves() .turned(), set.gravity(), set.round()).fed(supply());
        if (parked && sheet().carried() instanceof Carried.OnWings) {
            return left(stands, set);
        }
        return sheet().carried() instanceof Carried.OnWings by ? strips.nearest(set.nought()).map(way ->
                lined(stands, way)).orElseGet(() -> by.blown().isPresent() ? stands : begun(stands, by)) : stands;
    }

    /** On its wheels where it is {@code set}, a little over what is there. */
    private Flight left(final Flight stands, final Rough set) {
        final Craft.Standing standing = stands.craft().standing();
        return stands.set(new Moves(set.moves().at().plus(set.over().times(standing.high() + SMALL - set.build()
                .middle().up())), standing.turned().then(set.moves().turned())), stands.supply(), stands.gravity(),
                        stands.round());
    }

    private Flight lined(final Flight stands, final Airstrip.Way way) {
        final Craft.Standing standing = stands.craft().standing();
        final Turn turned = standing.turned().then(new Turn(new Spot(1, 0, 0), -Math.atan2(way.to().up() - way.from()
                .up(), way.far()))).then(new Turn(new Spot(0, 1, 0), way.heading()));
        return stands.set(new Moves(strips.stands(way).plus(new Spot(0, standing.high() + SMALL, 0)), turned), stands
                .supply(), stands.gravity(), stands.round());
    }

    private Flight begun(final Flight stands, final Carried.OnWings by) {
        final Spot ahead = new Spot(stands.ahead().across(), 0, stands.ahead().along()).unit();
        return stands.set(new Moves(stands.moves().at().plus(new Spot(0, OVER, 0)), new Turn(new Spot(0, 1, 0), Math
                .atan2(ahead.across(), ahead.along())), ahead.times(by.speeds().cruises()), new Spot(0, 0, 0)), stands
                        .supply(), stands.gravity(), stands.round()).with(new melons.innocent.core.flying.Controls(0, 0,
                                0, 0.7, 0, 0));
    }

    /** Whoever flies it, set down or begun as {@code set} is. */
    AtControls flier(final Rough set) {
        if (!(sheet().carried() instanceof Carried.OnWings)) {
            return new Flier(set.nought(), strips);
        }
        final Pilot pilot = new Pilot(flight(set), strips.nearest(set.nought()).map(way -> way.from().up()).orElse(set
                .nought().up()), strips).flapped(flaps());
        final Pilot fitted = of.gates().isEmpty() ? pilot : pilot.ramped();
        return parked ? fitted.parked() : fitted;
    }

    @Override
    public Optional<DashboardSheet> dashboard() {
        return Optional.of(new Fitted(sheet().carried() instanceof Carried.OnWings, !of.gates().isEmpty(), hooks(),
                sheet() .carried() instanceof Carried.OnWings by && by.fed() instanceof FanJet)
                .sheet());
    }

    /** What of it is let down or up, so far {@code open}. */
    List<RoughShown.Fanned> let(final double open) {
        return of.gates().stream().map(gate -> new RoughShown.Fanned(new Vec3(gate.at().across(), gate.at().up(), gate
                .at().along()).times(CM), new Spot(1, 0, 0), -open * gate.opens(), 0)).toList();
    }

    /** What is hinged to it, which is turned as it is flown. */
    List<Hung> hung() {
        return wings().stream().flatMap(wing -> wing.hung().stream()).toList();
    }

    /** How far its flaps are turned, all the way down, in degrees. */
    private double flaps() {
        return Math.toDegrees(wings().stream().flatMap(wing -> wing.hinges().stream()).filter(hinge -> hinge.by()
                == Hinge.By.FLAPS).mapToDouble(Hinge::more).max().orElse(0));
    }

    private List<Wing> wings() {
        return switch (sheet().carried()) {
            case Carried.OnWings by -> by.wings();
            case Carried.ByRotors by -> by.wings();
            case Carried.ByGas by -> by.fins();
            default -> List.of();
        };
    }

    /** What gives it its power, its engine idling. */
    private Supply supply() {
        return switch (sheet().carried()) {
            case Carried.ByFans by -> new Generating(engine().motor(), by.electric().orElseThrow());
            case Carried.ByMainAndTail by -> new Turbines(by.fed());
            case Carried.ByTandem by -> new Turbines(by.fed());
            case Carried.ByCoaxial by -> new Turbines(by.fed());
            case Carried.ByRotors by -> new Turbines(by.fed());
            case Carried.OnWings by -> new Supply.Full(by.fed()).supply();
            case Carried.ByGas by -> new Pistons(by.fed());
            default -> throw new IllegalStateException(of.kind().title() + " does not fly");
        };
    }

    private MotorSheet engine() {
        return of.engine().orElseThrow().unit().engine();
    }

    @Override
    public Underway underway(final Rough set) {
        return new Aloft(this, set);
    }

    /** As if there were small wheels at both ends of what of it is lowest, its middle of mass where it is. */
    @Override
    public Build stands() {
        final double low = sheet().least().up();
        final List<Block> feet = sheet().blocks().stream().filter(block -> block.least().up() <= low + SMALL).toList();
        final double front = feet.stream().mapToDouble(block -> block.most().along()).max().orElseThrow() - SMALL;
        final double hind = feet.stream().mapToDouble(block -> block.least().along()).min().orElseThrow() + SMALL;
        final double wide = 2 * feet.stream().mapToDouble(block -> block.most().across()).max().orElseThrow() - SMALL;
        final Springs none = new Springs(Springs.Hung.FIXED, 0, 0, 0, 0);
        final Tyre small = new Tyre(SMALL, SMALL);
        final Spot back = new Spot(0, 0, front);
        return new FromSheet(new Sheet(sheet().weight(), new Carried.OnWheels(List.of(new Axle(0, wide, small, none),
                new Axle(front - hind, wide, small, none)), 0.5, new Handling(1, 5), false), sheet().power(),
                        sheet().blocks().stream().map(block -> new Block(block.sort(), block.name(),
                                block.least().minus(back), block.most().minus(back))).toList())).build();
    }

    @Override
    public Drive drive() {
        final List<RotorFacts> still = fans().stream().map(fan -> new RotorFacts()).toList();
        return switch (supply()) {
            case Generating generating -> new Generated(generating, still);
            case Turbines turbines -> new Shafted(turbines, 0, still, new AirFacts());
            case Pistons pistons -> new Cranked(pistons, 0, still, new AirFacts());
            case Jets jets -> new Streaming(jets, 0, new AirFacts());
            default -> throw new IllegalStateException(of.kind().title() + " has nothing to turn its rotors");
        };
    }

    @Override
    public Voices voices() {
        return switch (sheet().carried()) {
            case Carried.ByMainAndTail by -> new Voices(new GasTurbine()).beside(List.of(geared(by.main().fan(),
                    MAIN_TEETH), geared(by.tail().fan(), TAIL_TEETH)));
            case Carried.ByTandem by -> twins();
            case Carried.ByCoaxial by -> twins();
            case Carried.ByRotors by -> twins();
            case Carried.OnWings by when by.fed() instanceof FanJet jet -> new Voices(new FanJetSpec(by.propellers()
                    .getFirst().turns() * 30 / Math.PI, jet.many(), by.propellers().getFirst().fan().blades())).aired();
            case Carried.OnWings by -> (by.fed() instanceof Piston ? new Voices(engine().runs()) : new Voices(new
                    GasTurbine())).beside(fans().stream().map(fan ->
                    spec(fan).from(NEAR * fan.reach())).toList()).aired();
            case Carried.ByGas by -> new Voices(engine().runs()).beside(fans().stream().map(fan -> spec(fan).from(NEAR
                    * fan.reach())).toList()).aired();
            default -> new Voices(engine().runs()).beside(fans().stream().map(this::spec).toList());
        };
    }

    /** Two large ones turned together. */
    private Voices twins() {
        return new Voices(new GasTurbine()).beside(fans().stream().map(fan -> geared(fan, MAIN_TEETH)).toList());
    }

    /** One turned by turbines, {@code teeth} of its gears meeting for each time it goes round. */
    private RotorSpec geared(final Fan fan, final int teeth) {
        return spec(fan).from(FAR * fan.reach()).geared(teeth, GEARS);
    }

    private RotorSpec spec(final Fan fan) {
        return new RotorSpec(fan.reach(), fan.blades(), fan.blade());
    }

    private List<Fan> fans() {
        return switch (sheet().carried()) {
            case Carried.ByFans by -> by.fans();
            case Carried.ByMainAndTail by -> List.of(by.main().fan(), by.tail().fan());
            case Carried.ByTandem by -> List.of(by.front().fan(), by.rear().fan());
            case Carried.ByCoaxial by -> List.of(by.upper().fan(), by.lower().fan());
            case Carried.ByRotors by -> List.of(by.left().fan(), by.right().fan());
            case Carried.OnWings by -> Stream.concat(by.propellers().stream().map(Feathered::fan), by.blown().map(
                    Blown::fan).stream()).toList();
            case Carried.ByGas by -> List.of(by.left().fan(), by.right().fan(), by.rear().fan(), by.aside()
                    .fan());
            default -> List.of();
        };
    }

    /** Any will do: it has no wheels to steer. */
    @Override
    public Steering steering() {
        return new Steering();
    }

    @Override
    public double dares() {
        return 0;
    }

    @Override
    public DriversEyes eyes() {
        return new DriversEyes(new Vec3(of.eyes().across(), of.eyes().up(), of.eyes().along()).times(CM));
    }

    @Override
    public double looked() {
        return 0.8 * sheet().most().up() * CM;
    }

    @Override
    public double followed() {
        return Math.max(5 - sheet().least().along() + sheet().most().up(), 1.1 * (sheet().most().along() -
                sheet().least() .along())) * CM;
    }

    @Override
    public Optional<Drivetrain> drivetrain() {
        return Optional.empty();
    }
}
