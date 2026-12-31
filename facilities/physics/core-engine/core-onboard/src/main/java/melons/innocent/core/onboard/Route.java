package melons.innocent.core.onboard;

/**
 * A flight from strip to strip.
 *
 * @param from  how it is taken off
 * @param to    how it is landed
 * @param high  how high it is flown between, in metres, as the world has heights
 * @param speed how fast, in metres a second
 */
public record Route(Airstrip.Way from, Airstrip.Way to, double high, double speed) {

    public Route {
        if (!from.use().left() || !to.use().landed()) {
            throw new IllegalArgumentException("nobody takes off from " + from.called() + " or lands on " + to
                    .called());
        }
    }
}
