package melons.innocent.physics.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Postures: how a body is borne and held at a moment, told apart by what bears it. On its feet; on other parts of
 * itself, its knees, its seat, its back or its hands; borne by nothing, in the air or on its jets; or joined to
 * another body. What bears a body decides which engine has it and which movements may begin from it, so that is
 * what the tree goes by; where each part then is belongs to the posture as it is held, not to its kind.
 *
 * <p>Every kind is a branch with its {@link Generic} leaf, so a finer kind of standing or of sitting can be added
 * under it and nothing that named the kind changes.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code Postures.md}.
 */
public record Postures() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("postures", new Posture(), List.of(new GenericPosture(), new GenericStanding(),
                new GenericCrouched(), new GenericOnOneFoot(), new GenericKneeling(), new GenericSeated(),
                new GenericLying(), new GenericOnAllFours(), new GenericOnItsHands(), new GenericHanging(),
                new GenericInTheAir(), new GenericTucked(), new GenericOnJets(), new GenericInAHold(),
                new GenericHandInHand(), new GenericGrappled()), Meanings.INSTANCE.beside(Postures.class));
    }

    /** The root: how a body is borne and held at a moment. */
    public record Posture() implements L0 {
    }

    public record GenericPosture() implements Leaf<Posture>, Generic {
        public Posture parent() { return new Posture(); }
    }

    // OnItsFeet: borne on its feet

    public record OnItsFeet() implements L1<Posture> { public Posture parent() { return new Posture(); } }
    public record Standing() implements L2<OnItsFeet> { public OnItsFeet parent() { return new OnItsFeet(); } }
    public record GenericStanding() implements Leaf<Standing>, Generic {
        public Standing parent() { return new Standing(); }
    }
    public record Crouched() implements L2<OnItsFeet> { public OnItsFeet parent() { return new OnItsFeet(); } }
    public record GenericCrouched() implements Leaf<Crouched>, Generic {
        public Crouched parent() { return new Crouched(); }
    }
    public record OnOneFoot() implements L2<OnItsFeet> { public OnItsFeet parent() { return new OnItsFeet(); } }
    public record GenericOnOneFoot() implements Leaf<OnOneFoot>, Generic {
        public OnOneFoot parent() { return new OnOneFoot(); }
    }

    // OnOtherParts: borne on parts of itself other than its feet

    public record OnOtherParts() implements L1<Posture> { public Posture parent() { return new Posture(); } }
    public record Kneeling() implements L2<OnOtherParts> { public OnOtherParts parent() { return new OnOtherParts(); } }
    public record GenericKneeling() implements Leaf<Kneeling>, Generic {
        public Kneeling parent() { return new Kneeling(); }
    }
    public record Seated() implements L2<OnOtherParts> { public OnOtherParts parent() { return new OnOtherParts(); } }
    public record GenericSeated() implements Leaf<Seated>, Generic { public Seated parent() { return new Seated(); } }
    public record Lying() implements L2<OnOtherParts> { public OnOtherParts parent() { return new OnOtherParts(); } }
    public record GenericLying() implements Leaf<Lying>, Generic { public Lying parent() { return new Lying(); } }
    public record OnAllFours() implements L2<OnOtherParts> {
        public OnOtherParts parent() { return new OnOtherParts(); }
    }
    public record GenericOnAllFours() implements Leaf<OnAllFours>, Generic {
        public OnAllFours parent() { return new OnAllFours(); }
    }
    public record OnItsHands() implements L2<OnOtherParts> {
        public OnOtherParts parent() { return new OnOtherParts(); }
    }
    public record GenericOnItsHands() implements Leaf<OnItsHands>, Generic {
        public OnItsHands parent() { return new OnItsHands(); }
    }
    public record Hanging() implements L2<OnOtherParts> { public OnOtherParts parent() { return new OnOtherParts(); } }
    public record GenericHanging() implements Leaf<Hanging>, Generic {
        public Hanging parent() { return new Hanging(); }
    }

    // Unborne: borne by nothing it touches

    public record Unborne() implements L1<Posture> { public Posture parent() { return new Posture(); } }
    public record InTheAir() implements L2<Unborne> { public Unborne parent() { return new Unborne(); } }
    public record GenericInTheAir() implements Leaf<InTheAir>, Generic {
        public InTheAir parent() { return new InTheAir(); }
    }
    public record Tucked() implements L2<Unborne> { public Unborne parent() { return new Unborne(); } }
    public record GenericTucked() implements Leaf<Tucked>, Generic { public Tucked parent() { return new Tucked(); } }
    public record OnJets() implements L2<Unborne> { public Unborne parent() { return new Unborne(); } }
    public record GenericOnJets() implements Leaf<OnJets>, Generic { public OnJets parent() { return new OnJets(); } }

    // Joined: held with another body

    public record Joined() implements L1<Posture> { public Posture parent() { return new Posture(); } }
    public record InAHold() implements L2<Joined> { public Joined parent() { return new Joined(); } }
    public record GenericInAHold() implements Leaf<InAHold>, Generic {
        public InAHold parent() { return new InAHold(); }
    }
    public record HandInHand() implements L2<Joined> { public Joined parent() { return new Joined(); } }
    public record GenericHandInHand() implements Leaf<HandInHand>, Generic {
        public HandInHand parent() { return new HandInHand(); }
    }
    public record Grappled() implements L2<Joined> { public Joined parent() { return new Joined(); } }
    public record GenericGrappled() implements Leaf<Grappled>, Generic {
        public Grappled parent() { return new Grappled(); }
    }
}
