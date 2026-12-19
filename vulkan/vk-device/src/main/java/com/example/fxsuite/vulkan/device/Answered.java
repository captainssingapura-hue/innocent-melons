package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.layout.Filling;

/**
 * How one group of a thing's triangles answers a ray that meets it: as what is drawn with {@code drawing} answers,
 * told {@code told}, whose colour scales the answer as it scales what is drawn.
 *
 * @param drawing the look the group is drawn with
 * @param told    what the group is told when it is drawn
 */
public record Answered(Drawing drawing, Filling told) {
}
