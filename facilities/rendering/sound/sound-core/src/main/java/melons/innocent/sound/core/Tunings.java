package melons.innocent.sound.core;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * The tunings there are, a list with room for more. True: the mix as it would be at the listener's place, every kind
 * as it is. Cinematic: as a film would have it, the engine forward, the wind held back and the place heard more.
 * Until there is wind, a place or anything but an engine, the two sound alike; the seam is what is built first.
 */
public record Tunings() {

    /** As it would be heard where the listener is. */
    public Tuning truly() {
        return new Tuning("true", Map.of());
    }

    /** As a film would have it: the engine forward, the wind held back, the place heard more. */
    public Tuning cinematic() {
        return new Tuning("cinematic", Map.of(Kind.ENGINE, 1.0, Kind.WIND, 0.4, Kind.TYRES, 0.7, Kind.PLACE, 1.6));
    }

    /** Every one, in the order offered. */
    public List<Tuning> all() {
        return List.of(truly(), cinematic());
    }

    /** The one called {@code name}, if any; true where nothing is said. */
    public Optional<Tuning> named(final String name) {
        final String asked = name == null || name.isBlank() ? "true" : name.trim().toLowerCase(Locale.ROOT);
        return all().stream().filter(t -> t.name().equals(asked)).findFirst();
    }
}
