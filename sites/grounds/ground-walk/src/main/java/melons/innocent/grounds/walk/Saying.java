package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.render.Whole;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * What is said of a land on the card: how large it is and in what tiles it is walked on, the blocks it is drawn as
 * now, by size, and their draws and triangles, how blocks are being made, and what the land is.
 *
 * @param land    the land
 * @param shown   the blocks drawn now
 * @param made    what is said of how blocks are made
 * @param working how many are being worked out
 * @param what    what the land is
 */
record Saying(Stacked land, List<Block> shown, String made, int working, String what) {

    String said() {
        final Map<Double, Integer> sizes = new TreeMap<>();
        long triangles = 0;
        long draws = 0;
        for (final Block block : shown) {
            sizes.merge(block.size(), 1, Integer::sum);
            triangles += block.whole().map(Whole::triangles).orElse(0);
            draws += block.whole().map(Whole::draws).orElse(0);
        }
        final StringBuilder blocks = new StringBuilder();
        sizes.forEach((size, count) -> blocks.append(size < 100_000 ? String.format(" %d of %.1f m,", count, size
                / 100) : String.format(" %d of %.1f km,", count, size / 100_000)));
        final int fine = land.relief().fine();
        return String.format("land %.1f km by %.1f km, %d tiles of %.0f m%s to walk on; drawn as%s in %d draws, %d"
                + " triangles; %s, %d being worked out: %s", land.relief().side() / 100_000,
                land.relief().deep() / 100_000, land.tiles().size(), land.relief().tile() / 100, fine == 0 ? ""
                        : String.format(" (and finer: tiles of %.1f m with points %.2f m apart)", land.relief()
                        .tile() / (1 << fine) / 100, land.relief().apart() / (1 << fine) / 100), blocks, draws,
                triangles, made, working, what);
    }
}
