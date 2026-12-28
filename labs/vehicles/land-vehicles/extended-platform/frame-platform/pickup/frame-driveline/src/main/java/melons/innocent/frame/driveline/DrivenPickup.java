package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import melons.innocent.frame.pickup.axles.RollingFrame;
import melons.innocent.frame.pickup.model.FrameSoFar;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Spinning;

import java.util.List;

/** A pickup's frame on its axles with what drives them in it, whichever size it is. */
public interface DrivenPickup {

    /** How far up from where they stand an axle's two wheels are, against the frame, in centimetres. */
    record Wheels(double left, double right) {
    }

    /** The frame on its axles. */
    RollingFrame rolling();

    /** It as its parts and how they are joined. */
    Platform platform();

    /** What carries the engine's turning to the rear axle. */
    RearDrive drive();

    /**
     * Where all that goes with its wheels has got to, the shafts that drive them too.
     *
     * @param front how far up from where they stand its front wheels are
     * @param back  and its rear ones
     */
    Posture posed(Wheels front, Wheels back);

    /** What the belts on its engine's front run round, and what blows through its radiator, as they turn. */
    List<Spinning> ahead();

    /** How fast its fans turn, in turns a minute, its engine at {@code revs} and running if it {@code fires}. */
    double fans(double revs, boolean fires);

    /**
     * Its front propeller shaft's form, its front wheels up so, the shaft turned {@code turn} radians as a screw going
     * ahead does.
     */
    Mesh frontShaft(Wheels front, double turn);

    /** It put together: the ground at nought, and the front axle's line at nought along. */
    default Assembled assembled() {
        return new FrameSoFar(rolling().frame()).stood(platform());
    }
}
