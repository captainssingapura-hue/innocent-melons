package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * The car as it is drawn at a moment, between its last two steps: where its middle meets the road, in centimetres,
 * which way it heads, in degrees as a compass goes; how the road under it climbs and falls across to the right, and
 * how its body rolls, to the right, and pitches, nose up, on its springs, in radians; how far its body is pressed
 * down on them, in centimetres; how far its front wheels are turned, in degrees to the right; and how far it has
 * rolled, in centimetres.
 *
 * @param at      where its middle meets the road
 * @param heading which way it heads
 * @param climb   how steeply the road climbs under it
 * @param bank    how steeply the road falls across to the right
 * @param roll    how far its body rolls on its springs
 * @param pitch   how far its body pitches on its springs
 * @param heave   how far its body is pressed down
 * @param steer   how far its front wheels are turned
 * @param rolled  how far it has rolled
 */
record CarShown(Vec3 at, double heading, double climb, double bank, double roll, double pitch, double heave,
                double steer, double rolled) {
}
