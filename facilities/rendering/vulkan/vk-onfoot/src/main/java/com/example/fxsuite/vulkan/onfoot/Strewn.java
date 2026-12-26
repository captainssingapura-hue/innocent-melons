package com.example.fxsuite.vulkan.onfoot;

import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Rigid;

/**
 * A loose thing and where it is stood in the world as a walk begins.
 *
 * @param rigid  what it is
 * @param placed where it is stood
 */
public record Strewn(Rigid rigid, Placed placed) {
}
