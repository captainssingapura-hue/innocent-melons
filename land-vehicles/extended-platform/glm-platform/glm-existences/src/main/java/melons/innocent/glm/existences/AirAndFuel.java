package melons.innocent.glm.existences;

import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.glm.existences.EngineParts.Fluids;

/**
 * What presses more air into an engine than it would draw, and what puts its fuel straight into its cylinders, among
 * its fluids ({@link EngineParts}).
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
}
