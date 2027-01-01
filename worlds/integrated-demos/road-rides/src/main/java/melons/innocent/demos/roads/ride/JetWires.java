package melons.innocent.demos.roads.ride;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.DoubleFunction;
import java.util.stream.IntStream;

import melons.innocent.core.flying.Controls;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Jets;

/**
 * What an airliner's dashboard is wired to beside what any aeroplane's is: its jets, each by itself, and its levers.
 *
 * @param pilot who flies it
 * @param now   how it flies
 * @param jets  what pushes it
 */
record JetWires(Pilot pilot, Flight now, Jets jets) {

    private static final double PERCENT = 100;
    /** As far as the gauges go: a fan's, in hundredths of its fastest, and that of how hot one runs, in degrees. */
    private static final double FASTEST = 110;
    private static final double HOTTEST = 1_000;
    private static final double TONNE = 1_000;
    private static final double SHUT = 0.05;

    /** By the names that panels have for them, the first engine from the left the first. */
    Map<String, Wire> wires() {
        final Map<String, Wire> all = new HashMap<>();
        IntStream.range(0, jets.by().many()).forEach(k -> {
            all.put("fan " + (k + 1), read(PERCENT * jets.turns(k), FASTEST));
            all.put("heat " + (k + 1), read(jets.hot().get(k), HOTTEST));
            all.put("fails " + (k + 1), new Wire.Reads(new Wire.Shows(0, false, !jets.runs(k), "")));
        });
        all.put("weighs", new Wire.Reads(new Wire.Shows(0, false, false, String.format(Locale.ROOT, "%.1f t in all", now
                .craft().mass() / TONNE))));
        final Controls is = now.controls();
        final List<Double> stops = pilot.onboard().of().speeds().stops();
        all.put("flaps", lever(Settings.FLAPS, stops.size() + 2, place -> place == 1 ? "up" : turned(stops.get((int)
                place - 2)), is.flaps() > 0 ? turned(is.flaps()) : "up"));
        all.put("legs", lever(Settings.LEGS, 3, place -> place == 1 ? "up" : "down", is.legs() <= 0 ? "up" : is.legs()
                < 1 ? "moving" : "down"));
        all.put("spoilers", lever(Settings.SPOILERS, 4, place -> List.of("shut", "half", "open").get((int) place - 1),
                is .spoils() > SHUT ? whole(PERCENT * is.spoils()) + "%" : "shut"));
        all.put("brakes", new Wire.Turned(Settings.BRAKES, pilot.set().lever(Settings.BRAKES), new Wire.Turned.Range(0,
                5, 1, true), place -> List.of("as flown", "gently", "middling", "hard", "hardest").get((int) Math.round(
                        place) % 5)));
        return all;
    }

    /** One of so many places, the first to be seen to by itself, which is said with how it is just now. */
    private Wire lever(final String word, final int places, final DoubleFunction<String> says, final String is) {
        return new Wire.Turned(word, Math.min(places - 1, pilot.set().lever(word)), new Wire.Turned.Range(0, places -
                1, 1, false), place -> place < 1 ? "itself: " + is : says.apply(Math.round(place)));
    }

    /** How far flaps are turned, so much of all the way down, in degrees. */
    private String turned(final double down) {
        return whole(down * pilot.flaps());
    }

    private Wire read(final double value, final double most) {
        return new Wire.Reads(value, 0, most, whole(value));
    }

    private String whole(final double value) {
        return Long.toString(Math.round(value));
    }
}
