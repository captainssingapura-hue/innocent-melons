package melons.innocent.core.onboard;

import java.util.List;
import java.util.Optional;

/**
 * A flight, as one step of it leaves it.
 *
 * @param route from where to where
 * @param phase how far it has come
 * @param path  the way it flies over the ground, once it has turned on to that
 * @param since how long it has been in that phase, in seconds
 * @param again how often it has gone round, to try again
 */
public record Journey(Route route, Phase phase, Optional<Path> path, double since, int again) {

    /** Further than any glides, in metres. */
    private static final double FAR = 100_000;

    /** One begun lined up at the end of the strip. */
    public Journey(final Route route) {
        this(route, Phase.LINES_UP, Optional.empty(), 0, 0);
    }

    /** One gone on with, the aeroplane going as {@code now}: from its strip, standing on that, or else from there. */
    public Journey(final Route route, final Readings now) {
        this(route, now.rolling() ? Phase.TAXIES : Phase.GOES, Optional.empty(), 0, 0);
    }

    Journey rerouted(final Route other) {
        return new Journey(other, phase, path, since, again);
    }

    Journey next(final Phase other) {
        return new Journey(route, other, path, 0, again);
    }

    /** With no engine left: straight on the way it goes as {@code now}. */
    Journey gliding(final Readings now) {
        return next(Phase.GLIDES).along(new Path(List.of(new Piece(now.at(), now.track(), FAR, 0)), 0));
    }

    Journey along(final Path other) {
        return new Journey(route, phase, Optional.of(other), since, again);
    }

    Journey on(final double seconds) {
        return new Journey(route, phase, path, since + seconds, again);
    }

    /** Off again, straight on. */
    Journey round() {
        return new Journey(route, Phase.CLIMBS, Optional.empty(), 0, again + 1);
    }
}
