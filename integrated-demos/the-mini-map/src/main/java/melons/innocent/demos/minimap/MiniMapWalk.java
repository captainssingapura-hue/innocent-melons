package melons.innocent.demos.minimap;

import java.io.IOException;

/** The walk over the mini map: a village, its fields and its woods. */
public final class MiniMapWalk {

    private MiniMapWalk() {
    }

    public static void main(final String[] args) throws IOException {
        new MiniMap().walk().walked();
    }
}
