package melons.innocent.extended.alone;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Moved;
import melons.innocent.extended.travel.Posture;

/**
 * How far a part has gone in its own frame, that frame standing where the part was put together with the rest.
 *
 * @param stands where its own frame stands
 * @param by     how it has gone, in that frame
 */
public record Gone(Vec3 stands, Mat4 by) {

    /** The same as a posture has it. */
    public Posture.Placed placed() {
        final Vec3 right = column(0);
        final Vec3 up = column(1);
        final Vec3 ahead = column(2);
        final Vec3 turned = right.times(stands.x()).plus(up.times(stands.y())).plus(ahead.times(stands.z()));
        return new Posture.Placed(new Moved(stands.plus(column(3)).minus(turned), right, up, ahead));
    }

    private Vec3 column(final int k) {
        return new Vec3(by.at(0, k), by.at(1, k), by.at(2, k));
    }
}
