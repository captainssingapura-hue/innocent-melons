package melons.innocent.extended.existences;

import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.extended.existences.VehicleParts.VehiclePart;

/**
 * What a vehicle stands, steers and stops on, among its parts ({@link VehicleParts}): what holds each wheel and lets it
 * rise and fall, the subframe that carries that where there is one, what is at the wheel's end, what stops it and what
 * steers it. The same kinds front and rear, and whatever the vehicle's size.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code AxleParts.md}.
 * Their tree is the vehicle parts', {@link VehicleParts#tree()}.
 */
public final class AxleParts {

    private AxleParts() {
    }

    // Suspension: what holds each wheel to the vehicle and lets it rise and fall
    public record Suspension() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }

    // Links: what lets a wheel move the way it should and no other
    public record Links() implements L2<Suspension> { public Suspension parent() { return new Suspension(); } }
    public record UpperWishbone() implements Leaf<Links> { public Links parent() { return new Links(); } }
    public record LowerWishbone() implements Leaf<Links> { public Links parent() { return new Links(); } }
    public record WishboneBolts() implements Leaf<Links> { public Links parent() { return new Links(); } }
    public record ControlArm() implements Leaf<Links> { public Links parent() { return new Links(); } }
    public record SpringLink() implements Leaf<Links> { public Links parent() { return new Links(); } }
    public record ToeLink() implements Leaf<Links> { public Links parent() { return new Links(); } }
    public record LocatingLink() implements Leaf<Links> { public Links parent() { return new Links(); } }
    public record RadiusArm() implements Leaf<Links> { public Links parent() { return new Links(); } }
    public record PanhardRod() implements Leaf<Links> { public Links parent() { return new Links(); } }
    public record BallJoint() implements Leaf<Links> { public Links parent() { return new Links(); } }
    public record AxleBeam() implements Leaf<Links> { public Links parent() { return new Links(); } }

    // RollControl: what keeps the body from leaning in a bend
    public record RollControl() implements L2<Suspension> { public Suspension parent() { return new Suspension(); } }
    public record AntiRollBar() implements Leaf<RollControl> {
        public RollControl parent() { return new RollControl(); }
    }
    public record AntiRollBarLink() implements Leaf<RollControl> {
        public RollControl parent() { return new RollControl(); }
    }
    public record AntiRollBarRubbers() implements Leaf<RollControl> {
        public RollControl parent() { return new RollControl(); }
    }

    // Springs: what carries the vehicle's weight, and gives
    public record Springs() implements L2<Suspension> { public Suspension parent() { return new Suspension(); } }
    public record CoilSpring() implements Leaf<Springs> { public Springs parent() { return new Springs(); } }
    public record AirSpring() implements Leaf<Springs> { public Springs parent() { return new Springs(); } }
    public record AirSpringPiston() implements Leaf<Springs> { public Springs parent() { return new Springs(); } }
    public record LeafSpring() implements Leaf<Springs> { public Springs parent() { return new Springs(); } }
    public record SpringClamps() implements Leaf<Springs> { public Springs parent() { return new Springs(); } }
    public record SpringShackle() implements Leaf<Springs> { public Springs parent() { return new Springs(); } }
    public record SpringLever() implements Leaf<Springs> { public Springs parent() { return new Springs(); } }
    public record CoilSeat() implements Leaf<Springs> { public Springs parent() { return new Springs(); } }

    // Damping: what takes the bounce out of the springs, and stops the wheel at the end of its way
    public record Damping() implements L2<Suspension> { public Suspension parent() { return new Suspension(); } }
    public record Damper() implements Leaf<Damping> { public Damping parent() { return new Damping(); } }
    public record DamperFork() implements Leaf<Damping> { public Damping parent() { return new Damping(); } }
    public record DamperBolt() implements Leaf<Damping> { public Damping parent() { return new Damping(); } }
    public record BumpStop() implements Leaf<Damping> { public Damping parent() { return new Damping(); } }

    // Subframes: a frame of its own that carries an axle's links, and is itself fixed to the body or the frame
    public record Subframes() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }
    public record SubframeSideMember() implements Leaf<Subframes> {
        public Subframes parent() { return new Subframes(); }
    }
    public record SubframeCrossMember() implements Leaf<Subframes> {
        public Subframes parent() { return new Subframes(); }
    }
    public record SubframeNode() implements Leaf<Subframes> { public Subframes parent() { return new Subframes(); } }
    public record SubframeStrut() implements Leaf<Subframes> { public Subframes parent() { return new Subframes(); } }
    public record SubframeHook() implements Leaf<Subframes> { public Subframes parent() { return new Subframes(); } }
    public record SubframeSleeve() implements Leaf<Subframes> { public Subframes parent() { return new Subframes(); } }
    public record LinkClevis() implements Leaf<Subframes> { public Subframes parent() { return new Subframes(); } }

    // WheelEnds: what is at the end of an axle, on each side
    public record WheelEnds() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }
    public record WheelCarrier() implements Leaf<WheelEnds> { public WheelEnds parent() { return new WheelEnds(); } }
    public record WheelHub() implements Leaf<WheelEnds> { public WheelEnds parent() { return new WheelEnds(); } }
    public record RoadWheel() implements Leaf<WheelEnds> { public WheelEnds parent() { return new WheelEnds(); } }
    public record Tyre() implements Leaf<WheelEnds> { public WheelEnds parent() { return new WheelEnds(); } }
    public record KingPin() implements Leaf<WheelEnds> { public WheelEnds parent() { return new WheelEnds(); } }

    // Brakes: what slows a wheel, and holds it when stood
    public record Brakes() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }
    public record BrakeDisc() implements Leaf<Brakes> { public Brakes parent() { return new Brakes(); } }
    public record BrakeShield() implements Leaf<Brakes> { public Brakes parent() { return new Brakes(); } }
    public record BrakeCaliper() implements Leaf<Brakes> { public Brakes parent() { return new Brakes(); } }
    public record ParkingBrakeMotor() implements Leaf<Brakes> { public Brakes parent() { return new Brakes(); } }
    public record BrakeChamber() implements Leaf<Brakes> { public Brakes parent() { return new Brakes(); } }
    public record BrakeDrum() implements Leaf<Brakes> { public Brakes parent() { return new Brakes(); } }
    public record BrakeShoe() implements Leaf<Brakes> { public Brakes parent() { return new Brakes(); } }
    public record BrakeLining() implements Leaf<Brakes> { public Brakes parent() { return new Brakes(); } }
    public record BrakePlate() implements Leaf<Brakes> { public Brakes parent() { return new Brakes(); } }
    public record BrakeCamshaft() implements Leaf<Brakes> { public Brakes parent() { return new Brakes(); } }
    public record SlackAdjuster() implements Leaf<Brakes> { public Brakes parent() { return new Brakes(); } }
    public record BrakeSpring() implements Leaf<Brakes> { public Brakes parent() { return new Brakes(); } }

    // Steering: what turns the wheels to where the driver asks
    public record Steering() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }
    public record SteeringGear() implements Leaf<Steering> { public Steering parent() { return new Steering(); } }
    public record TieRod() implements Leaf<Steering> { public Steering parent() { return new Steering(); } }
    public record DragLink() implements Leaf<Steering> { public Steering parent() { return new Steering(); } }
    public record PitmanArm() implements Leaf<Steering> { public Steering parent() { return new Steering(); } }
    public record SteeringArm() implements Leaf<Steering> { public Steering parent() { return new Steering(); } }
}
