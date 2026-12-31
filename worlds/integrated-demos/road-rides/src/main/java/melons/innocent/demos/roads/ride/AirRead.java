package melons.innocent.demos.roads.ride;

import melons.innocent.core.flying.Flight;

import java.util.Locale;
import java.util.Map;

/**
 * What the gauges of any aircraft read, by the names that panels have for them.
 *
 * @param seen    what there is to read of it
 * @param goes    how fast it goes, as its instruments have it, in kilometres an hour
 * @param fastest as far as that gauge goes
 * @param high    how high it is, in metres
 * @param highest as far as that one goes
 */
record AirRead(AtControls.Seen seen, double goes, double fastest, double high, double highest) {

    private static final double CLIMBS = 12;

    Map<String, Wire> wires() {
        final Flight now = seen.now();
        // a tenth at a time, and nothing never less than that
        final double climbs = Math.round(now.moves().goes().up() * 10) / 10.0 + 0.0;
        final double power = now.watts() / now.craft().watts();
        return Map.of("goes", new Wire.Reads(goes, 0, fastest, whole(goes)), "up", new Wire.Reads(high, 0, highest,
                whole(high)), "climbs", new Wire.Reads(climbs, -CLIMBS, CLIMBS, String.format(Locale.ROOT, "%+.1f",
                        climbs)), "power", new Wire.Reads(power, 0, 1, whole(100 * power) + "%"), "fails", new
                                Wire.Reads( new Wire.Shows(0, false, seen.fed().fails(), "")), "fuel", new
                                        Wire.Reads(new Wire .Shows(0, false, false, seen.fed().petrol())));
    }

    /** With nothing after its point. */
    String whole(final double now) {
        return Long.toString(Math.round(now));
    }
}
