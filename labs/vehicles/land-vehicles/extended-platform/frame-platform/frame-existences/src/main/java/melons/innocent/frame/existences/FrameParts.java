package melons.innocent.frame.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Frame parts: the kinds of part a ladder frame is broken down into, a pickup's, a truck's or a trailer's, by what
 * each does in it. Its rails, a pickup's in three pieces a side, a truck's in one, a trailer's stepped; its
 * crossmembers; what carries its front and its rear suspension; what carries its cab, its bed and its engine; and what
 * is at its ends. Each kind is made, and looked at alone, before the next.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code FrameParts.md}.
 */
public record FrameParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("frame parts", new FramePart(), List.of(
                new FrontRail(), new MiddleRail(), new RearRail(), new ChannelRail(),
                new IBeamRail(), new NeckRail(), new NeckStrap(), new NeckJoint(), new RailStiffener(),
                new HoleStrip(),
                new FrontCrossmember(), new EngineCrossmember(), new GearboxCrossmember(), new CabCrossmember(),
                new AxleCrossmember(), new SpareWheelCrossmember(), new MiddleCrossmember(),
                new RadiatorCrossmember(), new BumperCrossmember(), new EndCrossmember(), new CrossmemberGusset(),
                new ChannelCrossmember(), new DiagonalBrace(),
                new SpringTower(), new UpperArmBracket(), new LowerArmBracket(),
                new SubframeMount(), new SpringHanger(), new TrailingArmBracket(), new SpringSeat(),
                new DamperBracket(), new PanhardBracket(), new SlideRail(), new SlidePlate(), new SlidePad(),
                new SlidePin(), new SlidePinHousing(),
                new CabMount(), new CabSpringBracket(),
                new BedMount(), new BodyBracket(), new BodyPlate(), new EngineMountBracket(),
                new DifferentialBracket(), new FuelTankBracket(), new ExhaustHook(), new ExhaustBracket(),
                new ExhaustFluidTankBracket(), new AirTankBracket(), new BatteryBearer(), new BatteryTray(),
                new CouplingAngle(), new CouplingPlate(), new AntiRollBarBracket(), new CouplerPlate(),
                new CouplerStiffener(), new LegBracket(), new LegStrut(),
                new BumperBracket(), new TowHook(), new FrontHorn(), new FrontBolster(), new RearBolster(),
                new BolsterPlate(), new BolsterGusset(), new LockingPin(), new TwistLock(), new GuardPost(),
                new GuardBar(), new LampBox(), new PlateBoard()),
                Meanings.INSTANCE.beside(FrameParts.class));
    }

    /** The root: a part of a ladder frame. */
    public record FramePart() implements L0 {
    }

    // Rails: the length of it
    public record Rails() implements L1<FramePart> { public FramePart parent() { return new FramePart(); } }
    public record FrontRail() implements Leaf<Rails> { public Rails parent() { return new Rails(); } }
    public record MiddleRail() implements Leaf<Rails> { public Rails parent() { return new Rails(); } }
    public record RearRail() implements Leaf<Rails> { public Rails parent() { return new Rails(); } }
    public record ChannelRail() implements Leaf<Rails> { public Rails parent() { return new Rails(); } }
    public record IBeamRail() implements Leaf<Rails> { public Rails parent() { return new Rails(); } }
    public record NeckRail() implements Leaf<Rails> { public Rails parent() { return new Rails(); } }
    public record NeckStrap() implements Leaf<Rails> { public Rails parent() { return new Rails(); } }
    public record NeckJoint() implements Leaf<Rails> { public Rails parent() { return new Rails(); } }
    public record RailStiffener() implements Leaf<Rails> { public Rails parent() { return new Rails(); } }
    public record HoleStrip() implements Leaf<Rails> { public Rails parent() { return new Rails(); } }

    // Crossmembers: across it
    public record Crossmembers() implements L1<FramePart> { public FramePart parent() { return new FramePart(); } }
    public record FrontCrossmember() implements Leaf<Crossmembers> {
        public Crossmembers parent() { return new Crossmembers(); }
    }
    public record EngineCrossmember() implements Leaf<Crossmembers> {
        public Crossmembers parent() { return new Crossmembers(); }
    }
    public record GearboxCrossmember() implements Leaf<Crossmembers> {
        public Crossmembers parent() { return new Crossmembers(); }
    }
    public record CabCrossmember() implements Leaf<Crossmembers> {
        public Crossmembers parent() { return new Crossmembers(); }
    }
    public record AxleCrossmember() implements Leaf<Crossmembers> {
        public Crossmembers parent() { return new Crossmembers(); }
    }
    public record SpareWheelCrossmember() implements Leaf<Crossmembers> {
        public Crossmembers parent() { return new Crossmembers(); }
    }
    public record MiddleCrossmember() implements Leaf<Crossmembers> {
        public Crossmembers parent() { return new Crossmembers(); }
    }
    public record RadiatorCrossmember() implements Leaf<Crossmembers> {
        public Crossmembers parent() { return new Crossmembers(); }
    }
    public record BumperCrossmember() implements Leaf<Crossmembers> {
        public Crossmembers parent() { return new Crossmembers(); }
    }
    public record EndCrossmember() implements Leaf<Crossmembers> {
        public Crossmembers parent() { return new Crossmembers(); }
    }
    public record CrossmemberGusset() implements Leaf<Crossmembers> {
        public Crossmembers parent() { return new Crossmembers(); }
    }
    public record ChannelCrossmember() implements Leaf<Crossmembers> {
        public Crossmembers parent() { return new Crossmembers(); }
    }
    public record DiagonalBrace() implements Leaf<Crossmembers> {
        public Crossmembers parent() { return new Crossmembers(); }
    }

    // FrontSuspensionMounts: the front wheels
    public record FrontSuspensionMounts() implements L1<FramePart> {
        public FramePart parent() { return new FramePart(); }
    }
    public record SpringTower() implements Leaf<FrontSuspensionMounts> {
        public FrontSuspensionMounts parent() { return new FrontSuspensionMounts(); }
    }
    public record UpperArmBracket() implements Leaf<FrontSuspensionMounts> {
        public FrontSuspensionMounts parent() { return new FrontSuspensionMounts(); }
    }
    public record LowerArmBracket() implements Leaf<FrontSuspensionMounts> {
        public FrontSuspensionMounts parent() { return new FrontSuspensionMounts(); }
    }

    // RearSuspensionMounts: the rear axle
    public record RearSuspensionMounts() implements L1<FramePart> {
        public FramePart parent() { return new FramePart(); }
    }
    public record SubframeMount() implements Leaf<RearSuspensionMounts> {
        public RearSuspensionMounts parent() { return new RearSuspensionMounts(); }
    }
    public record SpringHanger() implements Leaf<RearSuspensionMounts> {
        public RearSuspensionMounts parent() { return new RearSuspensionMounts(); }
    }
    public record TrailingArmBracket() implements Leaf<RearSuspensionMounts> {
        public RearSuspensionMounts parent() { return new RearSuspensionMounts(); }
    }
    public record SpringSeat() implements Leaf<RearSuspensionMounts> {
        public RearSuspensionMounts parent() { return new RearSuspensionMounts(); }
    }
    public record DamperBracket() implements Leaf<RearSuspensionMounts> {
        public RearSuspensionMounts parent() { return new RearSuspensionMounts(); }
    }
    public record PanhardBracket() implements Leaf<RearSuspensionMounts> {
        public RearSuspensionMounts parent() { return new RearSuspensionMounts(); }
    }
    public record SlideRail() implements Leaf<RearSuspensionMounts> {
        public RearSuspensionMounts parent() { return new RearSuspensionMounts(); }
    }
    public record SlidePlate() implements Leaf<RearSuspensionMounts> {
        public RearSuspensionMounts parent() { return new RearSuspensionMounts(); }
    }
    public record SlidePad() implements Leaf<RearSuspensionMounts> {
        public RearSuspensionMounts parent() { return new RearSuspensionMounts(); }
    }
    public record SlidePin() implements Leaf<RearSuspensionMounts> {
        public RearSuspensionMounts parent() { return new RearSuspensionMounts(); }
    }
    public record SlidePinHousing() implements Leaf<RearSuspensionMounts> {
        public RearSuspensionMounts parent() { return new RearSuspensionMounts(); }
    }

    // Carriers: the cab, the bed and the engine
    public record Carriers() implements L1<FramePart> { public FramePart parent() { return new FramePart(); } }
    public record CabMount() implements Leaf<Carriers> { public Carriers parent() { return new Carriers(); } }
    public record CabSpringBracket() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }
    public record BedMount() implements Leaf<Carriers> { public Carriers parent() { return new Carriers(); } }
    public record BodyBracket() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }

    public record BodyPlate() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }

    public record EngineMountBracket() implements Leaf<Carriers> { public Carriers parent() { return new Carriers(); } }

    public record DifferentialBracket() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }

    public record FuelTankBracket() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }
    public record ExhaustHook() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }

    public record ExhaustBracket() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }

    public record ExhaustFluidTankBracket() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }

    public record AirTankBracket() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }

    public record BatteryBearer() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }

    public record BatteryTray() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }

    public record CouplingAngle() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }

    public record CouplingPlate() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }

    public record AntiRollBarBracket() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }
    public record CouplerPlate() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }
    public record CouplerStiffener() implements Leaf<Carriers> {
        public Carriers parent() { return new Carriers(); }
    }
    public record LegBracket() implements Leaf<Carriers> { public Carriers parent() { return new Carriers(); } }
    public record LegStrut() implements Leaf<Carriers> { public Carriers parent() { return new Carriers(); } }

    // Ends: front and back
    public record Ends() implements L1<FramePart> { public FramePart parent() { return new FramePart(); } }
    public record BumperBracket() implements Leaf<Ends> { public Ends parent() { return new Ends(); } }
    public record TowHook() implements Leaf<Ends> { public Ends parent() { return new Ends(); } }
    public record FrontHorn() implements Leaf<Ends> { public Ends parent() { return new Ends(); } }
    public record FrontBolster() implements Leaf<Ends> { public Ends parent() { return new Ends(); } }
    public record RearBolster() implements Leaf<Ends> { public Ends parent() { return new Ends(); } }
    public record BolsterPlate() implements Leaf<Ends> { public Ends parent() { return new Ends(); } }
    public record BolsterGusset() implements Leaf<Ends> { public Ends parent() { return new Ends(); } }
    public record LockingPin() implements Leaf<Ends> { public Ends parent() { return new Ends(); } }
    public record TwistLock() implements Leaf<Ends> { public Ends parent() { return new Ends(); } }
    public record GuardPost() implements Leaf<Ends> { public Ends parent() { return new Ends(); } }
    public record GuardBar() implements Leaf<Ends> { public Ends parent() { return new Ends(); } }
    public record LampBox() implements Leaf<Ends> { public Ends parent() { return new Ends(); } }
    public record PlateBoard() implements Leaf<Ends> { public Ends parent() { return new Ends(); } }
}
