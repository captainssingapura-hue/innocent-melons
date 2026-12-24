package melons.innocent.grounds.winter;

import melons.innocent.grounds.core.Relief;

import java.util.stream.IntStream;

/** How high a land is at its highest, and a little more: asked at every ten metres of it. */
record Highest(Relief land) {

    double found() {
        final int columns = (int) (land.side() / 1_000) + 1;
        return 1_000 + IntStream.range(0, columns * ((int) (land.deep() / 1_000) + 1)).parallel().mapToDouble(at
                -> land
                .high(at % columns * 1_000 - land.side() / 2, at / columns * 1_000.0 - land.deep() / 2)).max()
                .orElseThrow();
    }
}
