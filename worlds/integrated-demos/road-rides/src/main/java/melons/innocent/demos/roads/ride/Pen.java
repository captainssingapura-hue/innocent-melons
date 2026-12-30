package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * What an instrument is drawn with, over the picture.
 *
 * @param pass what draws
 * @param over what it is drawn on
 */
record Pen(Pass pass, Overlay.Over over) {

    static final double THIN = 0.004;
    static final double THICK = 0.008;
    /** How high letters are, and how far under their middle their foot is. */
    static final double LETTER = 0.034;

    Vec3 light() {
        return new Vec3(0.92, 0.95, 0.97);
    }

    /** For what is less minded. */
    Vec3 dim() {
        return new Vec3(0.5, 0.55, 0.58);
    }

    /** For what the system on board holds or follows. */
    Vec3 held() {
        return new Vec3(0.9, 0.35, 0.95);
    }

    Vec3 amber() {
        return new Vec3(1, 0.72, 0.2);
    }

    Vec3 red() {
        return new Vec3(1, 0.2, 0.15);
    }

    Vec3 green() {
        return new Vec3(0.3, 0.95, 0.4);
    }

    void line(final double x0, final double y0, final double x1, final double y1, final double thick,
              final Vec3 colour) {
        over.line(pass, x0, y0, x1, y1, thick, colour);
    }

    /** From its left. */
    void text(final String text, final double x, final double y, final Vec3 colour) {
        over.text(pass, text, x, y - LETTER / 2, LETTER, colour);
    }

    /** About its middle. */
    void middle(final String text, final double x, final double y, final Vec3 colour) {
        text(text, x - over.wide(text, LETTER) / 2, y, colour);
    }

    /** Up to its right. */
    void ends(final String text, final double x, final double y, final Vec3 colour) {
        text(text, x - over.wide(text, LETTER), y, colour);
    }

    /** A square standing on a corner, so far from its middle to each. */
    void diamond(final double x, final double y, final double size, final Vec3 colour) {
        line(x - size, y, x, y + size, THIN, colour);
        line(x, y + size, x + size, y, THIN, colour);
        line(x + size, y, x, y - size, THIN, colour);
        line(x, y - size, x - size, y, THIN, colour);
    }
}
