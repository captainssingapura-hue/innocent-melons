package melons.innocent.physics.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.L3;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Movements: the kinds of thing a body does with itself over time, passing from posture to posture
 * ({@link Postures}). Told apart first by what a movement is for: staying as it is; the legs; the hands; the head
 * and trunk; the whole of the body at once; several movements of parts held together as one; two bodies together;
 * and what is done to a body and not by it. Which parts a movement needs, what carries it through its phases and
 * how a figure holds it are said apart from this tree, which says only what kinds there are.
 *
 * <p>Every kind is a branch with its {@link Generic} leaf, and the kinds told more finely are under it: a march is
 * a kind of walk, and the quick march and the parade step kinds of march. Adding a kind adds a leaf or a branch
 * and changes no node already there; until it is given a way of its own it is taken as the generic above it
 * ({@link Defaults}). A branch at the third level is as deep as the taxonomy goes, so the marches told apart are
 * plain leaves.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code Movements.md}.
 */
public record Movements() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("movements", new Movement(), leaves(), Meanings.INSTANCE.beside(Movements.class));
    }

    /** Its leaves, as listed: for whoever only searches the tree and has no use for what its nodes mean. */
    public List<Leaf<?>> leaves() {
        return List.of(new GenericMovement(), new GenericIdling(),
                new GenericWalk(), new GenericMarch(), new QuickMarch(), new ParadeStep(),
                new BritishQuickMarch(), new BritishSlowMarch(), new GenericSneak(),
                new GenericRun(), new GenericSprint(), new GenericTurn(), new GenericSidestep(),
                new GenericDanceStep(), new GenericHold(), new GenericOneHanded(), new GenericTwoHanded(),
                new GenericCarry(), new GenericAim(), new GenericThrow(), new GenericReach(),
                new GenericHandFigure(), new GenericLook(), new GenericNod(), new GenericBow(), new GenericLean(),
                new GenericTwist(), new GenericJump(), new GenericLand(), new GenericHover(),
                new GenericSomersault(), new TuckedSomersault(), new GenericRoll(), new GenericHandWalk(),
                new GenericMartialArt(), new GenericPunch(), new GenericKick(), new GenericGuard(),
                new GenericAthletics(), new GenericLongJump(), new GenericDanceHold(), new GenericHandshake(),
                new GenericSparring(), new GenericStagger(), new GenericFall());
    }

    /** The root: a kind of thing a body does with itself over time. */
    public record Movement() implements L0 {
    }

    public record GenericMovement() implements Leaf<Movement>, Generic {
        public Movement parent() { return new Movement(); }
    }

    // Keeping: staying in a posture

    public record Keeping() implements L1<Movement> { public Movement parent() { return new Movement(); } }
    public record Idling() implements L2<Keeping> { public Keeping parent() { return new Keeping(); } }
    public record GenericIdling() implements Leaf<Idling>, Generic { public Idling parent() { return new Idling(); } }

    // OfTheLegs: what the legs do, and so how a body goes on them

    public record OfTheLegs() implements L1<Movement> { public Movement parent() { return new Movement(); } }
    public record Walk() implements L2<OfTheLegs> { public OfTheLegs parent() { return new OfTheLegs(); } }
    public record GenericWalk() implements Leaf<Walk>, Generic { public Walk parent() { return new Walk(); } }
    public record March() implements L3<Walk> { public Walk parent() { return new Walk(); } }
    public record GenericMarch() implements Leaf<March>, Generic { public March parent() { return new March(); } }
    public record QuickMarch() implements Leaf<March> { public March parent() { return new March(); } }
    public record ParadeStep() implements Leaf<March> { public March parent() { return new March(); } }
    public record BritishQuickMarch() implements Leaf<March> { public March parent() { return new March(); } }
    public record BritishSlowMarch() implements Leaf<March> { public March parent() { return new March(); } }
    public record Sneak() implements L3<Walk> { public Walk parent() { return new Walk(); } }
    public record GenericSneak() implements Leaf<Sneak>, Generic { public Sneak parent() { return new Sneak(); } }
    public record Run() implements L2<OfTheLegs> { public OfTheLegs parent() { return new OfTheLegs(); } }
    public record GenericRun() implements Leaf<Run>, Generic { public Run parent() { return new Run(); } }
    public record Sprint() implements L3<Run> { public Run parent() { return new Run(); } }
    public record GenericSprint() implements Leaf<Sprint>, Generic { public Sprint parent() { return new Sprint(); } }
    public record Turn() implements L2<OfTheLegs> { public OfTheLegs parent() { return new OfTheLegs(); } }
    public record GenericTurn() implements Leaf<Turn>, Generic { public Turn parent() { return new Turn(); } }
    public record Sidestep() implements L2<OfTheLegs> { public OfTheLegs parent() { return new OfTheLegs(); } }
    public record GenericSidestep() implements Leaf<Sidestep>, Generic {
        public Sidestep parent() { return new Sidestep(); }
    }
    public record DanceStep() implements L2<OfTheLegs> { public OfTheLegs parent() { return new OfTheLegs(); } }
    public record GenericDanceStep() implements Leaf<DanceStep>, Generic {
        public DanceStep parent() { return new DanceStep(); }
    }

    // OfTheHands: what the arms and hands do

    public record OfTheHands() implements L1<Movement> { public Movement parent() { return new Movement(); } }
    public record Hold() implements L2<OfTheHands> { public OfTheHands parent() { return new OfTheHands(); } }
    public record GenericHold() implements Leaf<Hold>, Generic { public Hold parent() { return new Hold(); } }
    public record OneHanded() implements L3<Hold> { public Hold parent() { return new Hold(); } }
    public record GenericOneHanded() implements Leaf<OneHanded>, Generic {
        public OneHanded parent() { return new OneHanded(); }
    }
    public record TwoHanded() implements L3<Hold> { public Hold parent() { return new Hold(); } }
    public record GenericTwoHanded() implements Leaf<TwoHanded>, Generic {
        public TwoHanded parent() { return new TwoHanded(); }
    }
    public record Carry() implements L2<OfTheHands> { public OfTheHands parent() { return new OfTheHands(); } }
    public record GenericCarry() implements Leaf<Carry>, Generic { public Carry parent() { return new Carry(); } }
    public record Aim() implements L2<OfTheHands> { public OfTheHands parent() { return new OfTheHands(); } }
    public record GenericAim() implements Leaf<Aim>, Generic { public Aim parent() { return new Aim(); } }
    public record Throw() implements L2<OfTheHands> { public OfTheHands parent() { return new OfTheHands(); } }
    public record GenericThrow() implements Leaf<Throw>, Generic { public Throw parent() { return new Throw(); } }
    public record Reach() implements L2<OfTheHands> { public OfTheHands parent() { return new OfTheHands(); } }
    public record GenericReach() implements Leaf<Reach>, Generic { public Reach parent() { return new Reach(); } }
    public record HandFigure() implements L2<OfTheHands> { public OfTheHands parent() { return new OfTheHands(); } }
    public record GenericHandFigure() implements Leaf<HandFigure>, Generic {
        public HandFigure parent() { return new HandFigure(); }
    }

    // OfHeadAndTrunk: what the head and the trunk do

    public record OfHeadAndTrunk() implements L1<Movement> { public Movement parent() { return new Movement(); } }
    public record Look() implements L2<OfHeadAndTrunk> {
        public OfHeadAndTrunk parent() { return new OfHeadAndTrunk(); }
    }
    public record GenericLook() implements Leaf<Look>, Generic { public Look parent() { return new Look(); } }
    public record Nod() implements L2<OfHeadAndTrunk> {
        public OfHeadAndTrunk parent() { return new OfHeadAndTrunk(); }
    }
    public record GenericNod() implements Leaf<Nod>, Generic { public Nod parent() { return new Nod(); } }
    public record Bow() implements L2<OfHeadAndTrunk> {
        public OfHeadAndTrunk parent() { return new OfHeadAndTrunk(); }
    }
    public record GenericBow() implements Leaf<Bow>, Generic { public Bow parent() { return new Bow(); } }
    public record Lean() implements L2<OfHeadAndTrunk> {
        public OfHeadAndTrunk parent() { return new OfHeadAndTrunk(); }
    }
    public record GenericLean() implements Leaf<Lean>, Generic { public Lean parent() { return new Lean(); } }
    public record Twist() implements L2<OfHeadAndTrunk> {
        public OfHeadAndTrunk parent() { return new OfHeadAndTrunk(); }
    }
    public record GenericTwist() implements Leaf<Twist>, Generic { public Twist parent() { return new Twist(); } }

    // OfTheWhole: what the whole body does at once

    public record OfTheWhole() implements L1<Movement> { public Movement parent() { return new Movement(); } }
    public record Jump() implements L2<OfTheWhole> { public OfTheWhole parent() { return new OfTheWhole(); } }
    public record GenericJump() implements Leaf<Jump>, Generic { public Jump parent() { return new Jump(); } }
    public record Land() implements L2<OfTheWhole> { public OfTheWhole parent() { return new OfTheWhole(); } }
    public record GenericLand() implements Leaf<Land>, Generic { public Land parent() { return new Land(); } }
    public record Hover() implements L2<OfTheWhole> { public OfTheWhole parent() { return new OfTheWhole(); } }
    public record GenericHover() implements Leaf<Hover>, Generic { public Hover parent() { return new Hover(); } }
    public record Somersault() implements L2<OfTheWhole> { public OfTheWhole parent() { return new OfTheWhole(); } }
    public record GenericSomersault() implements Leaf<Somersault>, Generic {
        public Somersault parent() { return new Somersault(); }
    }
    public record TuckedSomersault() implements Leaf<Somersault> {
        public Somersault parent() { return new Somersault(); }
    }
    public record Roll() implements L2<OfTheWhole> { public OfTheWhole parent() { return new OfTheWhole(); } }
    public record GenericRoll() implements Leaf<Roll>, Generic { public Roll parent() { return new Roll(); } }
    public record HandWalk() implements L2<OfTheWhole> { public OfTheWhole parent() { return new OfTheWhole(); } }
    public record GenericHandWalk() implements Leaf<HandWalk>, Generic {
        public HandWalk parent() { return new HandWalk(); }
    }

    // Composed: movements of parts held together as one

    public record Composed() implements L1<Movement> { public Movement parent() { return new Movement(); } }
    public record MartialArt() implements L2<Composed> { public Composed parent() { return new Composed(); } }
    public record GenericMartialArt() implements Leaf<MartialArt>, Generic {
        public MartialArt parent() { return new MartialArt(); }
    }
    public record Punch() implements L3<MartialArt> { public MartialArt parent() { return new MartialArt(); } }
    public record GenericPunch() implements Leaf<Punch>, Generic { public Punch parent() { return new Punch(); } }
    public record Kick() implements L3<MartialArt> { public MartialArt parent() { return new MartialArt(); } }
    public record GenericKick() implements Leaf<Kick>, Generic { public Kick parent() { return new Kick(); } }
    public record Guard() implements L3<MartialArt> { public MartialArt parent() { return new MartialArt(); } }
    public record GenericGuard() implements Leaf<Guard>, Generic { public Guard parent() { return new Guard(); } }
    public record Athletics() implements L2<Composed> { public Composed parent() { return new Composed(); } }
    public record GenericAthletics() implements Leaf<Athletics>, Generic {
        public Athletics parent() { return new Athletics(); }
    }
    public record LongJump() implements L3<Athletics> { public Athletics parent() { return new Athletics(); } }
    public record GenericLongJump() implements Leaf<LongJump>, Generic {
        public LongJump parent() { return new LongJump(); }
    }

    // Together: what two bodies do with each other

    public record Together() implements L1<Movement> { public Movement parent() { return new Movement(); } }
    public record DanceHold() implements L2<Together> { public Together parent() { return new Together(); } }
    public record GenericDanceHold() implements Leaf<DanceHold>, Generic {
        public DanceHold parent() { return new DanceHold(); }
    }
    public record Handshake() implements L2<Together> { public Together parent() { return new Together(); } }
    public record GenericHandshake() implements Leaf<Handshake>, Generic {
        public Handshake parent() { return new Handshake(); }
    }
    public record Sparring() implements L2<Together> { public Together parent() { return new Together(); } }
    public record GenericSparring() implements Leaf<Sparring>, Generic {
        public Sparring parent() { return new Sparring(); }
    }

    // Forced: what is done to a body, and not by it

    public record Forced() implements L1<Movement> { public Movement parent() { return new Movement(); } }
    public record Stagger() implements L2<Forced> { public Forced parent() { return new Forced(); } }
    public record GenericStagger() implements Leaf<Stagger>, Generic {
        public Stagger parent() { return new Stagger(); }
    }
    public record Fall() implements L2<Forced> { public Forced parent() { return new Forced(); } }
    public record GenericFall() implements Leaf<Fall>, Generic { public Fall parent() { return new Fall(); } }
}
