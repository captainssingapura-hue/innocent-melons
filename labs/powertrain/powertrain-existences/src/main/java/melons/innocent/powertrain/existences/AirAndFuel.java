package melons.innocent.powertrain.existences;

import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.powertrain.existences.EngineParts.Fluids;

/**
 * What presses more air into an engine than it would draw, what puts its fuel straight into its cylinders, what gathers
 * its burnt gas and cools some of it to be breathed again, with what joins their pipes, among its fluids
 * ({@link EngineParts}).
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code AirAndFuel.md}.
 * Their tree is the engine parts', {@link EngineParts#tree()}.
 */
public final class AirAndFuel {

    private AirAndFuel() {
    }

    // The turbocharger: two wheels on one shaft, the burnt gas turning the one and the other pressing the air
    public record Turbocharger() implements L2<Fluids> { public Fluids parent() { return new Fluids(); } }
    public record TurbineHousing() implements Leaf<Turbocharger> {
        public Turbocharger parent() { return new Turbocharger(); }
    }
    public record TurbineWheel() implements Leaf<Turbocharger> {
        public Turbocharger parent() { return new Turbocharger(); }
    }
    public record BearingHousing() implements Leaf<Turbocharger> {
        public Turbocharger parent() { return new Turbocharger(); }
    }
    public record CompressorCover() implements Leaf<Turbocharger> {
        public Turbocharger parent() { return new Turbocharger(); }
    }
    public record CompressorWheel() implements Leaf<Turbocharger> {
        public Turbocharger parent() { return new Turbocharger(); }
    }

    // The injection: from the fuel's pump to each cylinder
    public record Injection() implements L2<Fluids> { public Fluids parent() { return new Fluids(); } }
    public record FuelInjector() implements Leaf<Injection> { public Injection parent() { return new Injection(); } }
    public record FuelConnector() implements Leaf<Injection> { public Injection parent() { return new Injection(); } }
    public record FuelRail() implements Leaf<Injection> { public Injection parent() { return new Injection(); } }
    public record FuelPipe() implements Leaf<Injection> { public Injection parent() { return new Injection(); } }

    // The gas's cooling: some of the burnt gas cooled by the engine's water, and breathed again
    public record GasCooling() implements L2<Fluids> { public Fluids parent() { return new Fluids(); } }
    public record GasCooler() implements Leaf<GasCooling> { public GasCooling parent() { return new GasCooling(); } }
    public record WaterManifold() implements Leaf<GasCooling> {
        public GasCooling parent() { return new GasCooling(); }
    }
    public record CoolerStrap() implements Leaf<GasCooling> { public GasCooling parent() { return new GasCooling(); } }
    public record GasValvePipe() implements Leaf<GasCooling> {
        public GasCooling parent() { return new GasCooling(); }
    }
    public record GasCrossover() implements Leaf<GasCooling> {
        public GasCooling parent() { return new GasCooling(); }
    }
    public record GasVenturi() implements Leaf<GasCooling> { public GasCooling parent() { return new GasCooling(); } }
    public record GasMixerPipe() implements Leaf<GasCooling> {
        public GasCooling parent() { return new GasCooling(); }
    }

    // The exhaust manifolds: what gathers the burnt gas at the head, before the pipes that take it away
    public record ExhaustManifolds() implements L2<Fluids> { public Fluids parent() { return new Fluids(); } }
    public record ExhaustManifold() implements Leaf<ExhaustManifolds> {
        public ExhaustManifolds parent() { return new ExhaustManifolds(); }
    }
    public record ExhaustManifoldForTurbocharger() implements Leaf<ExhaustManifolds> {
        public ExhaustManifolds parent() { return new ExhaustManifolds(); }
    }

    // What joins one pipe to the next
    public record PipeJoints() implements L2<Fluids> { public Fluids parent() { return new Fluids(); } }
    public record PipeBand() implements Leaf<PipeJoints> { public PipeJoints parent() { return new PipeJoints(); } }
    public record ConnectingTube() implements Leaf<PipeJoints> {
        public PipeJoints parent() { return new PipeJoints(); }
    }
    public record ConnectingHose() implements Leaf<PipeJoints> {
        public PipeJoints parent() { return new PipeJoints(); }
    }
    public record HoseClamp() implements Leaf<PipeJoints> { public PipeJoints parent() { return new PipeJoints(); } }
}
