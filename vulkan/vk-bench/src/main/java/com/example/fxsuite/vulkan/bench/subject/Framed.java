package com.example.fxsuite.vulkan.bench.subject;

import com.example.fxsuite.vulkan.space.Mat4;

/**
 * How the bot stands and how its joints are turned, holding a posture: what every part of it is placed from.
 *
 * @param stood  where it stands, in the engine's frame, as low as its legs and its crouch bring it
 * @param joints how each of its joints is turned
 * @param thrust how hard its jets fire
 */
record Framed(Mat4 stood, Joints joints, double thrust) {
}
