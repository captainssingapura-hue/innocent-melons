package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.Locale;
import melons.innocent.core.driving.four.Bound;
import melons.innocent.core.driving.four.Gripped;
import melons.innocent.core.driving.four.Loads;
import melons.innocent.core.driving.four.Why;

/**
 * What the driver reads, over the picture low on its left on a shade: how fast it goes, the gear and the revs; what
 * each of its four wheels carries, as a bar each, set out as the wheels are, the bar as high as the wheel's load over
 * what it carries standing, amber over half as much again; how its body rolls and pitches; what held it back, if
 * anything; and where on the road it is. Along the top, which key does what.
 */
record CarReadout() {

    private static final double LETTER = 0.042;
    private static final double LARGE = 0.08;
    private static final double LINE = 0.06;
    private static final double BAR = 0.05;
    private static final double OVER = 1.5;
    private static final String KEYS = "W THROTTLE  S BRAKE  A D STEER  SPACE HANDBRAKE  E Q GEAR  R RECOVER  V VIEW"
            + "  ARROWS LOOK ROUND  C BEHIND";

    /** It, by {@code pass} over {@code over}, of {@code now}, as {@code why} explains it, at {@code where}. */
    void drawn(final Pass pass, final Overlay.Over over, final Gripped now, final Why why, final String where) {
        final Vec3 light = new Vec3(0.92, 0.95, 0.97);
        final Vec3 amber = new Vec3(1, 0.72, 0.2);
        final double left = -over.aspect() + 0.06;
        final double foot = -0.92;
        over.shade(pass, left - 0.03, foot - 0.03, left + 1.25, foot + 6 * LINE + LARGE);
        over.text(pass, String.format(Locale.ROOT, "%3.0f KM/H", now.speed() * 3.6), left, foot + 5 * LINE, LARGE,
                light);
        over.text(pass, String.format(Locale.ROOT, "GEAR %s  %5.0f RPM", now.drive().gear(), now.drive().rpm()),
                left, foot + 4 * LINE, LETTER, light);
        over.text(pass, String.format(Locale.ROOT, "ROLL %4.1f  PITCH %4.1f", Math.toDegrees(now.own().roll()),
                Math.toDegrees(now.own().pitch())), left, foot + 3 * LINE, LETTER, light);
        final Bound bound = why instanceof Why.Worked worked ? worked.bound() : Bound.NOTHING;
        over.text(pass, bound == Bound.NOTHING ? "" : "HELD BY " + bound.name(), left, foot + 2 * LINE, LETTER,
                amber);
        over.text(pass, where.toUpperCase(Locale.ROOT), left, foot, LETTER * 0.8, light);
        loads(pass, over, now.loads(), now.car().mass() * now.pull() / 4, left + 0.95, foot + 2 * LINE, light, amber);
        over.text(pass, KEYS, -over.wide(KEYS, LETTER * 0.8) / 2, 0.92, LETTER * 0.8, light.times(0.7));
    }

    /** The four bars, the front two over the back two, from ({@code x}, {@code y}), {@code usual} a full bar. */
    private void loads(final Pass pass, final Overlay.Over over, final Loads loads, final double usual,
                       final double x, final double y, final Vec3 light, final Vec3 amber) {
        final double[] each = {loads.rearLeft(), loads.rearRight(), loads.frontLeft(), loads.frontRight()};
        for (int k = 0; k < each.length; k++) {
            final double share = each[k] / usual;
            final double across = x + (k % 2) * 0.12;
            final double up = y + (k / 2) * (2 * LINE);
            over.line(pass, across, up, across, up + Math.min(OVER + 0.5, share) * BAR, 0.03, share > OVER ? amber
                    : light);
        }
    }
}
