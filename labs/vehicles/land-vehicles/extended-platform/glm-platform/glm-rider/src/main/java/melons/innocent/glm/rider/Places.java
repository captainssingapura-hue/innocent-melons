package melons.innocent.glm.rider;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Where a seated figure meets what it sits on, as that stands: where it sits; where each hand holds, at the middle of
 * what it closes round, and where that meets what it is held from, at its inner end, so the way along it is known;
 * where the ball of each foot rests. Each said by the figure's side, its right and its left as it sits facing ahead.
 * A motorcycle says its seat, its grips and its pegs ({@link BikeRidden#places}); a car's seat, its wheel and its
 * pedals, or a chair, would be another such set, sat on by the same solver ({@link Seated}).
 *
 * @param seat      where it sits
 * @param rightGrip where the right hand holds
 * @param leftGrip  where the left hand holds
 * @param rightPeg  where the right foot rests
 * @param leftPeg   where the left foot rests
 * @param rightBar  where what the right hand holds meets what holds it, at its inner end
 * @param leftBar   where what the left hand holds meets what holds it, at its inner end
 */
public record Places(Vec3 seat, Vec3 rightGrip, Vec3 leftGrip, Vec3 rightPeg, Vec3 leftPeg, Vec3 rightBar,
                     Vec3 leftBar) {
}
