package melons.innocent.bodyshop.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Inside parts: the kinds of part the inside of a truck's cab is broken down into: its seats, what those stand on,
 * what a driver steers and drives by, and a sleeper's bed.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code InsideParts.md}.
 */
public record InsideParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("inside parts", new InsidePart(), List.of(
                new SeatPan(), new SeatBackFrame(), new SeatCushion(), new BackCushion(), new ArmRest(),
                new SeatBearer(), new SeatBase(), new SeatArm(), new SeatFrame(), new SeatTrack(), new SeatSpring(),
                new SeatDamper(), new SeatSkirt(), new SteeringWheelRim(), new SteeringWheelSpokes(), new HornPad(),
                new SteeringShaft(), new SteeringColumn(), new ColumnBracket(), new ColumnShroud(), new ColumnStalk(),
                new PedalBracket(), new Accelerator(), new BrakePedal(), new FootRest(),
                new BunkBeam(), new BunkPan(), new BunkFront(), new Mattress(), new BunkStrap(), new StrapBuckle(),
                new StrapAnchor(), new BunkNet()),
                Meanings.INSTANCE.beside(InsideParts.class));
    }

    /** The root: a part inside a cab. */
    public record InsidePart() implements L0 {
    }

    // What is sat on
    public record Seating() implements L1<InsidePart> { public InsidePart parent() { return new InsidePart(); } }
    public record SeatPan() implements Leaf<Seating> { public Seating parent() { return new Seating(); } }
    public record SeatBackFrame() implements Leaf<Seating> { public Seating parent() { return new Seating(); } }
    public record SeatCushion() implements Leaf<Seating> { public Seating parent() { return new Seating(); } }
    public record BackCushion() implements Leaf<Seating> { public Seating parent() { return new Seating(); } }
    public record ArmRest() implements Leaf<Seating> { public Seating parent() { return new Seating(); } }

    // What a seat stands on
    public record SeatStand() implements L1<InsidePart> { public InsidePart parent() { return new InsidePart(); } }
    public record SeatBearer() implements Leaf<SeatStand> { public SeatStand parent() { return new SeatStand(); } }
    public record SeatBase() implements Leaf<SeatStand> { public SeatStand parent() { return new SeatStand(); } }
    public record SeatArm() implements Leaf<SeatStand> { public SeatStand parent() { return new SeatStand(); } }
    public record SeatFrame() implements Leaf<SeatStand> { public SeatStand parent() { return new SeatStand(); } }
    public record SeatTrack() implements Leaf<SeatStand> { public SeatStand parent() { return new SeatStand(); } }
    public record SeatSpring() implements Leaf<SeatStand> { public SeatStand parent() { return new SeatStand(); } }
    public record SeatDamper() implements Leaf<SeatStand> { public SeatStand parent() { return new SeatStand(); } }
    public record SeatSkirt() implements Leaf<SeatStand> { public SeatStand parent() { return new SeatStand(); } }

    // What it is steered by
    public record SteeringControl() implements L1<InsidePart> {
        public InsidePart parent() { return new InsidePart(); }
    }
    public record SteeringWheelRim() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }
    public record SteeringWheelSpokes() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }
    public record HornPad() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }
    public record SteeringShaft() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }
    public record SteeringColumn() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }
    public record ColumnBracket() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }
    public record ColumnShroud() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }
    public record ColumnStalk() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }

    // What feet are on
    public record FootControl() implements L1<InsidePart> { public InsidePart parent() { return new InsidePart(); } }
    public record PedalBracket() implements Leaf<FootControl> {
        public FootControl parent() { return new FootControl(); }
    }
    public record Accelerator() implements Leaf<FootControl> {
        public FootControl parent() { return new FootControl(); }
    }
    public record BrakePedal() implements Leaf<FootControl> {
        public FootControl parent() { return new FootControl(); }
    }
    public record FootRest() implements Leaf<FootControl> { public FootControl parent() { return new FootControl(); } }

    // What is slept on
    public record Sleeping() implements L1<InsidePart> { public InsidePart parent() { return new InsidePart(); } }
    public record BunkBeam() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
    public record BunkPan() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
    public record BunkFront() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
    public record Mattress() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
    public record BunkStrap() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
    public record StrapBuckle() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
    public record StrapAnchor() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
    public record BunkNet() implements Leaf<Sleeping> { public Sleeping parent() { return new Sleeping(); } }
}
