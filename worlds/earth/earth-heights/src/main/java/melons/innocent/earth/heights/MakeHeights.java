package melons.innocent.earth.heights;

import java.io.IOException;

/** Makes the Earth's heights out of the file they are published in, once that is fetched. */
public final class MakeHeights {

    private MakeHeights() {
    }

    public static void main(final String[] args) throws IOException {
        final EarthHeights heights = new EarthHeights();
        final long begun = System.nanoTime();
        heights.make();
        System.out.println("The Earth's heights are made in " + heights.folder() + ", in " + (System.nanoTime() - begun)
                / 1_000_000_000 + " s");
    }
}
