package melons.innocent.extended.existences;

import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.extended.existences.VehicleParts.VehiclePart;

/**
 * What is sat on in a vehicle, among its parts ({@link VehicleParts}): what any seat has, and under that what only a
 * car's has and what only a truck's.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code SeatParts.md}.
 * Their tree is the vehicle parts', {@link VehicleParts#tree()}.
 */
public final class SeatParts {

    private SeatParts() {
    }

    // Seats: what is sat on, and leant against, in whatever vehicle
    public record Seats() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }
    public record SeatPan() implements Leaf<Seats> { public Seats parent() { return new Seats(); } }
    public record SeatBackFrame() implements Leaf<Seats> { public Seats parent() { return new Seats(); } }
    public record SeatCushion() implements Leaf<Seats> { public Seats parent() { return new Seats(); } }
    public record BackCushion() implements Leaf<Seats> { public Seats parent() { return new Seats(); } }
    public record SeatTrack() implements Leaf<Seats> { public Seats parent() { return new Seats(); } }

    // CarSeat: what a car's has besides: low, on the floor itself, its back set to lean as whoever sits there likes
    public record CarSeat() implements L2<Seats> { public Seats parent() { return new Seats(); } }
    public record BackRecliner() implements Leaf<CarSeat> { public CarSeat parent() { return new CarSeat(); } }
    public record HeadRest() implements Leaf<CarSeat> { public CarSeat parent() { return new CarSeat(); } }
    public record HeadRestPosts() implements Leaf<CarSeat> { public CarSeat parent() { return new CarSeat(); } }
    public record BenchFrame() implements Leaf<CarSeat> { public CarSeat parent() { return new CarSeat(); } }

    // TruckSeat: what a truck's has besides: high, on air
    public record TruckSeat() implements L2<Seats> { public Seats parent() { return new Seats(); } }
    public record ArmRest() implements Leaf<TruckSeat> { public TruckSeat parent() { return new TruckSeat(); } }
    public record SeatBearer() implements Leaf<TruckSeat> { public TruckSeat parent() { return new TruckSeat(); } }
    public record SeatBase() implements Leaf<TruckSeat> { public TruckSeat parent() { return new TruckSeat(); } }
    public record SeatArm() implements Leaf<TruckSeat> { public TruckSeat parent() { return new TruckSeat(); } }
    public record SeatFrame() implements Leaf<TruckSeat> { public TruckSeat parent() { return new TruckSeat(); } }
    public record SeatSpring() implements Leaf<TruckSeat> { public TruckSeat parent() { return new TruckSeat(); } }
    public record SeatDamper() implements Leaf<TruckSeat> { public TruckSeat parent() { return new TruckSeat(); } }
    public record SeatSkirt() implements Leaf<TruckSeat> { public TruckSeat parent() { return new TruckSeat(); } }
}
