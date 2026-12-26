package melons.innocent.figures.walked;

import com.example.fxsuite.life.body.Dof;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Proportions;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.vulkan.flight.Reposed;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A Life figure at rest: seated, its thighs level before it and its shins hanging, its hands on its thighs; or lying
 * on its back at full length. It looks round as it is told: its neck and head turn first, as far as they do, and
 * what is left its spine twists. Placed by its pelvis, wherever its rig has that.
 *
 * @param proportions the figure's own
 * @param reposed     how it rests
 */
record Reposing(Proportions proportions, Reposed reposed) {

    /** How far a neck and a head turn together, and how far over its place a seated pelvis is, and a lying back. */
    private static final double HEAD = 70;
    private static final double SEATED = 10;
    private static final double BACK = 11;
    private static final double MIDDLE = 8;

    /** Its joints. */
    Rig rig() {
        final double head = Math.max(-HEAD, Math.min(HEAD, reposed.look()));
        final double twist = reposed.look() - head;
        final double[] leg = reposed.lying() ? new double[] {0, 0, 0, 0, 0, 0, 0} : new double[] {90, 0, 0, 90, 0, 0,
            0};
        final double[] arm = reposed.lying() ? new double[] {0, 6, 0, 4, 0} : new double[] {22, 4, 0, 66, 0};
        Pose pose = Pose.of(0, new double[] {0, 0, twist}, leg, leg, arm, arm);
        for (final Part part : new Part[] {Part.NECK, Part.HEAD}) {
            if (part.dofs().contains(Dof.NECK_TURN)) {
                pose = pose.with(part, Dof.NECK_TURN, head / 2);
            }
        }
        return new Rig(proportions, pose, false);
    }

    /** What takes a spot of the rig's own frame to the world, the figure {@code scale} of its full size. */
    Mat4 stands(final Rig rig, final double scale) {
        final V3 pelvis = rig.frame(Part.PELVIS).at();
        final Mat4 placed = reposed.at().times(new Sized(scale).matrix());
        if (!reposed.lying()) {
            return placed.times(new Mat4(new Vec3(-pelvis.x(), SEATED - pelvis.y(), -pelvis.z())));
        }
        // turned onto its back, its head toward ahead, and lifted by as much as it is thick through its back
        return placed.times(new Mat4(new Vec3(0, BACK, 0))).times(new Turned(new Vec3(0, 1, 0), 180).matrix()).times(
                new Turned(new Vec3(1, 0, 0), -90).matrix()).times(new Mat4(new Vec3(-pelvis.x(), -pelvis.y()
                        - MIDDLE, -pelvis.z())));
    }
}
