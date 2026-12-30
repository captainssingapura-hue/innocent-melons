package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.Locale;

import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.flying.Controls;
import melons.innocent.core.onboard.By;
import melons.innocent.core.onboard.Readings;

/**
 * What whoever flies an aeroplane reads, over the picture low on its left on a shade: how fast it goes; how high it is
 * over what is under it, how fast it climbs and where it points; its power and its flaps; how its engine runs and what
 * is left to burn; and what flies it, and what that holds. Along the top, which key does what.
 */
record WingReadout() {

    private static final double LETTER = 0.042;
    private static final double LARGE = 0.08;
    private static final double LINE = 0.06;
    private static final String KEYS = "W S CLIMB  A D TURN  UP DOWN SPEED"
            + "  P AUTOPILOT, TWICE: WHOLE FLIGHT  R N B AGAIN  V VIEW";
    private static final String STICKS =
            "FLOWN BY THE CONTROLLER  A AUTOPILOT, TWICE: WHOLE FLIGHT  Y VIEW  BACK AGAIN  RIGHT STICK IN:" +
                    " LOOK AHEAD  MENU PAUSES";

    /** It, by {@code pass} over {@code over}: what is {@code seen}, flown by {@code pilot}. */
    void drawn(final Pass pass, final Overlay.Over over, final AtControls.Seen seen, final Pilot pilot) {
        final Vec3 light = new Vec3(0.92, 0.95, 0.97);
        final Vec3 amber = new Vec3(1, 0.72, 0.2);
        final double left = -over.aspect() + 0.06;
        final double foot = -0.92;
        final Readings reads = new Readings(seen.now());
        final Controls controls = seen.now().controls();
        over.shade(pass, left - 0.03, foot - 0.03, left + 1.25, foot + 6 * LINE + LARGE);
        over.text(pass, String.format(Locale.ROOT, "%3.0f KM/H", reads.speed() * 3.6), left, foot + 5 * LINE, LARGE,
                light);
        final String heading = String.format(Locale.ROOT, "%03.0f", (Math.toDegrees(reads.heading()) + 360) % 360);
        final List<String> lines = List.of(pilot.said().toUpperCase(Locale.ROOT), seen.fed().petrol().toUpperCase(Locale
                .ROOT), seen.fed().engine().toUpperCase(Locale.ROOT), String.format(Locale.ROOT,
                        "POWER %3.0f%%  %3.0f KW  FLAPS %3.0f%%", 100 * controls.power(), seen.now().watts() / 1_000,
                                100 * controls.flaps()), String.format(Locale.ROOT,
                                        "UP %4.0f M  %+5.1f M/S  HEADING %s", seen.high(), reads.climbs(), heading));
        for (int line = 0; line < lines.size(); line++) {
            final boolean minded = line == 0 && pilot.onboard().by() == By.BARE || line == 2 && !seen.fed().runs();
            over.text(pass, lines.get(line), left, foot + line * LINE, LETTER, minded ? amber : light);
        }
        final String from = seen.view().said().toUpperCase(Locale.ROOT);
        over.text(pass, from, over.aspect() - 0.06 - over.wide(from, LETTER), foot, LETTER, light);
        final String keys = pilot.pad() ? STICKS : KEYS;
        over.text(pass, keys, -over.wide(keys, LETTER * 0.8) / 2, 0.92, LETTER * 0.8, light.times(0.7));
    }
}
