package melons.innocent.extended.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Vehicle parts: the kinds of part any land vehicle runs on, by what each does in it, but for its frame, its engine's
 * insides and its body, which have trees of their own. What it stands, steers and stops on is in {@link AxleParts};
 * what takes its engine's turning to the wheels in {@link DriveParts} and {@link GearboxParts}; what cools, feeds and
 * quiets that, and what its body rests on, in {@link ServiceParts}; what is sat on in it in {@link SeatParts}; what it
 * is steered by in {@link ControlParts}.
 *
 * <p>A kind is the same in a car, a pickup or a truck, at the front or the back: only its size, its points and what it
 * is made of are each vehicle's own. So whatever is said of a kind, or of a group of them, is said for every vehicle.
 */
public record VehicleParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("vehicle parts", new VehiclePart(), Stream.of(List.<Leaf<?>>of(
                new AxleParts.UpperWishbone(), new AxleParts.LowerWishbone(), new AxleParts.WishboneBolts(),
                new AxleParts.ControlArm(), new AxleParts.SpringLink(), new AxleParts.ToeLink(),
                new AxleParts.LocatingLink(), new AxleParts.RadiusArm(), new AxleParts.PanhardRod(),
                new AxleParts.BallJoint(), new AxleParts.AxleBeam(), new AxleParts.AntiRollBar(),
                new AxleParts.AntiRollBarLink(), new AxleParts.AntiRollBarRubbers(), new AxleParts.CoilSpring(),
                new AxleParts.AirSpring(), new AxleParts.AirSpringPiston(), new AxleParts.LeafSpring(),
                new AxleParts.SpringClamps(), new AxleParts.SpringShackle(), new AxleParts.SpringLever(),
                new AxleParts.CoilSeat(),
                new AxleParts.Damper(), new AxleParts.DamperFork(), new AxleParts.DamperBolt(),
                new AxleParts.BumpStop(), new AxleParts.SubframeSideMember(), new AxleParts.SubframeCrossMember(),
                new AxleParts.SubframeNode(), new AxleParts.SubframeStrut(), new AxleParts.SubframeHook(),
                new AxleParts.SubframeSleeve(), new AxleParts.LinkClevis(), new AxleParts.WheelCarrier(),
                new AxleParts.WheelHub(), new AxleParts.RoadWheel(), new AxleParts.Tyre(), new AxleParts.KingPin(),
                new AxleParts.BrakeDisc(), new AxleParts.BrakeShield(), new AxleParts.BrakeCaliper(),
                new AxleParts.ParkingBrakeMotor(), new AxleParts.BrakeChamber(), new AxleParts.BrakeDrum(),
                new AxleParts.BrakeShoe(),
                new AxleParts.BrakeLining(), new AxleParts.BrakePlate(), new AxleParts.BrakeCamshaft(),
                new AxleParts.SlackAdjuster(), new AxleParts.BrakeSpring(), new AxleParts.SteeringGear(),
                new AxleParts.TieRod(), new AxleParts.DragLink(), new AxleParts.PitmanArm(),
                new AxleParts.SteeringArm(),
                new DriveParts.AutomaticGearbox(), new DriveParts.TorqueConverter(), new DriveParts.TransferCase(),
                new DriveParts.PowerDivider(), new DriveParts.DropGear(),
                new GearboxParts.ClutchHousing(), new GearboxParts.GearboxCase(), new GearboxParts.RangeCase(),
                new GearboxParts.GearboxOilPan(), new GearboxParts.PowerTakeOffCover(), new GearboxParts.ClutchDisc(),
                new GearboxParts.ClutchPressurePlate(), new GearboxParts.ClutchRelease(),
                new GearboxParts.InputShaft(), new GearboxParts.LayShaft(), new GearboxParts.MainShaft(),
                new GearboxParts.OutputShaft(), new GearboxParts.OutputFlange(), new GearboxParts.ShaftBearing(),
                new GearboxParts.ShaftGear(), new GearboxParts.ReverseIdlerGear(), new GearboxParts.ShiftSleeve(),
                new GearboxParts.SunGear(), new GearboxParts.PlanetGear(), new GearboxParts.RingGear(),
                new GearboxParts.ShiftControl(),
                new DriveParts.Differential(), new DriveParts.LiveAxle(), new DriveParts.Pinion(),
                new DriveParts.CrownWheel(), new DriveParts.PropellerShaft(), new DriveParts.HalfShaft(),
                new DriveParts.AxleShaft(), new DriveParts.UniversalJoint(), new DriveParts.StubShaft(),
                new DriveParts.HubLock(), new DriveParts.ThroughShaft(), new DriveParts.MidshipShaft(),
                new DriveParts.MidshipBearing(), new DriveParts.BearingCushion(), new DriveParts.BearingHanger(),
                new DriveParts.EngineMount(), new DriveParts.EngineMountArm(), new DriveParts.GearboxMount(),
                new DriveParts.AccessoryBelt(), new DriveParts.CrankPulley(), new DriveParts.AccessoryPulley(),
                new DriveParts.IdlerPulley(), new DriveParts.BeltTensioner(), new DriveParts.BeltAlternator(),
                new DriveParts.ClimateCompressor(), new DriveParts.PowerSteeringPump(), new DriveParts.FanHub(),
                new DriveParts.AccessoryBracket()),
                        services(), seats(), controls()).flatMap(List::stream).toList(),
                Stream.of(VehicleParts.class, AxleParts.class, DriveParts.class, GearboxParts.class,
                        ServiceParts.class, SeatParts.class, ControlParts.class)
                        .map(Meanings.INSTANCE::beside)
                        .collect(LinkedHashMap<String, String>::new, Map::putAll, Map::putAll));
    }

    /** What cools, feeds, quiets and starts an engine, what a trailer is drawn by and stands on, and what shows it. */
    private List<Leaf<?>> services() {
        return List.of(
                new ServiceParts.RadiatorCore(), new ServiceParts.RadiatorTanks(), new ServiceParts.RadiatorSupport(),
                new ServiceParts.RadiatorRubbers(), new ServiceParts.RadiatorHose(), new ServiceParts.CoolingFan(),
                new ServiceParts.FanClutch(), new ServiceParts.FanShroud(), new ServiceParts.ChargeCoolerCore(),
                new ServiceParts.ChargeCoolerTanks(), new ServiceParts.ChargePipe(), new ServiceParts.ExhaustManifold(),
                new ServiceParts.ExhaustManifoldForTurbocharger(), new ServiceParts.Downpipe(),
                new ServiceParts.ExhaustBellows(), new ServiceParts.GasCleaner(), new ServiceParts.Silencer(),
                new ServiceParts.Tailpipe(), new ServiceParts.ExhaustRubber(),
                new ServiceParts.ExhaustFluidTank(), new ServiceParts.ExhaustFluidTankStraps(),
                new ServiceParts.FuelTank(), new ServiceParts.FuelTankStraps(), new ServiceParts.AirTank(),
                new ServiceParts.BatteryCase(), new ServiceParts.BatteryPlates(), new ServiceParts.BatteryBox(),
                new ServiceParts.BatteryBoxLid(), new ServiceParts.FifthWheel(), new ServiceParts.FifthWheelPin(),
                new ServiceParts.FifthWheelBracket(), new ServiceParts.LockJaw(), new ServiceParts.JawYoke(),
                new ServiceParts.JawSpring(), new ServiceParts.JawLever(), new ServiceParts.JawHandle(),
                new ServiceParts.TrailerPin(), new ServiceParts.LandingLeg(), new ServiceParts.LegSlide(),
                new ServiceParts.LandingFoot(), new ServiceParts.LegBrace(), new ServiceParts.LegShaft(),
                new ServiceParts.LegCrank(), new ServiceParts.RearLamp(), new ServiceParts.MarkerLamp(),
                new ServiceParts.LampHousing(), new ServiceParts.LampLens(), new ServiceParts.LampBeam(),
                new ServiceParts.TurnLamp(),
                new ServiceParts.PlateLamp(), new ServiceParts.NumberPlate(),
                new ServiceParts.BodyMount());
    }

    /** What is sat on. */
    private List<Leaf<?>> seats() {
        return List.of(
                new SeatParts.SeatPan(), new SeatParts.SeatBackFrame(), new SeatParts.SeatCushion(),
                new SeatParts.BackCushion(), new SeatParts.SeatTrack(), new SeatParts.BackRecliner(),
                new SeatParts.HeadRest(), new SeatParts.HeadRestPosts(), new SeatParts.BenchFrame(),
                new SeatParts.ArmRest(), new SeatParts.SeatBearer(), new SeatParts.SeatBase(),
                new SeatParts.SeatArm(), new SeatParts.SeatFrame(), new SeatParts.SeatSpring(),
                new SeatParts.SeatDamper(), new SeatParts.SeatSkirt());
    }

    /** What it is steered by. */
    private List<Leaf<?>> controls() {
        return List.of(
                new ControlParts.SteeringWheelRim(), new ControlParts.SteeringWheelSpokes(),
                new ControlParts.HornPad(), new ControlParts.SteeringShaft(), new ControlParts.SteeringColumn(),
                new ControlParts.ColumnBracket(), new ControlParts.ColumnShroud(), new ControlParts.ColumnStalk());
    }

    /** The root: a part of a land vehicle. */
    public record VehiclePart() implements L0 {
    }
}
