package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.render.Shaded;

/**
 * What a walk's frames are drawn of, on the card: the place, the avatar's boxes and the ground, the shadows, what
 * is laid over the picture, the sun and the moon, how the picture is brought to the screen, and the lights.
 */
record Staged(Place place, Cast cast, Shaded shadows, Overlay overlay, Heavenly heavens, Developing developing,
              Lamplighter lamps) {
}
