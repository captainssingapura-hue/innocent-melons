package melons.innocent.physics.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Body plans: the kinds of body that move themselves, told apart by how the body is laid out and so by what it
 * can be doing. A body that stands upright on two legs with two arms free holds itself otherwise than one that
 * goes on all fours: it has other postures, and other things are told of its size. Two legs under a trunk with no
 * arms can walk and can do nothing with hands; a trunk with arms and no legs is the other way about. A plan is
 * listed here before any engine moves a body of it, and what an engine walks, the sizes it is told and the
 * postures it gives are typed to a leaf of this tree; so is every figure that is to be walked by it. Which parts
 * ({@link BodyParts}) a plan has is said of it apart from this tree.
 *
 * <p>This is a finer thing than how a mover meets a surface ({@link Movers}), which a man and a bird do alike.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code BodyPlans.md}.
 */
public record BodyPlans() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("body plans", new BodyPlan(), List.of(new Humanoid(), new LegsOnly(), new CatLike(),
                new TrunkWithArms()), Meanings.INSTANCE.beside(BodyPlans.class));
    }

    /** The root: a kind of body that moves itself. */
    public record BodyPlan() implements L0 {
    }

    // TwoLegged: upright on two legs

    public record TwoLegged() implements L1<BodyPlan> { public BodyPlan parent() { return new BodyPlan(); } }
    public record Humanoid() implements Leaf<TwoLegged> { public TwoLegged parent() { return new TwoLegged(); } }
    public record LegsOnly() implements Leaf<TwoLegged> { public TwoLegged parent() { return new TwoLegged(); } }

    // FourLegged: on all fours

    public record FourLegged() implements L1<BodyPlan> { public BodyPlan parent() { return new BodyPlan(); } }
    public record CatLike() implements Leaf<FourLegged> { public FourLegged parent() { return new FourLegged(); } }

    // Legless: on no legs of its own, carried by what it is set on

    public record Legless() implements L1<BodyPlan> { public BodyPlan parent() { return new BodyPlan(); } }
    public record TrunkWithArms() implements Leaf<Legless> { public Legless parent() { return new Legless(); } }
}
