package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Sleeve;

/**
 * Where a pushrod engine's spark plug goes: from the deep side of its chamber's roof out and up through its head's
 * outer side, beside the exhaust port; how far along the bank and out, estimates.
 *
 * @param head how the head is laid out
 * @param bank its bank, from nought
 * @param k    its cylinder in its bank, from nought at the front
 */
record PlugWell(PushrodHead head, int bank, int k) {
    private static final double BORE = 0.8;
    /** How far round its hole in the head's side is, wider than it, as it goes through at a slant. */
    static final double MOUTH = 1.15;
    private static final double OUT = 3.0;
    private static final double HIGH = 4.6;
    private static final double ALONG = 0.4;
    private static final double WALL = 0.2;

    /** Its tip in the chamber's roof, in its cylinder's frame. */
    Vec3 tip() {
        return new Vec3(-OUT, head.roof(-OUT), along());
    }

    /** Where it comes out of the head's side. */
    Vec3 mouth() {
        return new Vec3(-head.side(false), HIGH, along());
    }

    /** The tube it goes in. */
    Mesh tube() {
        final Vec3 from = head.at(bank, k, tip());
        final Vec3 way = head.at(bank, k, mouth()).minus(from);
        return new Sleeve(from.plus(way.times(0.5)), way.unit(), way.length(), BORE + WALL, BORE, 16).mesh();
    }

    /** The way out along it, in the block's frame. */
    Vec3 out() {
        return head.at(bank, k, mouth()).minus(head.at(bank, k, tip())).unit();
    }

    /** Toward the inlet valve's side of the middle, away from the exhaust port. */
    private double along() {
        return Math.signum(head.along(bank, true)) * ALONG;
    }
}
