package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Where a figure's head is and how it is held: where its eyes are, which way its face is turned and which way the
 * crown of its head points, each one long. The view from its own eyes is taken from that and nothing else, so a
 * figure lying on its back looks up, and one seated looks where its head is turned.
 *
 * @param eyes   where its eyes are
 * @param facing the way its face is turned
 * @param crown  the way the crown of its head points, square to that
 */
public record Gaze(Vec3 eyes, Vec3 facing, Vec3 crown) {
}
