package melons.innocent.lifts.dispatch;

import java.util.Comparator;
import java.util.Optional;

/**
 * One car goes on the way it is going as long as anybody wants it that way, the nearest first, and then the other way:
 * so everybody is come to in the end.
 */
public record Collecting() implements Dispatch {

    @Override
    public Optional<Next> next(final Requests requests, final int at, final int way) {
        final int first = way < 0 ? -1 : 1;
        return nearest(requests, at, first).or(() -> nearest(requests, at, -first));
    }

    private Optional<Next> nearest(final Requests requests, final int at, final int way) {
        return requests.landings().stream().filter(to -> (to - at) * way > 0)
                .min(Comparator.comparingInt(to -> Math.abs(to - at))).map(to -> new Next(to, way));
    }
}
