package melons.innocent.powertrain.existences;

import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.powertrain.existences.EngineParts.EnginePart;

/**
 * What an engine turns by the belt on its front, among its parts ({@link EngineParts}): the belt, the pulleys it runs
 * round, what those turn, and what holds them there.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code AccessoryParts.md}.
 * Their tree is the engine parts', {@link EngineParts#tree()}.
 */
public final class AccessoryParts {

    private AccessoryParts() {
    }

    // Accessories: what the engine turns by the belt on its front, but for its water pump, which is among its fluids
    public record Accessories() implements L1<EnginePart> {
        public EnginePart parent() { return new EnginePart(); }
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
