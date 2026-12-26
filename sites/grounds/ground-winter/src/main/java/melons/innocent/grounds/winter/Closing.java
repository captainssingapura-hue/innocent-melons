package melons.innocent.grounds.winter;

import java.util.List;

/** What was put on the card one after another, taken off it again, the last first. */
record Closing(List<AutoCloseable> all) {

    void closed() {
        for (final AutoCloseable one : all.reversed()) {
            try {
                one.close();
            } catch (final RuntimeException refused) {
                throw refused;
            } catch (final Exception never) {
                throw new IllegalStateException(never);
            }
        }
        all.clear();
    }
}
