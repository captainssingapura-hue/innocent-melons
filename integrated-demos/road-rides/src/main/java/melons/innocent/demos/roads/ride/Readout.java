package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.Locale;
import melons.innocent.core.driving.balance.Balanced;

/**
 * What the rider reads, over the picture low on its left on a shade: how fast it goes, the gear and the revs, how far
 * it leans on the road and which way, whether the rider rides it by itself, and where on the road it is; and along the
 * top, which key does what, and under it what the rider on board waits for while it is made and sat.
 */
record Readout() {

    private static final double LETTER = 0.042;
    private static final double LARGE = 0.08;
    private static final double LINE = 0.06;
    private static final String KEYS = "W THROTTLE  S BRAKE  A D STEER  SPACE BACK BRAKE  E Q GEAR  T RIDER  R RECOVER"
            + "  V VIEW  ARROWS LOOK ROUND  C BEHIND";

    /**
     * It, by {@code pass} over {@code over}, of {@code now} at {@code where}, ridden by itself or not; and what the
     * rider on board waits for, {@code waits}, if anything.
     */
    void drawn(final Pass pass, final Overlay.Over over, final Balanced now, final String where, final boolean self,
               final String waits) {
        final Vec3 light = new Vec3(0.92, 0.95, 0.97);
        final Vec3 amber = new Vec3(1, 0.72, 0.2);
        final double left = -over.aspect() + 0.06;
        final double foot = -0.92;
        over.shade(pass, left - 0.03, foot - 0.03, left + 1.25, foot + 5 * LINE + LARGE);
        final double lean = Math.toDegrees(now.leanOnTheRoad());
        over.text(pass, String.format(Locale.ROOT, "%3.0f KM/H", now.speed() * 3.6), left, foot + 4 * LINE, LARGE,
                light);
        over.text(pass, String.format(Locale.ROOT, "GEAR %s  %5.0f RPM", now.drive().gear(), now.drive().rpm()),
                left, foot + 3 * LINE, LETTER, light);
        over.text(pass, String.format(Locale.ROOT, "LEAN %2.0f %s", Math.abs(lean), lean > 0.5 ? "R" : lean < -0.5
                ? "L" : ""), left, foot + 2 * LINE, LETTER, Math.abs(now.leanOnTheRoad()) > 0.9 * now.bike().leans()
                        ? amber : light);
        over.text(pass, self ? "THE RIDER RIDES IT" : "", left, foot + LINE, LETTER, amber);
        over.text(pass, where.toUpperCase(Locale.ROOT), left, foot, LETTER * 0.8, light);
        over.text(pass, KEYS, -over.wide(KEYS, LETTER * 0.8) / 2, 0.92, LETTER * 0.8, light.times(0.7));
        if (!waits.isEmpty()) {
            over.text(pass, waits, -over.wide(waits, LETTER * 0.8) / 2, 0.84, LETTER * 0.8, amber);
        }
    }
}
