package melons.innocent.sound.device;

import melons.innocent.sound.core.Block;

/**
 * Where a sound goes once it is worked out: the speakers, a file, or silence. One signal, the same to both ears. Given
 * the run's samples as they are made, a step at a time, and closed when the run is over.
 */
public interface Destination extends AutoCloseable {

    /** {@code block} after what came before. */
    void played(Block block);

    /** How many samples it has been given, all told. */
    long samples();

    /** What it is, in a line: which speakers, which file, or why silence. */
    String said();

    /** Whether it takes samples as fast as they are heard, so whoever makes them live may wait on it. */
    default boolean paced() {
        return false;
    }

    /** How many samples wait in it to be heard, where it is paced; nought where not. */
    default int waiting() {
        return 0;
    }

    /** How many times what waits in it has run dry while it was heard, where it is paced; nought where not. */
    default long dry() {
        return 0;
    }

    /** It let go: a file finished, the speakers' line drained and shut. */
    @Override
    void close();
}
