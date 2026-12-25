package melons.innocent.extended.existences;

import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.extended.existences.VehicleParts.VehiclePart;

/**
 * What takes an engine's turning to the wheels, among a vehicle's parts ({@link VehicleParts}): the gearbox and what is
 * after it, the shafts, and the axles' gears; with what holds the engine and what its belt turns. What is in the engine
 * is not here: that is the engine parts' own tree.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code DriveParts.md}.
 * Their tree is the vehicle parts', {@link VehicleParts#tree()}.
 */
public final class DriveParts {

    private DriveParts() {
    }

    // Driveline: what takes an engine's turning to the wheels
    public record Driveline() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }

    // Gearing: what changes how fast the turning is, or shares it between the axles, behind the engine
    public record Gearing() implements L2<Driveline> { public Driveline parent() { return new Driveline(); } }
    public record AutomaticGearbox() implements Leaf<Gearing> { public Gearing parent() { return new Gearing(); } }
    public record TorqueConverter() implements Leaf<Gearing> { public Gearing parent() { return new Gearing(); } }
    public record TransferCase() implements Leaf<Gearing> { public Gearing parent() { return new Gearing(); } }
    public record PowerDivider() implements Leaf<Gearing> { public Gearing parent() { return new Gearing(); } }
    public record DropGear() implements Leaf<Gearing> { public Gearing parent() { return new Gearing(); } }

    // FinalDrives: what turns the drive from along the vehicle to across it, and gears it down the last time
    public record FinalDrives() implements L2<Driveline> { public Driveline parent() { return new Driveline(); } }
    public record Differential() implements Leaf<FinalDrives> {
        public FinalDrives parent() { return new FinalDrives(); }
    }
    public record LiveAxle() implements Leaf<FinalDrives> { public FinalDrives parent() { return new FinalDrives(); } }
    public record Pinion() implements Leaf<FinalDrives> { public FinalDrives parent() { return new FinalDrives(); } }
    public record CrownWheel() implements Leaf<FinalDrives> {
        public FinalDrives parent() { return new FinalDrives(); }
    }

    // Shafts: what carries turning from one place to another
    public record Shafts() implements L2<Driveline> { public Driveline parent() { return new Driveline(); } }
    public record PropellerShaft() implements Leaf<Shafts> { public Shafts parent() { return new Shafts(); } }
    public record HalfShaft() implements Leaf<Shafts> { public Shafts parent() { return new Shafts(); } }
    public record AxleShaft() implements Leaf<Shafts> { public Shafts parent() { return new Shafts(); } }
    public record UniversalJoint() implements Leaf<Shafts> { public Shafts parent() { return new Shafts(); } }
    public record StubShaft() implements Leaf<Shafts> { public Shafts parent() { return new Shafts(); } }
    public record HubLock() implements Leaf<Shafts> { public Shafts parent() { return new Shafts(); } }
    public record ThroughShaft() implements Leaf<Shafts> { public Shafts parent() { return new Shafts(); } }
    public record MidshipShaft() implements Leaf<Shafts> { public Shafts parent() { return new Shafts(); } }
    public record MidshipBearing() implements Leaf<Shafts> { public Shafts parent() { return new Shafts(); } }
    public record BearingCushion() implements Leaf<Shafts> { public Shafts parent() { return new Shafts(); } }
    public record BearingHanger() implements Leaf<Shafts> { public Shafts parent() { return new Shafts(); } }

    // EngineMounting: what holds the engine and its gearbox in the vehicle
    public record EngineMounting() implements L1<VehiclePart> {
        public VehiclePart parent() { return new VehiclePart(); }
    }
    public record EngineMount() implements Leaf<EngineMounting> {
        public EngineMounting parent() { return new EngineMounting(); }
    }
    public record EngineMountArm() implements Leaf<EngineMounting> {
        public EngineMounting parent() { return new EngineMounting(); }
    }
    public record GearboxMount() implements Leaf<EngineMounting> {
        public EngineMounting parent() { return new EngineMounting(); }
    }

    // Accessories: what the engine turns by the belt on its front, but for its water pump, which is one of the
    // engine's own parts
    public record Accessories() implements L1<VehiclePart> {
        public VehiclePart parent() { return new VehiclePart(); }
    }
    public record AccessoryBelt() implements Leaf<Accessories> {
        public Accessories parent() { return new Accessories(); }
    }
    public record CrankPulley() implements Leaf<Accessories> {
        public Accessories parent() { return new Accessories(); }
    }
    public record AccessoryPulley() implements Leaf<Accessories> {
        public Accessories parent() { return new Accessories(); }
    }
    public record IdlerPulley() implements Leaf<Accessories> {
        public Accessories parent() { return new Accessories(); }
    }
    public record BeltTensioner() implements Leaf<Accessories> {
        public Accessories parent() { return new Accessories(); }
    }
    public record BeltAlternator() implements Leaf<Accessories> {
        public Accessories parent() { return new Accessories(); }
    }
    public record ClimateCompressor() implements Leaf<Accessories> {
        public Accessories parent() { return new Accessories(); }
    }
    public record PowerSteeringPump() implements Leaf<Accessories> {
        public Accessories parent() { return new Accessories(); }
    }
    public record FanHub() implements Leaf<Accessories> {
        public Accessories parent() { return new Accessories(); }
    }
    public record AccessoryBracket() implements Leaf<Accessories> {
        public Accessories parent() { return new Accessories(); }
    }
}
