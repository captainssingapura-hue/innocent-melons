package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Step;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Slung;
import melons.innocent.core.onboard.Trip;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/**
 * What the dashboard of an aircraft that stands in the air is wired to: how it flies by itself, how much is done for
 * whoever flies it by hand, its hook, and what its instruments read.
 *
 * @param flier who flies it
 * @param seen  what there is to read of it
 */
record FlierWires(Flier flier, AtControls.Seen seen) {

    /** What a step presses for it to come down where it is. */
    static final String LANDS = "LAND-HERE";
    private static final double KMH = 3.6;
    private static final double DEGREES = 5;
    /** How far each step of the others goes, and between what they are set: metres, and kilometres an hour. */
    private static final double EACH = 10;
    private static final double HIGHEST = 1_000;
    private static final double SLOWEST = 20;

    /** By the names that panels have for them. */
    Map<String, Wire> wires() {
        final Flight now = seen.now();
        final Map<String, Wire> all = new HashMap<>(read().wires());
        final Settings set = flier.set();
        final boolean goes = flier.hop().filter(one -> !one.over()).isPresent();
        final Trip trip = flier.hop().filter(one -> goes).orElseGet(() -> new Hop(set.on(new Step()), now, flier
                .begun(), flier.strips())).trip();
        all.put("flight", new Wire.Pressed(PilotWires.FLIES, PilotWires.LETS, goes, ""));
        all.put("land", new Wire.Pressed(LANDS, LANDS, false, ""));
        all.put("heading", new Wire.Turned(Settings.HEADING, (Math.toDegrees(set.way(Math.atan2(now.ahead().across(),
                now .ahead().along()))) % 360 + 360) % 360, new Wire.Turned.Range(0, 360, DEGREES, true), on -> String
                        .format(Locale.ROOT, "%03d", Math.round(on) % 360)));
        final double fastest = Math.floor(now.craft().flown().ahead() * KMH / EACH) * EACH;
        all.put("height", new Wire.Turned(Settings.HEIGHT, Math.clamp(trip.over(), EACH, HIGHEST), new Wire.Turned
                .Range(EACH, HIGHEST, EACH, false), read()::whole));
        all.put("speed", new Wire.Turned(Settings.SPEED, Math.clamp(trip.speed() * KMH, SLOWEST, fastest), new Wire
                .Turned.Range(SLOWEST, fastest, EACH, false), read()::whole));
        all.put("to", among(Hop.FAR, set.to() >= 0 ? Hop.BACK + 1 + set.to() : set.far(), Stream.concat(Stream.of(
                "1 km on", "3 km on", "10 km on", "the start"), flier.strips().landed().stream().map(way -> way
                        .called())).toList()));
        final Help help = new Help(set.on(new Step()));
        all.put("over", among(Help.GROUND, help.ground(), List.of("as suits", "it stops", "goes on", "it leans")));
        all.put("rises", among(Help.UP, help.up(), List.of("as suits", "it stays up", "lift only")));
        all.put("turns", among(Help.ROUND, help.round(), List.of("as suits", "points so", "as it goes")));
        now.slung().map(Slung::on).ifPresent(on -> all.put("hook", new Wire.Pressed(Flier.HOOK, Flier.HOOK, on, on
                ? "holding" : "let go")));
        return all;
    }

    /** One of {@code all}, by its number. */
    private Wire among(final String word, final int which, final List<String> all) {
        return new Wire.Turned(word, Math.min(which, all.size() - 1), new Wire.Turned.Range(0, all.size(), 1, true),
                one -> all.get((int) Math.round(one) % all.size()));
    }

    private AirRead read() {
        final Flight now = seen.now();
        return new AirRead(seen, now.moves().goes().length() * KMH, now.craft().flown().ahead() * KMH, seen.high(),
                HIGHEST);
    }
}
