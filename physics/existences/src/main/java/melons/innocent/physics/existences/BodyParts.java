package melons.innocent.physics.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Body parts: the kinds of part a body may have, as coarsely as a movement speaks of them. The middle the limbs
 * hang from, the limbs, what a limb ends in and bears or holds with, and what is fixed to a body and not moved by
 * it. These are kinds and not a body's make-up: a foot belongs to a leg and is no kind of leg, and a left leg is a
 * leg placed on the left. Which parts a body has, how many and what joins what, is said of its plan
 * ({@link BodyPlans}), apart from this tree.
 *
 * <p>Every kind is a branch with its {@link Generic} leaf, so a finer kind of leg or of hand can be added under it
 * and nothing that named the kind changes.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code BodyParts.md}.
 */
public record BodyParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("body parts", new BodyPart(), List.of(new GenericPart(), new GenericTrunk(),
                new GenericNeck(), new GenericHead(), new GenericLeg(), new GenericArm(), new GenericTail(),
                new GenericWing(), new GenericFoot(), new GenericHand(), new GenericPaw(), new GenericMount()),
                Meanings.INSTANCE.beside(BodyParts.class));
    }

    /** The root: a kind of part of a body. */
    public record BodyPart() implements L0 {
    }

    public record GenericPart() implements Leaf<BodyPart>, Generic {
        public BodyPart parent() { return new BodyPart(); }
    }

    // Middle: what the limbs hang from

    public record Middle() implements L1<BodyPart> { public BodyPart parent() { return new BodyPart(); } }
    public record Trunk() implements L2<Middle> { public Middle parent() { return new Middle(); } }
    public record GenericTrunk() implements Leaf<Trunk>, Generic { public Trunk parent() { return new Trunk(); } }
    public record Neck() implements L2<Middle> { public Middle parent() { return new Middle(); } }
    public record GenericNeck() implements Leaf<Neck>, Generic { public Neck parent() { return new Neck(); } }
    public record Head() implements L2<Middle> { public Middle parent() { return new Middle(); } }
    public record GenericHead() implements Leaf<Head>, Generic { public Head parent() { return new Head(); } }

    // Limb: what hangs from the middle and is moved from it

    public record Limb() implements L1<BodyPart> { public BodyPart parent() { return new BodyPart(); } }
    public record Leg() implements L2<Limb> { public Limb parent() { return new Limb(); } }
    public record GenericLeg() implements Leaf<Leg>, Generic { public Leg parent() { return new Leg(); } }
    public record Arm() implements L2<Limb> { public Limb parent() { return new Limb(); } }
    public record GenericArm() implements Leaf<Arm>, Generic { public Arm parent() { return new Arm(); } }
    public record Tail() implements L2<Limb> { public Limb parent() { return new Limb(); } }
    public record GenericTail() implements Leaf<Tail>, Generic { public Tail parent() { return new Tail(); } }
    public record Wing() implements L2<Limb> { public Limb parent() { return new Limb(); } }
    public record GenericWing() implements Leaf<Wing>, Generic { public Wing parent() { return new Wing(); } }

    // End: what a limb ends in, and bears or holds with

    public record End() implements L1<BodyPart> { public BodyPart parent() { return new BodyPart(); } }
    public record Foot() implements L2<End> { public End parent() { return new End(); } }
    public record GenericFoot() implements Leaf<Foot>, Generic { public Foot parent() { return new Foot(); } }
    public record Hand() implements L2<End> { public End parent() { return new End(); } }
    public record GenericHand() implements Leaf<Hand>, Generic { public Hand parent() { return new Hand(); } }
    public record Paw() implements L2<End> { public End parent() { return new End(); } }
    public record GenericPaw() implements Leaf<Paw>, Generic { public Paw parent() { return new Paw(); } }

    // Fixture: fixed to the body, and not moved by it

    public record Fixture() implements L1<BodyPart> { public BodyPart parent() { return new BodyPart(); } }
    public record Mount() implements L2<Fixture> { public Fixture parent() { return new Fixture(); } }
    public record GenericMount() implements Leaf<Mount>, Generic { public Mount parent() { return new Mount(); } }
}
