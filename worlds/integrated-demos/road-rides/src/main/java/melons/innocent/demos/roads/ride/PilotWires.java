package melons.innocent.demos.roads.ride;

import melons.innocent.core.flying.Jets;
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
    /** Going higher than this, its height is set by so many times as much at once. */
    private static final double HIGH = 3_000;
    private static final double MORE = 5;
    private static final double SLOWEST = 80;
    private static final double FASTEST = 600;

    /** By the names that panels have for them. */
    Map<String, Wire> wires() {
        final Map<String, Wire> all = new HashMap<>(read().wires());
        final By by = pilot.onboard().by();
        all.put("autopilot", new Wire.Pressed(HOLDS, LETS, by == By.ITSELF || by == By.WHOLE, ""));
        final Readings reads = new Readings(seen.now());
        final Held held = pilot.held(reads);
        final double tops = tops();
        all.put("heading", new Wire.Turned(Settings.HEADING, (Math.toDegrees(held.heading()) % 360 + 360) % 360, new
                Wire.Turned.Range(0, 360, DEGREES, true), now -> String.format(Locale.ROOT, "%03d", Math.round(now) %
                        360)));
        all.put("height", new Wire.Turned(Settings.HEIGHT, Math.clamp(held.high() - pilot.ground(), 0, tops), new
                Wire.Turned.Range(0, tops, tops > HIGH ? MORE * METRES : METRES, false), read()::whole));
        all.put("speed", new Wire.Turned(Settings.SPEED, Math.clamp(held.speed() * KMH, SLOWEST, FASTEST), new Wire
                .Turned.Range(SLOWEST, FASTEST, DEGREES, false), read()::whole));
        final List<Airstrip.Way> landed = pilot.strips().landed();
        if (!landed.isEmpty()) {
            all.put("flight", new Wire.Pressed(FLIES, HOLDS, by == By.WHOLE, ""));
            all.put("to", new Wire.Turned(Settings.TO, to(landed, reads), new Wire.Turned.Range(0, landed.size(), 1,
                    true), one -> landed.get((int) Math.round(one) % landed.size()).called()));
        }
        if (seen.now().supply() instanceof Jets jets) {
            all.putAll(new JetWires(pilot, seen.now(), jets).wires());
        }
        pilot.ramp().ifPresent(ramp -> all.put("ramp", new Wire.Pressed(Flier.HOOK, Flier.HOOK, ramp.told(), ramp
                .said().substring("Ramp ".length()))));
        return all;
    }

    /** Which of those it is to land on, or would were it sent now. */
    private int to(final List<Airstrip.Way> landed, final Readings reads) {
        final String called = pilot.goes(reads).map(route -> route.to().called()).orElse("");
        return IntStream.range(0, landed.size()).filter(one -> landed.get(one).called().equals(called)).findFirst()
                .orElse(0);
    }

    /** How high it goes at the most. */
    private double tops() {
        return pilot.onboard().of().flown().tops();
    }

    private AirRead read() {
        final Readings reads = new Readings(seen.now());
        return new AirRead(seen, reads.speed() * KMH, pilot.onboard().of().speeds().never() * KMH, reads.high() - pilot
                .ground(), tops());
    }
}
