package melons.innocent.demos.roads.ride;

import melons.innocent.core.onboard.Airstrip;
import melons.innocent.core.onboard.By;
import melons.innocent.core.onboard.Held;
import melons.innocent.core.onboard.Readings;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * What an aeroplane's dashboard is wired to: its system on board, and what its instruments read.
 *
 * @param pilot who flies it
 * @param seen  what there is to read of it
 */
record PilotWires(Pilot pilot, AtControls.Seen seen) {

    /** What a step presses for the autopilot to have it, or not; for a whole flight; and what is meant for one. */
    static final String HOLDS = "AUTOPILOT-ON";
    static final String LETS = "AUTOPILOT-OFF";
    static final String FLIES = "FLY";
    private static final double KMH = 3.6;
    private static final double DEGREES = 5;
    private static final double METRES = 50;
    private static final double HIGHEST = 3_000;
    private static final double SLOWEST = 80;
    private static final double FASTEST = 600;
    private static final double CLIMBS = 12;

    /** By the names that panels have for them. */
    Map<String, Wire> wires() {
        final Map<String, Wire> all = new HashMap<>(read());
        final By by = pilot.onboard().by();
        all.put("autopilot", new Wire.Pressed(HOLDS, LETS, by == By.ITSELF || by == By.WHOLE, ""));
        final Readings reads = new Readings(seen.now());
        final Held held = pilot.held(reads);
        all.put("heading", new Wire.Turned(Settings.HEADING, (Math.toDegrees(held.heading()) % 360 + 360) % 360, new
                Wire.Turned.Range(0, 360, DEGREES, true), now -> String.format(Locale.ROOT, "%03.0f", now % 360)));
        all.put("height", new Wire.Turned(Settings.HEIGHT, Math.clamp(held.high() - pilot.ground(), 0, HIGHEST), new
                Wire.Turned.Range(0, HIGHEST, METRES, false), this::whole));
        all.put("speed", new Wire.Turned(Settings.SPEED, Math.clamp(held.speed() * KMH, SLOWEST, FASTEST), new Wire
                .Turned.Range(SLOWEST, FASTEST, DEGREES, false), this::whole));
        final List<Airstrip.Way> landed = pilot.strips().landed();
        if (!landed.isEmpty()) {
            all.put("flight", new Wire.Pressed(FLIES, HOLDS, by == By.WHOLE, ""));
            all.put("to", new Wire.Turned(Settings.TO, to(landed, reads), new Wire.Turned.Range(0, landed.size(), 1,
                    true), one -> landed.get((int) Math.round(one) % landed.size()).called()));
        }
        pilot.ramp().ifPresent(ramp -> all.put("ramp", new Wire.Pressed(Flier.HOOK, Flier.HOOK, ramp.told(), ramp
                .said().substring("Ramp ".length()))));
        return all;
    }

    private String whole(final double now) {
        return Long.toString(Math.round(now));
    }

    /** Which of those it is to land on, or would were it sent now. */
    private int to(final List<Airstrip.Way> landed, final Readings reads) {
        final String called = pilot.goes(reads).map(route -> route.to().called()).orElse("");
        return IntStream.range(0, landed.size()).filter(one -> landed.get(one).called().equals(called)).findFirst()
                .orElse(0);
    }

    private Map<String, Wire> read() {
        final Readings reads = new Readings(seen.now());
        final double never = pilot.onboard().of().speeds().never() * KMH;
        final double high = reads.high() - pilot.ground();
        final double power = seen.now().watts() / seen.now().craft().watts();
        return Map.of("goes", new Wire.Reads(reads.speed() * KMH, 0, never, whole(reads.speed() * KMH)), "up", new Wire
                .Reads(high, 0, HIGHEST, whole(high)), "climbs", new Wire.Reads(reads.climbs(), -CLIMBS, CLIMBS, String
                        .format(Locale.ROOT, "%+.1f", reads.climbs())), "power", new Wire.Reads(power, 0, 1, String
                                .format(Locale.ROOT, "%.0f%%", 100 * power)), "fails", new Wire.Reads(new Wire.Shows(0,
                                        false, seen.fed().fails(), "")), "fuel", new Wire.Reads(new Wire.Shows(0, false,
                                                false, seen.fed().petrol())));
    }
}
