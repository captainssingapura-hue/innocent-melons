package melons.innocent.extended.existences;

import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.extended.existences.VehicleParts.VehiclePart;

/**
 * What an engine is kept cool, fed and quiet by, and what a body rests on, among a vehicle's parts
 * ({@link VehicleParts}).
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code ServiceParts.md}.
 * Their tree is the vehicle parts', {@link VehicleParts#tree()}.
 */
public final class ServiceParts {

    private ServiceParts() {
    }

    // Cooling: what takes the engine's heat to the air
    public record Cooling() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }
    public record RadiatorCore() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record RadiatorTanks() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record RadiatorSupport() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record RadiatorRubbers() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record RadiatorHose() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record CoolingFan() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record FanClutch() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record FanShroud() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }

    // Exhausts: what takes the engine's burnt gas away, and quiets it
    public record Exhausts() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }
    public record ExhaustManifolds() implements L2<Exhausts> { public Exhausts parent() { return new Exhausts(); } }
    public record ExhaustManifold() implements Leaf<ExhaustManifolds> {
        public ExhaustManifolds parent() { return new ExhaustManifolds(); }
    }
    public record ExhaustManifoldForTurbocharger() implements Leaf<ExhaustManifolds> {
        public ExhaustManifolds parent() { return new ExhaustManifolds(); }
    }
    public record Downpipe() implements Leaf<Exhausts> { public Exhausts parent() { return new Exhausts(); } }
    public record Silencer() implements Leaf<Exhausts> { public Exhausts parent() { return new Exhausts(); } }
    public record Tailpipe() implements Leaf<Exhausts> { public Exhausts parent() { return new Exhausts(); } }
    public record ExhaustRubber() implements Leaf<Exhausts> { public Exhausts parent() { return new Exhausts(); } }

    // Fuelling: what the vehicle's fuel is kept in
    public record Fuelling() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }
    public record FuelTank() implements Leaf<Fuelling> { public Fuelling parent() { return new Fuelling(); } }
    public record FuelTankStraps() implements Leaf<Fuelling> { public Fuelling parent() { return new Fuelling(); } }

    // BodyMounting: what a body rests on, where its frame is not its own
    public record BodyMounting() implements L1<VehiclePart> {
        public VehiclePart parent() { return new VehiclePart(); }
    }
    public record BodyMount() implements Leaf<BodyMounting> {
        public BodyMounting parent() { return new BodyMounting(); }
    }
}
