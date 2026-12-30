package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Umbrella;

/**
 * A machine in a run of several, which the figure may take and leave ({@link Together}): one on a road, by its engine
 * ({@link RoadMount}), or any on the ground or in the air, wherever it stands ({@link Boardable}).
 */
interface Mount {

    /** How slow it must go for whoever is in it to get out, in centimetres a second. */
    double SLOW = 200;

    /** What it is called, as the hints over the picture say it. */
    String name();

    /** How it goes, stepped in the walks' fixed steps. */
    Roaming roaming();

    /** How it lies where it is. */
    Frame lies();

    /** Where it meets the ground, in centimetres. */
    Vec3 at();

    /** Which way it heads, in degrees as a compass goes. */
    double heading();

    /** How fast it goes, in centimetres a second. */
    double speed();

    /** How far one whose feet are at {@code feet} is from it, in centimetres; endless, where it is not at hand. */
    double off(Vec3 feet);

    /** Where one who gets out is set down, {@code over} what is there. */
    Vec3 beside(double over);

    /** Told whether anyone is in it from now on, and whether it is heard. */
    void held(boolean in, boolean heard);

    /** The room it fills as it stands, as a thing of the scene. */
    Umbrella standing();

    /** Why whoever is in it cannot get out now; nothing said, where they can. */
    default String keeps() {
        return speed() < SLOW ? "" : "SLOW DOWN TO GET OUT";
    }

    /** A step gone by with nobody in it and it at a stand. */
    default void rests() {
    }

    /** It drawn by {@code pass}, {@code blend} of the way between its last two steps: all, or but its windows. */
    default void drawn(final Pass pass, final Camera camera, final double blend) {
        roaming().drawn(pass, camera, blend);
    }

    /** What of it is seen through and has not been drawn yet, after all else. */
    default void seenThrough(final Pass pass, final Camera camera, final double blend) {
    }
}
