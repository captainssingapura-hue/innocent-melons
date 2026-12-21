package com.example.fxsuite.vulkan.flight;

/**
 * A flight's figure as a figure that draws itself is told it, between two steps: where it is and how it goes
 * ({@code shown}: its feet, which way it faces, how fast, how hard its jets work); what grounds it, which says
 * whether it is on its feet, how far it has walked and how high the ground is under each of its feet; how big it is
 * drawn, of its full size; and whether its head is to be left out, for the view from its own eyes.
 *
 * @param shown    where it is and how it goes
 * @param ground   what grounds it
 * @param scale    how big it is drawn, of its full size, about its feet
 * @param headless whether its head is left out
 */
public record Flier(Aloft shown, Grounding ground, double scale, boolean headless) {
}
