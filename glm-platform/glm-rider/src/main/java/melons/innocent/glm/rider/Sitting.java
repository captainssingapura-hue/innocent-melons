package melons.innocent.glm.rider;

import com.example.fxsuite.life.body.Dof;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Rig;

import java.util.List;
import java.util.Locale;

/**
 * How a figure sits, as found ({@link Seated}): its pose; the body held so, hanging from where it sits; and how far,
 * in the world's centimetres, each reach is missed: each hand's two points along what it holds, the right hand's
 * first, then the left's; then the right foot's and the left's.
 *
 * @param pose   how it holds itself
 * @param rig    its body held so, in its own frame, where it sits at nought
 * @param misses how far each reach is missed, cm
 */
public record Sitting(Pose pose, Rig rig, List<Double> misses) {

    /** Its misses copied. */
    public Sitting {
        misses = List.copyOf(misses);
    }

    /** How far the worst reach is missed, cm. */
    public double worst() {
        return misses.stream().mapToDouble(Double::doubleValue).max().orElse(0);
    }

    /** How it sits, in words: how far each reach is missed, how its hips, knees and back are held. */
    public String said() {
        return String.format(Locale.ROOT, "Hands off the grips %.1f and %.1f cm, feet off the pegs %.1f and %.1f cm%n"
                + "Hips forward %.0f°, knees bent %.0f°, back bent %.0f°, pelvis tipped %.0f°",
                Math.max(misses.get(0), misses.get(1)), Math.max(misses.get(2), misses.get(3)), misses.get(4),
                misses.get(5), pose.get(Part.RIGHT_THIGH, Dof.HIP_FORWARD), pose.get(Part.RIGHT_SHIN, Dof.KNEE),
                pose.get(Part.ABDOMEN, Dof.SPINE_BEND) + pose.get(Part.CHEST, Dof.SPINE_BEND),
                pose.get(Part.PELVIS, Dof.TILT));
    }
}
