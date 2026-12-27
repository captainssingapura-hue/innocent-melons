package melons.innocent.grounds.stated;

import java.util.Optional;
import java.util.function.Supplier;

/** Something slow to work out, worked out by whoever first asks for it and then kept: whoever asks meanwhile waits. */
final class Once<T> implements Supplier<T> {

    private final Supplier<T> working;
    private Optional<T> had = Optional.empty();

    Once(final Supplier<T> working) {
        this.working = working;
    }

    @Override
    public synchronized T get() {
        if (had.isEmpty()) {
            had = Optional.of(working.get());
        }
        return had.get();
    }
}
