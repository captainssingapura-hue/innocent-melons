package melons.innocent.rack.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Rack parts: the kinds of part a test rack is made of, by what each does in it: what all of it stands on; what lifts a
 * wheel and says how hard it presses; what runs under a wheel as a road does; and what holds the vehicle's frame still.
 * The same kinds whatever stands on the rack, a car or a truck.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code RackParts.md}.
 */
public record RackParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("rack parts", new RackPart(), List.of(new Bed(), new Saddle(), new SlotBolts(),
                new Barrel(), new Ram(), new LoadCell(), new WheelPan(),
                new BeltFrame(), new Drum(), new RoadBelt(), new BeltMotor(),
                new Column(), new Riser(), new Jaw()),
                Meanings.INSTANCE.beside(RackParts.class));
    }

    /** The root: a part of a test rack. */
    public record RackPart() implements L0 {
    }

    // Footing: what it all stands on, and is held down by
    public record Footing() implements L1<RackPart> { public RackPart parent() { return new RackPart(); } }
    public record Bed() implements Leaf<Footing> { public Footing parent() { return new Footing(); } }
    public record Saddle() implements Leaf<Footing> { public Footing parent() { return new Footing(); } }
    public record SlotBolts() implements Leaf<Footing> { public Footing parent() { return new Footing(); } }

    // Posts: what lifts a wheel, one under each
    public record Posts() implements L1<RackPart> { public RackPart parent() { return new RackPart(); } }
    public record Barrel() implements Leaf<Posts> { public Posts parent() { return new Posts(); } }
    public record Ram() implements Leaf<Posts> { public Posts parent() { return new Posts(); } }
    public record LoadCell() implements Leaf<Posts> { public Posts parent() { return new Posts(); } }
    public record WheelPan() implements Leaf<Posts> { public Posts parent() { return new Posts(); } }

    // Roads: what runs under a wheel that turns
    public record Roads() implements L1<RackPart> { public RackPart parent() { return new RackPart(); } }
    public record BeltFrame() implements Leaf<Roads> { public Roads parent() { return new Roads(); } }
    public record Drum() implements Leaf<Roads> { public Roads parent() { return new Roads(); } }
    public record RoadBelt() implements Leaf<Roads> { public Roads parent() { return new Roads(); } }
    public record BeltMotor() implements Leaf<Roads> { public Roads parent() { return new Roads(); } }

    // Stands: what holds the frame still
    public record Stands() implements L1<RackPart> { public RackPart parent() { return new RackPart(); } }
    public record Column() implements Leaf<Stands> { public Stands parent() { return new Stands(); } }
    public record Riser() implements Leaf<Stands> { public Stands parent() { return new Stands(); } }
    public record Jaw() implements Leaf<Stands> { public Stands parent() { return new Stands(); } }
}
