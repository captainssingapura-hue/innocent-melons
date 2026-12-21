package melons.innocent.figures.posed;

import com.example.fxsuite.life.body.Gait;
import com.example.fxsuite.life.body.March;
import com.example.fxsuite.life.body.Move;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.physics.existences.Movements;

import java.util.Optional;

/**
 * How a figure on its feet carries what a posture does not say: its pelvis turning, dropping and tipping, its chest
 * turned back against it, its head kept looking ahead and its arms swinging, as the body shop's gait has a person
 * through a stride, or its drill a marcher. It is read at the very point of the stride the posture's feet are at,
 * so body and feet agree: the core counts a turn of the gait from the left foot coming down, and the gait from the
 * right heel striking, half a turn later. Its legs are said apart, by where the feet are.
 *
 * <p>A march is a march only while the figure goes: standing still in step it stands as anyone stands. The Chinese
 * drill's quick march and parade step are the body shop's own; the British quick march is carried as the quick
 * march, and the British slow march as a slow walk, since the body shop has neither.
 *
 * @param going the way of going on foot: a leaf of the movements' tree
 */
record Gaited(Leaf<?> going) {

    /** Slower than this, in centimetres a second, a marcher stands as anyone stands. */
    private static final double MARCHING = 30;
    /** How far the gait's stride is from the core's turn of the gait: the right heel strikes half a turn on. */
    private static final double RIGHT_STRIKES = 0.5;

    /** How {@code on} carries itself, its hands both held as {@code holding} says. */
    Pose of(final OnFeet on, final boolean holding) {
        final double stride = on.strode() + RIGHT_STRIKES;
        final double speed = Math.hypot(on.going().across(), on.going().along());
        return drill().filter(move -> speed > MARCHING)
                .map(move -> March.INSTANCE.at(move, stride, 0, holding))
                .orElseGet(() -> Gait.at(stride, speed, 0, holding));
    }

    /** The body shop's drill for the way of going, where it has one. */
    private Optional<Move> drill() {
        return switch (going) {
            case Movements.QuickMarch quick -> Optional.of(Move.QUICK_MARCH);
            case Movements.ParadeStep parade -> Optional.of(Move.PARADE_STEP);
            case Movements.BritishQuickMarch british -> Optional.of(Move.QUICK_MARCH);
            default -> Optional.empty();
        };
    }
}
