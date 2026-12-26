package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * What a flight is told by over its picture, low on the left, so nobody is lost in a large land: how fast it goes, its
 * gear or that it is on foot, how far it is over what is below it, how high it is over the sea (or over the level
 * where height is nothing, where what is below knows no sea), how far east and north of the middle it is, and which
 * way it faces by the compass, north being ahead along the world. A shade is drawn behind the lines, which are light
 * added to the picture and would not be seen over snow without it.
 *
 * @param shown  the flight as it is drawn
 * @param hourly how fast it goes, kilometres an hour
 * @param afoot  whether it is on its feet
 * @param ground how high what is below it is, centimetres
 * @param datum  how high over the sea the level is where height is nothing, centimetres
 */
record Readout(Aloft shown, double hourly, boolean afoot, double ground, double datum, Optional<double[]> onEarth) {

    /** Where the lines are: in from the picture's left, up from its foot, their letters and how far apart. */
    private static final double MARGIN = 0.06;
    private static final double FOOT = -0.92;
    private static final double LETTER = 0.045;
    private static final double LINE = 0.08;
    private static final String COMPASS = "N NE E SE S SW W NW";

    /** Its lines, the lowest first. */
    List<String> lines() {
        final Vec3 feet = shown.feet();
        final double heading = ((shown.yaw() % 360) + 360) % 360;
        return List.of(
                String.format(Locale.ROOT, "KMH %.0f", hourly),
                afoot ? "ON FOOT" : String.format(Locale.ROOT, "GEAR %d OF %d  TOP %.0f", shown.gear() + 1,
                        shown.gears(), shown.speed() * 0.036),
                String.format(Locale.ROOT, "OVER GROUND %.0f M", Math.max(0, (feet.y() - ground) / 100)),
                String.format(Locale.ROOT, "ELEV %.0f M", (feet.y() + datum) / 100),
                String.format(Locale.ROOT, "E %+.2f KM  N %+.2f KM", feet.x() / 100_000, feet.z() / 100_000),
                onEarth.map(this::degrees).orElse("NOWHERE ON EARTH"),
                String.format(Locale.ROOT, "HDG %03.0f %s", heading, COMPASS.split(" ")[(int) Math.round(heading
                        / 45) % 8]));
    }

    /** A latitude and a longitude as they are written: so many degrees north or south, and east or west. */
    private String degrees(final double[] at) {
        return String.format(Locale.ROOT, "%.4f %s  %.4f %s", Math.abs(at[0]), at[0] < 0 ? "S" : "N",
                Math.abs(at[1]), at[1] < 0 ? "W" : "E");
    }

    void drawn(final Pass pass, final Overlay.Over over) {
        final List<String> lines = lines();
        final double left = -over.aspect() + MARGIN;
        final double wide = lines.stream().mapToDouble(line -> over.wide(line, LETTER)).max().orElse(0);
        over.shade(pass, left - LETTER / 2, FOOT - LETTER / 2, left + wide + LETTER / 2, FOOT
                + (lines.size() - 1) * LINE + 1.5 * LETTER);
        for (int line = 0; line < lines.size(); line++) {
            over.text(pass, lines.get(line), left, FOOT + line * LINE, LETTER, new Vec3(0.35, 1, 0.45));
        }
    }
}
