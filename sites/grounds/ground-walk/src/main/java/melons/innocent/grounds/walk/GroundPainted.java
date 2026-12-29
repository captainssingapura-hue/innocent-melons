package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;

/**
 * A land's ground as one picture seen from straight above: at each of its points the colour, from far off, of what
 * covers the land there, mixed with what is beside it ({@link GroundShades}). Read between its points it goes over
 * from one ground into the next, and read more coarsely it comes to the mean of what a pixel covers; so distant land
 * wears it and shows no patch by patch. No card is asked.
 *
 * @param land the land
 * @param step how far apart the picture's points are, in centimetres
 */
record GroundPainted(Relief land, double step) {

    /** How many points a picture has at the most, and how near they are at the least, in centimetres. */
    private static final double MOST = 1 << 24;
    private static final double NEAREST = 300;
    /**
     * How many times finer than the land's own points its points are, where that is not too many of them: a crown of a
     * tree has two of them across it, where the land's are thirty metres apart.
     */
    private static final double FINER = 8;
    /** The same two for how large the patches are that wear it: a patch does that sooner than it has all of it. */
    private static final double PATCHES_NEAREST = 400;
    private static final double PATCHES_FINER = 4;
    /** A block wears the picture where its patches are so many times as wide as that. */
    private static final double WIDER = 1.5;
    /** In how many strips it is worked out. */
    private static final int STRIPS = 64;

    /** So many points to each of the land's own each way, or fewer where the land is large. */
    GroundPainted(final Relief land) {
        this(land, stepped(land, land.apart() / FINER, NEAREST));
    }

    private static double stepped(final Relief land, final double step, final double nearest) {
        return step < nearest || land.side() / step * (land.deep() / step) > MOST ? stepped(land, 2 * step, nearest)
                : step;
    }

    /** What the patches that wear it are measured by: not how fine it is, but how fine it is at the least. */
    double patches() {
        return stepped(land, land.apart() / PATCHES_FINER, PATCHES_NEAREST);
    }

    /** How wide the patches of a block are at the least, for it to wear the picture. */
    double least() {
        return WIDER * patches();
    }

    int across() {
        return Math.max(1, (int) Math.rint(land.side() / step));
    }

    int down() {
        return Math.max(1, (int) Math.rint(land.deep() / step));
    }

    /** Where a spot of the land is in the picture, across it and down it, each of one; and nothing besides. */
    Vec3 on(final Spot at) {
        return new Vec3(at.across() / land.side() + 0.5, at.along() / land.deep() + 0.5, 0);
    }

    /** It worked out on {@code workers}, a strip at a time: what covers each point, and then its colour. */
    CompletableFuture<Layers> painted(final Executor workers) {
        final byte[] grounds = new byte[across() * down()];
        final int[] points = new int[grounds.length];
        return CompletableFuture.supplyAsync(() -> new GroundShades(step), workers).thenCompose(shades -> {
            final WoodShades green = new WoodShades(land, shades.floor(), step);
            final Map<Ground, WoodShades> woods = Map.of(Ground.FOREST, green, Ground.SNOW, green.snowed(shades.colour(
                    Ground.SNOW)), Ground.LITTER, new WoodShades(land, shades.colour(Ground.LITTER), step));
            return strips(workers, point -> grounds[point] = code(shades, at(point).across(), at(point).along()))
                    .thenCompose(told -> strips(workers, point -> points[point] = shades.mixed(grounds, across(), point,
                            woods.get(shades.beneath(grounds[point])), at(point))));
        }).thenApply(done -> new Layers(across(), down(), List.of(points)));
    }

    /** Where a point of the picture is on the land. */
    private Spot at(final int point) {
        return new Spot((point % across() + 0.5) * step - land.side() / 2, 0, (point / across() + 0.5) * step - land
                .deep() / 2);
    }

    private CompletableFuture<Void> strips(final Executor workers, final IntConsumer each) {
        final long all = (long) across() * down();
        final List<CompletableFuture<Void>> strips = new ArrayList<>();
        for (int strip = 0; strip < STRIPS; strip++) {
            final int from = (int) (strip * all / STRIPS);
            final int to = (int) ((strip + 1) * all / STRIPS);
            strips.add(CompletableFuture.runAsync(() -> IntStream.range(from, to).forEach(each), workers));
        }
        return CompletableFuture.allOf(strips.toArray(CompletableFuture[]::new));
    }

    /** What covers a spot of the land, asked as a patch of it is drawn: by how high it is and how it leans there. */
    private byte code(final GroundShades shades, final double across, final double along) {
        final double upward = land.faces(across, along).map(Spot::up).orElseGet(() -> {
            final double by = land.apart() / 2;
            return new Vec3((land.natural(across - by, along) - land.natural(across + by, along)) / (2 * by), 1, (land
                    .natural(across, along - by) - land.natural(across, along + by)) / (2 * by)).unit().y();
        });
        final double high = land.high(across, along);
        final Ground ground = land.cover(across, along, high, upward);
        return shades.code(ground, ground == Ground.FOREST ? land.beneath(across, along, high, upward) : ground);
    }
}
