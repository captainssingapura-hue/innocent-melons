package melons.innocent.ropeways.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Ropeway parts: the kinds of part a ropeway is made of, by what each does in it. What a carrier hangs by; what a
 * chair is made of and what a cabin is; what the rope runs on along the line; and what drives it in a station.
 *
 * <p>Only the kinds a ropeway built here needs are in it. Each node is a record, its parent in its type; what each
 * means is beside this class, in {@code RopewayParts.md}.
 */
public record RopewayParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("ropeway parts", new RopewayPart(), List.of(
                new Grip(), new HangerArm(), new Pivot(), new Bail(), new SeatPan(), new Backrest(),
                new RestraintBar(), new Footrest(), new FloorFrame(), new Shell(), new Door(), new Pane(),
                new Bench(), new SkiRack(), new HaulRope(), new Bullwheel(), new Sheave(), new Shaft(),
                new CrossArm(), new SheaveBeam(), new DriveUnit(), new TensionCarriage(), new GuideRail()),
                Meanings.INSTANCE.beside(RopewayParts.class));
    }

    /** The root: a part of a ropeway, by what it does there. */
    public record RopewayPart() implements L0 {
    }

    // What a carrier hangs from the rope by.
    public record Hanging() implements L1<RopewayPart> {
        public RopewayPart parent() { return new RopewayPart(); }
    }
    public record Hangers() implements L2<Hanging> { public Hanging parent() { return new Hanging(); } }
    public record Grip() implements Leaf<Hangers> { public Hangers parent() { return new Hangers(); } }
    public record HangerArm() implements Leaf<Hangers> { public Hangers parent() { return new Hangers(); } }
    public record Pivot() implements Leaf<Hangers> { public Hangers parent() { return new Hangers(); } }

    // What a chair is made of.
    public record Seating() implements L1<RopewayPart> {
        public RopewayPart parent() { return new RopewayPart(); }
    }
    public record ChairParts() implements L2<Seating> { public Seating parent() { return new Seating(); } }
    public record Bail() implements Leaf<ChairParts> { public ChairParts parent() { return new ChairParts(); } }
    public record SeatPan() implements Leaf<ChairParts> { public ChairParts parent() { return new ChairParts(); } }
    public record Backrest() implements Leaf<ChairParts> { public ChairParts parent() { return new ChairParts(); } }
    public record RestraintBar() implements Leaf<ChairParts> { public ChairParts parent() { return new ChairParts(); } }
    public record Footrest() implements Leaf<ChairParts> { public ChairParts parent() { return new ChairParts(); } }

    // What a cabin is made of.
    public record Enclosing() implements L1<RopewayPart> {
        public RopewayPart parent() { return new RopewayPart(); }
    }
    public record CabinParts() implements L2<Enclosing> { public Enclosing parent() { return new Enclosing(); } }
    public record FloorFrame() implements Leaf<CabinParts> { public CabinParts parent() { return new CabinParts(); } }
    public record Shell() implements Leaf<CabinParts> { public CabinParts parent() { return new CabinParts(); } }
    public record Door() implements Leaf<CabinParts> { public CabinParts parent() { return new CabinParts(); } }
    public record Pane() implements Leaf<CabinParts> { public CabinParts parent() { return new CabinParts(); } }
    public record Bench() implements Leaf<CabinParts> { public CabinParts parent() { return new CabinParts(); } }
    public record SkiRack() implements Leaf<CabinParts> { public CabinParts parent() { return new CabinParts(); } }

    // What the rope runs on.
    public record Running() implements L1<RopewayPart> {
        public RopewayPart parent() { return new RopewayPart(); }
    }
    public record RopeAndWheels() implements L2<Running> { public Running parent() { return new Running(); } }
    public record HaulRope() implements Leaf<RopeAndWheels> {
        public RopeAndWheels parent() { return new RopeAndWheels(); }
    }
    public record Bullwheel() implements Leaf<RopeAndWheels> {
        public RopeAndWheels parent() { return new RopeAndWheels(); }
    }
    public record Sheave() implements Leaf<RopeAndWheels> {
        public RopeAndWheels parent() { return new RopeAndWheels(); }
    }
    public record TowerParts() implements L2<Running> { public Running parent() { return new Running(); } }
    public record Shaft() implements Leaf<TowerParts> { public TowerParts parent() { return new TowerParts(); } }
    public record CrossArm() implements Leaf<TowerParts> { public TowerParts parent() { return new TowerParts(); } }
    public record SheaveBeam() implements Leaf<TowerParts> { public TowerParts parent() { return new TowerParts(); } }

    // What moves the rope and handles carriers in a station.
    public record Driving() implements L1<RopewayPart> {
        public RopewayPart parent() { return new RopewayPart(); }
    }
    public record StationParts() implements L2<Driving> { public Driving parent() { return new Driving(); } }
    public record DriveUnit() implements Leaf<StationParts> {
        public StationParts parent() { return new StationParts(); }
    }
    public record TensionCarriage() implements Leaf<StationParts> {
        public StationParts parent() { return new StationParts(); }
    }
    public record GuideRail() implements Leaf<StationParts> {
        public StationParts parent() { return new StationParts(); }
    }
}
