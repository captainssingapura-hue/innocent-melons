package melons.innocent.extended.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Vehicle parts: the kinds of part any land vehicle runs on, by what each does in it, but for its frame, its engine's
 * insides and its body, which have trees of their own. What it stands, steers and stops on is in {@link AxleParts};
 * what takes its engine's turning to the wheels in {@link DriveParts}; what cools, feeds and quiets that, and what
 * its body rests on, in {@link ServiceParts}.
 *
 * <p>A kind is the same in a car, a pickup or a truck, at the front or the back: only its size, its points and what it
 * is made of are each vehicle's own. So whatever is said of a kind, or of a group of them, is said for every vehicle.
 */
public record VehicleParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("vehicle parts", new VehiclePart(), List.of(
                new AxleParts.UpperWishbone(), new AxleParts.LowerWishbone(), new AxleParts.WishboneBolts(),
                new AxleParts.ControlArm(), new AxleParts.SpringLink(), new AxleParts.ToeLink(),
                new AxleParts.LocatingLink(), new AxleParts.RadiusArm(), new AxleParts.PanhardRod(),
                new AxleParts.BallJoint(), new AxleParts.AxleBeam(), new AxleParts.AntiRollBar(),
                new AxleParts.AntiRollBarLink(), new AxleParts.AntiRollBarRubbers(), new AxleParts.CoilSpring(),
                new AxleParts.AirSpring(), new AxleParts.AirSpringPiston(), new AxleParts.LeafSpring(),
                new AxleParts.SpringClamps(),
                new AxleParts.SpringShackle(), new AxleParts.CoilSeat(), new AxleParts.Damper(),
                new AxleParts.DamperFork(),
                new AxleParts.DamperBolt(), new AxleParts.BumpStop(), new AxleParts.SubframeSideMember(),
                new AxleParts.SubframeCrossMember(), new AxleParts.SubframeNode(), new AxleParts.SubframeStrut(),
                new AxleParts.SubframeHook(), new AxleParts.SubframeSleeve(), new AxleParts.LinkClevis(),
                new AxleParts.WheelCarrier(), new AxleParts.WheelHub(), new AxleParts.RoadWheel(),
                new AxleParts.Tyre(), new AxleParts.KingPin(), new AxleParts.BrakeDisc(), new AxleParts.BrakeShield(),
                new AxleParts.BrakeCaliper(), new AxleParts.ParkingBrakeMotor(), new AxleParts.BrakeChamber(),
                new AxleParts.SteeringGear(),
                new AxleParts.TieRod(), new AxleParts.DragLink(), new AxleParts.PitmanArm(),
                new AxleParts.SteeringArm(),
                new DriveParts.AutomaticGearbox(), new DriveParts.TorqueConverter(), new DriveParts.TransferCase(),
                new DriveParts.PowerDivider(), new DriveParts.DropGear(),
                new DriveParts.Differential(), new DriveParts.LiveAxle(), new DriveParts.Pinion(),
                new DriveParts.CrownWheel(), new DriveParts.PropellerShaft(), new DriveParts.HalfShaft(),
                new DriveParts.AxleShaft(), new DriveParts.UniversalJoint(), new DriveParts.StubShaft(),
                new DriveParts.HubLock(), new DriveParts.ThroughShaft(), new DriveParts.EngineMount(),
                new DriveParts.EngineMountArm(),
                new DriveParts.GearboxMount(), new DriveParts.AccessoryBelt(), new DriveParts.CrankPulley(),
                new DriveParts.AccessoryPulley(), new DriveParts.IdlerPulley(), new DriveParts.BeltTensioner(),
                new DriveParts.BeltAlternator(), new DriveParts.ClimateCompressor(),
                new DriveParts.PowerSteeringPump(), new DriveParts.FanHub(), new DriveParts.AccessoryBracket(),
                new ServiceParts.RadiatorCore(), new ServiceParts.RadiatorTanks(), new ServiceParts.RadiatorSupport(),
                new ServiceParts.RadiatorRubbers(), new ServiceParts.RadiatorHose(), new ServiceParts.CoolingFan(),
                new ServiceParts.FanClutch(), new ServiceParts.FanShroud(), new ServiceParts.ExhaustManifold(),
                new ServiceParts.ExhaustManifoldForTurbocharger(),
                new ServiceParts.Downpipe(), new ServiceParts.Silencer(), new ServiceParts.Tailpipe(),
                new ServiceParts.ExhaustRubber(),
                new ServiceParts.FuelTank(), new ServiceParts.FuelTankStraps(), new ServiceParts.BodyMount()),
                Stream.of(VehicleParts.class, AxleParts.class, DriveParts.class, ServiceParts.class)
                        .map(Meanings.INSTANCE::beside)
                        .collect(LinkedHashMap<String, String>::new, Map::putAll, Map::putAll));
    }

    /** The root: a part of a land vehicle. */
    public record VehiclePart() implements L0 {
    }
}
