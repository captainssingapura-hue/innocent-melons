package melons.innocent.core.walk;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Arm;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Holding;
import melons.innocent.core.posture.Offer;
import melons.innocent.core.posture.Offers;
import melons.innocent.core.posture.Priority;
import melons.innocent.core.posture.Swinging;
import melons.innocent.physics.existences.Defaults;
import melons.innocent.physics.existences.Movements;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * What a walker's arms are doing: each hand held as the movement that wants it most would have it. Whatever its
 * legs do offers both arms as its accompaniment, left free to swing. Each thing its hands keep hold of offers the
 * hand or hands it takes, as what that hold is for; so a sword has one hand and the other arm still swings, and
 * a melon carried has both. Two holds that want one hand as much is a tie: the later taken up has it, and what
 * is to be said of it goes with the hands.
 *
 * <p>How a kind of hold has the hands is bound to a leaf of the movements' tree and found from the kind held,
 * at that leaf or at the generic of the nearest branch above it: a hold nobody has said anything of is held as
 * any hold is. Where a hand is, is said against the chest, for a body whose hips are 95 cm up, and scaled to
 * the walker's own.
 *
 * <p>The tree is searched only for a walker that holds something. A march, for now, leaves its arms free as a
 * walk does: its arms are not swung by the drill until a figure's reaching for a nearly straight arm is steady.
 */
record Holds() {

    /** The hips' height the places are for. */
    private static final double OWN = 95;


    /** How one kind of hold has the hands: where each it takes is, against the chest. */
    private record Grip(Optional<Spot> left, Optional<Spot> right) {
    }

    /** The ways of holding there are, each bound to its leaf. */
    private Map<Leaf<?>, Grip> bound() {
        final Map<Leaf<?>, Grip> bound = new LinkedHashMap<>();
        // any hold at all, and a sword: the right hand before the hip, the left free
        bound.put(new Movements.GenericHold(), new Grip(Optional.empty(), Optional.of(new Spot(22, -42, 24))));
        // a melon carried: a hand each side of it, held out before the belly
        bound.put(new Movements.GenericCarry(),
                new Grip(Optional.of(new Spot(-16, -46, 42)), Optional.of(new Spot(16, -46, 42))));
        // a long gun: the right hand back at the hip, the left out along it
        bound.put(new Movements.GenericTwoHanded(),
                new Grip(Optional.of(new Spot(-4, -36, 42)), Optional.of(new Spot(17, -44, 14))));
        return bound;
    }

    /** What {@code walker}'s arms are doing, how a kind of hold has the hands being looked for in {@code movements}. */
    Hands of(final Walker walker, final Defaults movements) {
        if (walker.holds().isEmpty()) {
            return new Hands();
        }
        final double times = walker.sizes().hips() / OWN;
        final Offer<Arm> swung = new Offer<>(walker.gait(), Priority.ACCOMPANYING, new Swinging());
        final List<Offer<Arm>> left = new ArrayList<>(List.of(swung));
        final List<Offer<Arm>> right = new ArrayList<>(List.of(swung));
        final Map<Leaf<?>, Grip> bound = bound();
        for (final Leaf<?> hold : walker.holds()) {
            final Optional<Grip> grip = movements.found(hold, bound);
            grip.flatMap(Grip::left).ifPresent(at -> left.add(
                    new Offer<>(hold, Priority.PURPOSED, new Holding(at.times(times)))));
            grip.flatMap(Grip::right).ifPresent(at -> right.add(
                    new Offer<>(hold, Priority.PURPOSED, new Holding(at.times(times)))));
        }
        final Offers<Arm> lefts = new Offers<>(left);
        final Offers<Arm> rights = new Offers<>(right);
        final List<String> warned = new ArrayList<>();
        lefts.warned("its left hand").ifPresent(warned::add);
        rights.warned("its right hand").ifPresent(warned::add);
        return new Hands(lefts.held().orElse(swung).part(), rights.held().orElse(swung).part(), warned);
    }
}
