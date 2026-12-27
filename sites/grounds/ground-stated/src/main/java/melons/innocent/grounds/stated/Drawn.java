package melons.innocent.grounds.stated;

import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.view.Camera;

/** A part of a land on the card. */
interface Drawn extends AutoCloseable {

    /** What it has, in a few words. */
    String said();

    /** Made ready for a picture. */
    default void readied(final Camera camera) {
    }

    /** What of it hides what is behind it. */
    default void drawn(final Pass pass, final Camera camera) {
    }

    /** What of it is seen through. */
    default void seenThrough(final Pass pass, final Camera camera) {
    }

    @Override
    void close();
}
