package melons.innocent.demos.aotai.ride;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * The motorcycle as it is drawn at a moment, between its last two steps: where it is, in centimetres, which way it
 * heads, in degrees as a compass goes, how far it leans from upright as it is drawn and how steeply it climbs, in
 * radians, how far its bars are turned, in degrees, to the right as it is more, and how far it has rolled.
 *
 * @param at      where it meets the ground
 * @param heading which way it heads
 * @param lean    how far it leans, to the right as it is more: a little more than its balance, for its tyres' width
 * @param climb   how steeply it climbs
 * @param bars    how far its bars are turned
 * @param rolled  how far it has rolled, in centimetres
 */
record Shown(Vec3 at, double heading, double lean, double climb, double bars, double rolled) {
}
