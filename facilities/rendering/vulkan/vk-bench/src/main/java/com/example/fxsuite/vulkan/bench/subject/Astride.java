package com.example.fxsuite.vulkan.bench.subject;

import com.example.fxsuite.avatar.look.Pose;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Holding;

import java.util.List;

/**
 * How the bot sits astride something it rides: its hands on two grips, its feet on two pegs, its trunk tipped toward
 * the grips, looking ahead. All of it is said from the seat, under its hips: right across, up, and ahead along, in
 * centimetres; and of its right side only, its left being the same.
 *
 * @param lean   how far its trunk is tipped ahead, in degrees
 * @param grip   where its right palm is
 * @param peg    where its right sole is
 * @param spread how far each leg is out to its side, in degrees
 */
public record Astride(double lean, Vec3 grip, Vec3 peg, double spread) {

    /** How high its hips are over what it sits on, and how high its ankle is over its sole. */
    private static final double UNDER = 9;
    private static final double SOLE = 9;
    /** How nearly straight a leg may be, of all its length. */
    private static final double STRAIGHT = 0.995;

    /** How it is framed so, built as {@code build} says and {@code times} its own size. */
    Framed framed(final Build build, final double times) {
        final double tipped = Math.toRadians(lean);
        // the grip from the middle the trunk tips about, and then as the trunk itself has it
        final double up = grip.y() / times + Joints.HIP - UNDER - Joints.MIDDLE;
        final double along = grip.z() / times;
        final Spot chest = new Spot(grip.x() / times, Joints.MIDDLE - Joints.SHOULDER + up * Math.cos(tipped)
                + along * Math.sin(tipped), along * Math.cos(tipped) - up * Math.sin(tipped));
        final Hands hands = new Hands(new Holding(new Spot(-chest.across(), chest.up(), chest.along())),
                new Holding(chest), List.of());
        final Pose sat = new Pose(lean, 0, 0, 40, 40, 6, 6, 50, 50, 0, 0, spread, 0, lean * 0.8, 0);
        final Legs legs = legs(times);
        return new Framed(new Sized(times).matrix().times(new Mat4(new Vec3(0, Joints.HIP - UNDER, 0))),
                new Joints(new Arms(build).held(sat, hands, 1), new Knees(0, 0), build, false).reaching(legs)
                        .tilted(new Soles(0, 0, 1, 0, 0, 1)), 0);
    }

    /** Both legs, each from its hip to its ankle over its peg, its knee ahead of the line between. */
    private Legs legs(final double times) {
        final double ahead = peg.z() / times;
        final double down = UNDER - peg.y() / times - SOLE;
        final double whole = Joints.THIGH + Joints.SHIN;
        final double far = Math.min(Math.hypot(ahead, down), whole * STRAIGHT);
        final double bent = 2 * Math.toDegrees(Math.acos(far / whole));
        final double thigh = Math.toDegrees(Math.atan2(ahead, down)) + bent / 2 + lean;
        return new Legs(thigh, bent, thigh, bent);
    }
}
