package com.example.fxsuite.texture.materials;

import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Tint;

import java.util.List;

/**
 * A paper lantern with a light inside it: it glows in its own colour, the thing's, told with each lantern drawn (red,
 * on a river boat), as bright by night as by day, and is lit a little more by the sun besides. The paper's own colour
 * under the light is the same colour, darker. Its numbers are the builder's.
 *
 * <p>Where brightness is true, a lantern's white is some 300 candelas a square metre, as a paper lantern with a bulb
 * in it is; a lit panel's ({@link #panel}), as a lit sign's face at night, some 400; and a street lamp's luminaire
 * ({@link #luminaire}), the face under its head, 5,000, in its own warm white whatever it is told.
 */
public record PaperLantern() {

    /** How much of its colour it gives of its own, and how much of it shows as paint under the light. */
    private static final double GLOWS = 0.85;
    private static final double PAPER = 0.35;
    /** How much of the colour it is told a panel's face shows of itself, which is what it is seen by in daylight. */
    private static final double FACE = 0.8;
    /** How bright a lantern's white is, and a lit panel's, in candelas a square metre. */
    private static final double LANTERN = 300;
    private static final double PANEL = 400;
    /** A street lamp's luminaire: how bright, and its colour, a warm white of some 3,000 kelvin. */
    private static final double LUMINAIRE = 5_000;
    private static final String WARM = "#ffb46b";

    /** Its surface. */
    public Surface surface() {
        return glowing(LANTERN, PAPER);
    }

    /** A panel lit from behind: the same, as bright as a lit sign's face. */
    public Surface panel() {
        return glowing(PANEL, FACE);
    }

    /**
     * A street lamp's luminaire: the face under its head, glowing a warm white of its own whatever the thing is told,
     * bright enough that a face of 60 by 30 cm six metres up gives the ground straight under it 25 lux.
     */
    public Surface luminaire() {
        final Colour warm = new Colour(WARM);
        return new Surface(warm.scaled(new Real(FACE)), List.of(), new Colour("#000000"), 1)
                .glowing(warm, LUMINAIRE);
    }

    private Surface glowing(final double candelas, final double shows) {
        final Colour told = new Tint().colour();
        return new Surface(told.scaled(new Real(shows)), List.of(), new Colour("#000000"), 1)
                .glowing(told.scaled(new Real(GLOWS)), candelas);
    }
}
