package melons.innocent.extended.existences;

import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.extended.existences.VehicleParts.VehiclePart;

/**
 * What an engine is kept cool, fed, quiet and started by, what a trailer is drawn by,
 * and what a body rests on, among a vehicle's parts
 * ({@link VehicleParts}).
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code ServiceParts.md}.
 * Their tree is the vehicle parts', {@link VehicleParts#tree()}.
 */
public final class ServiceParts {

    private ServiceParts() {
    }

    // Cooling: what takes the engine's heat to the air, and that of the air it is pressed full of
    public record Cooling() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }
    public record RadiatorCore() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record RadiatorTanks() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record RadiatorSupport() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record RadiatorRubbers() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record RadiatorHose() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record CoolingFan() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record FanClutch() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record FanShroud() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record ChargeCoolerCore() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record ChargeCoolerTanks() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }
    public record ChargePipe() implements Leaf<Cooling> { public Cooling parent() { return new Cooling(); } }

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
    public record ExhaustBellows() implements Leaf<Exhausts> { public Exhausts parent() { return new Exhausts(); } }
    public record GasCleaner() implements Leaf<Exhausts> { public Exhausts parent() { return new Exhausts(); } }
    public record Silencer() implements Leaf<Exhausts> { public Exhausts parent() { return new Exhausts(); } }
    public record Tailpipe() implements Leaf<Exhausts> { public Exhausts parent() { return new Exhausts(); } }
    public record ExhaustRubber() implements Leaf<Exhausts> { public Exhausts parent() { return new Exhausts(); } }
    public record ExhaustFluidTank() implements Leaf<Exhausts> { public Exhausts parent() { return new Exhausts(); } }
    public record ExhaustFluidTankStraps() implements Leaf<Exhausts> {
        public Exhausts parent() { return new Exhausts(); }
    }

    // Fuelling: what the vehicle's fuel is kept in
    public record Fuelling() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }
    public record FuelTank() implements Leaf<Fuelling> { public Fuelling parent() { return new Fuelling(); } }
    public record FuelTankStraps() implements Leaf<Fuelling> { public Fuelling parent() { return new Fuelling(); } }

    // AirSupply: what the air is kept in that works a vehicle's brakes and holds it up
    public record AirSupply() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }
    public record AirTank() implements Leaf<AirSupply> { public AirSupply parent() { return new AirSupply(); } }

    // Batteries: what the current that starts the engine is kept in
    public record Batteries() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }
    public record BatteryCase() implements Leaf<Batteries> { public Batteries parent() { return new Batteries(); } }
    public record BatteryPlates() implements Leaf<Batteries> { public Batteries parent() { return new Batteries(); } }
    public record BatteryBox() implements Leaf<Batteries> { public Batteries parent() { return new Batteries(); } }
    public record BatteryBoxLid() implements Leaf<Batteries> { public Batteries parent() { return new Batteries(); } }

    // Couplings: what a trailer is drawn by
    public record Couplings() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }
    public record FifthWheel() implements Leaf<Couplings> { public Couplings parent() { return new Couplings(); } }
    public record FifthWheelPin() implements Leaf<Couplings> { public Couplings parent() { return new Couplings(); } }
    public record FifthWheelBracket() implements Leaf<Couplings> {
        public Couplings parent() { return new Couplings(); }
    }
    public record LockJaw() implements Leaf<Couplings> { public Couplings parent() { return new Couplings(); } }
    public record JawYoke() implements Leaf<Couplings> { public Couplings parent() { return new Couplings(); } }
    public record JawSpring() implements Leaf<Couplings> { public Couplings parent() { return new Couplings(); } }
    public record JawLever() implements Leaf<Couplings> { public Couplings parent() { return new Couplings(); } }
    public record JawHandle() implements Leaf<Couplings> { public Couplings parent() { return new Couplings(); } }
    public record TrailerPin() implements Leaf<Couplings> { public Couplings parent() { return new Couplings(); } }

    // Landing: what a trailer stands on in front when nothing draws it
    public record Landing() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }
    public record LandingLeg() implements Leaf<Landing> { public Landing parent() { return new Landing(); } }
    public record LegSlide() implements Leaf<Landing> { public Landing parent() { return new Landing(); } }
    public record LandingFoot() implements Leaf<Landing> { public Landing parent() { return new Landing(); } }
    public record LegBrace() implements Leaf<Landing> { public Landing parent() { return new Landing(); } }
    public record LegShaft() implements Leaf<Landing> { public Landing parent() { return new Landing(); } }
    public record LegCrank() implements Leaf<Landing> { public Landing parent() { return new Landing(); } }

    // Signs: what a vehicle is seen and known by
    public record Signs() implements L1<VehiclePart> { public VehiclePart parent() { return new VehiclePart(); } }
    public record RearLamp() implements Leaf<Signs> { public Signs parent() { return new Signs(); } }
    public record MarkerLamp() implements Leaf<Signs> { public Signs parent() { return new Signs(); } }
    public record LampHousing() implements Leaf<Signs> { public Signs parent() { return new Signs(); } }
    public record LampLens() implements Leaf<Signs> { public Signs parent() { return new Signs(); } }
    public record LampBeam() implements Leaf<Signs> { public Signs parent() { return new Signs(); } }
    public record TurnLamp() implements Leaf<Signs> { public Signs parent() { return new Signs(); } }
    public record PlateLamp() implements Leaf<Signs> { public Signs parent() { return new Signs(); } }
    public record NumberPlate() implements Leaf<Signs> { public Signs parent() { return new Signs(); } }

    // BodyMounting: what a body rests on, where its frame is not its own
    public record BodyMounting() implements L1<VehiclePart> {
        public VehiclePart parent() { return new VehiclePart(); }
    }
    public record BodyMount() implements Leaf<BodyMounting> {
        public BodyMounting parent() { return new BodyMounting(); }
    }
}
