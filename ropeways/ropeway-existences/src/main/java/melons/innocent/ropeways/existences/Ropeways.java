package melons.innocent.ropeways.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Ropeways: the kinds of lift there are, what each carries people in, and what one stands on. A lift is a rope in a
 * loop between two stations, over towers, with carriers hung from it; its kinds differ by how a carrier holds the
 * rope and by what the carrier is.
 *
 * <p>Only the kinds a ropeway built here needs are in it. Each node is a record, its parent in its type; what each
 * means is beside this class, in {@code Ropeways.md}.
 */
public record Ropeways() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("ropeways", new Ropeway(), List.of(
                new FixedGripChairlift(), new DetachableChairlift(), new GondolaLift(), new Chair(), new Cabin(),
                new LineTower(), new DriveStation(), new ReturnStation()),
                Meanings.INSTANCE.beside(Ropeways.class));
    }

    /** The root: anything of a ropeway: the lift as a whole, what it carries people in, and what it stands on. */
    public record Ropeway() implements L0 {
    }

    // A lift as a whole, from one station to the other.
    public record Installations() implements L1<Ropeway> {
        public Ropeway parent() { return new Ropeway(); }
    }
    public record Lifts() implements L2<Installations> { public Installations parent() { return new Installations(); } }
    public record FixedGripChairlift() implements Leaf<Lifts> { public Lifts parent() { return new Lifts(); } }
    public record DetachableChairlift() implements Leaf<Lifts> { public Lifts parent() { return new Lifts(); } }
    public record GondolaLift() implements Leaf<Lifts> { public Lifts parent() { return new Lifts(); } }

    // What people are carried in, hung from the rope.
    public record Carriers() implements L1<Ropeway> {
        public Ropeway parent() { return new Ropeway(); }
    }
    public record Hung() implements L2<Carriers> { public Carriers parent() { return new Carriers(); } }
    public record Chair() implements Leaf<Hung> { public Hung parent() { return new Hung(); } }
    public record Cabin() implements Leaf<Hung> { public Hung parent() { return new Hung(); } }

    // What a lift stands on and is driven from.
    public record Structures() implements L1<Ropeway> {
        public Ropeway parent() { return new Ropeway(); }
    }
    public record OnTheLine() implements L2<Structures> { public Structures parent() { return new Structures(); } }
    public record LineTower() implements Leaf<OnTheLine> { public OnTheLine parent() { return new OnTheLine(); } }
    public record AtAnEnd() implements L2<Structures> { public Structures parent() { return new Structures(); } }
    public record DriveStation() implements Leaf<AtAnEnd> { public AtAnEnd parent() { return new AtAnEnd(); } }
    public record ReturnStation() implements Leaf<AtAnEnd> { public AtAnEnd parent() { return new AtAnEnd(); } }
}
