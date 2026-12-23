package melons.innocent.extended.rear;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * Where a rear subframe's pieces run, on its right, said from the wheels' middle: {@code x} out from the vehicle's
 * middle, {@code y} over the wheels' middle, {@code z} ahead of the axle. Its two ends, at its mounts, are the
 * axle's own points and are not among these.
 *
 * @param tube the middle of the tube cross member, ahead of the axle, over the differential's nose
 * @param arm  the tube cross member from there out toward the front mount: three places
 * @param side a side member, from inside the tube cross member back toward the back mount: seven places
 * @param web  how high the pressed cross member's web lies
 */
public record SubframeRun(Vec3 tube, List<Vec3> arm, List<Vec3> side, double web) {

    public SubframeRun {
        arm = List.copyOf(arm);
        side = List.copyOf(side);
        if (arm.size() != 3 || side.size() != 7) {
            throw new IllegalArgumentException("three places along the arm and seven along the side member: "
                    + arm.size() + ", " + side.size());
        }
    }

    /** After the current large SUV's: every figure an estimate scaled from photographs of the part. */
    public SubframeRun() {
        this(new Vec3(0, 8, 22), List.of(new Vec3(18, 8, 22), new Vec3(29, 8.8, 23), new Vec3(36, 12.5, 26.5)),
                List.of(new Vec3(31, 8.8, 22.8), new Vec3(31.5, 3, 14), new Vec3(32, -4, 4), new Vec3(32, -8, -6),
                        new Vec3(32.5, -9.5, -16), new Vec3(34.5, -9.4, -23.5), new Vec3(38.5, -7, -27.8)), -9);
    }
}
