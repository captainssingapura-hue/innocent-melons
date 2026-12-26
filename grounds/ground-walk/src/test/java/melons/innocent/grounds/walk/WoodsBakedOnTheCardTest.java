package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bake.Bake;
import com.example.fxsuite.vulkan.bake.BakeShelf;
import com.example.fxsuite.vulkan.bake.Baker;
import com.example.fxsuite.vulkan.bake.Baking;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.bake.Kiln;
import com.example.fxsuite.vulkan.bake.Order;
import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import com.example.fxsuite.vulkan.worked.Truly;
import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A made-up wood on the card, every tree of it beside the sheets that wear its bakes: a cell baked twice is the same
 * bytes, whether at once or a step at a time; straight down the two are as light as each other and nearly alike; from
 * further and further aside less and less so, which is said and not held. With room for a few cells the nearest have
 * it; and nothing drawn waits for a bake.
 */
@Tag("slow")
class WoodsBakedOnTheCardTest {

    private static final String BAKED_DIR = "baked.dir";
    private static final String SHADOWS = "land.growth.shadows";
    private static final int REAL = 0;
    private static final int BAKED = 1;
    private static final int NEAR = 2;

    private final Relief land = new Relief(new Copse(), 200_000, 200_000, 100_000, 2_500);
    @TempDir
    private Path kept;
    private String before;

    @BeforeEach
    void bakesAreKeptApart() {
        before = System.getProperty(BAKED_DIR);
        System.setProperty(BAKED_DIR, kept.toString());
    }

    @AfterEach
    void andAsTheyWereAfter() {
        System.clearProperty(SHADOWS);
        if (before == null) {
            System.clearProperty(BAKED_DIR);
        } else {
            System.setProperty(BAKED_DIR, before);
        }
    }

    @Test
    void aCellBakedTwiceIsTheSameBytesAtOnceOrAStepAtATime() throws IOException {
        final WoodBake wood = new WoodBake(new WoodCell(land, -2, 0), new TreesFormed(), new Surfaced(),
                new WoodWorn());
        final Order order = wood.order(128);
        try (Card card = new Card(); Kiln kiln = new Kiln(card)) {
            final Baker baker = new Baker(card, new BakeShelf(kept));
            final Bake once = baker.baked(order, wood::pieces);
            try (Stream<Path> all = Files.list(kept)) {
                for (final Path one : all.toList()) {
                    Files.delete(one);
                }
            }
            assertEquals(Optional.empty(), baker.kept(order));
            double longest = 0;
            int steps = 0;
            final Bake again;
            try (Baking baking = baker.begun(order, wood.pieces(), kiln)) {
                boolean more = true;
                while (more) {
                    final long began = System.nanoTime();
                    more = baking.stepped();
                    longest = Math.max(longest, (System.nanoTime() - began) / 1e6);
                    steps++;
                }
                again = baker.done(baking);
            }
            System.out.printf("WOODS a cell baked in %d steps, the longest %.1f ms, its looks made among them%n", steps,
                    longest);
            assertEquals(2, baker.made());
            for (final Fact fact : order.facts()) {
                assertArrayEquals(once.picture(fact), again.picture(fact), fact.name());
                assertArrayEquals(once.picture(fact), baker.kept(order).orElseThrow().picture(fact), fact.name());
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** The land with what grows on it, and what a picture of it is taken with. */
    private record Seen(Laid laid, Canvas canvas, Shaded shadows, Developing developing, LandPlace ground,
                        GrowthDrawn growth) {

        private Picture taken(final Camera camera, final boolean grown) {
            do {
                ground.readied(camera);
                growth.readied(camera);
            } while (!ground.settled() || !growth.settled());
            final Daylight day = new Truly().set(60, 232, false);
            final Consumer<Pass> all = pass -> {
                ground.drawn(pass, camera);
                if (grown) {
                    growth.drawn(pass, camera);
                }
            };
            developing.told(canvas, new Asked.Brightness(true, true, 0, 0.02), day.light());
            shadows.drawn(canvas, day.sky(), new Framed(laid, camera, day.light()).brightened(true), laid.rays()
                    ? Shadowing.RAYS : Shadowing.PICTURE, new Beam(new Vec3(0, 0, 0), day.light().sunTowards(), 6_000,
                            6_000), all, all);
            return new Picture(canvas.width(), canvas.pixels());
        }
    }

    /**
     * Where either of two pictures has a wood and a third has none: how many pixels that is, how far apart the two are
     * on the mean, how much lighter the first is, how light the second, and how far apart they are at the most.
     */
    private double[] apart(final Picture baked, final Picture real, final Picture bare) {
        final double[] told = new double[5];
        for (int y = 0; y < real.height(); y++) {
            for (int x = 0; x < real.width(); x++) {
                if (real.at(x, y) != bare.at(x, y) || baked.at(x, y) != bare.at(x, y)) {
                    int most = 0;
                    for (int part = 0; part < 3; part++) {
                        final int less = baked.part(x, y, part) - real.part(x, y, part);
                        most = Math.max(most, Math.abs(less));
                        told[2] += less / 3.0;
                        told[3] += real.part(x, y, part) / 3.0;
                    }
                    told[0]++;
                    told[1] += most;
                    told[4] = Math.max(told[4], most);
                }
            }
        }
        return new double[] {told[0], told[1] / told[0], told[2] / told[0], told[3] / told[0], told[4]};
    }

    /**
     * The trees are had twice: none casting a shadow, as trees are drawn from three hundred metres off, and every one
     * casting its own; what a sheet's bake keeps of them is to be between the two.
     */
    @Test
    void aWoodWearingItsBakeBesideItsTreesFromStraightDownAndFurtherAndFurtherAside() {
        try (Card card = new Card(); Canvas canvas = card.canvas(1_080, 1_080)) {
            final Laid laid = new Laid().asking(card.rays());
            try (Shaded shadows = new Shaded(card, laid, 1_024); Developing developing = new Developing(card);
                 LandPlace ground = new LandPlace(card, laid, new Stacked(land), Optional.empty(), "a copse");
                 Gallery gallery = new Gallery(card); GrowthDrawn plain = growth(card, laid, 0, gallery);
                 GrowthDrawn shadowed = growth(card, laid, 2_000, gallery)) {
                for (final int aside : List.of(0, 30, 60, 80)) {
                    // the cell and some of those about it from as far off as sheets are, close by a long lens
                    final Vec3 middle = new Vec3(-37_500, land.high(-37_500, 12_500), 12_500);
                    final Camera camera = new Orbit(middle, 30, 90 - Math.max(aside, 1), 150_000).camera(10, 100);
                    final Seen seen = new Seen(laid, canvas, shadows, developing, ground, plain);
                    plain.dials().getFirst().set(REAL);
                    final Picture bare = seen.taken(camera, false);
                    final Picture real = seen.taken(camera, true);
                    shadowed.dials().getFirst().set(REAL);
                    final Picture dark = new Seen(laid, canvas, shadows, developing, ground, shadowed).taken(camera,
                            true);
                    plain.dials().getFirst().set(BAKED);
                    final Picture baked = seen.taken(camera, true);
                    kept(real, "copse-" + aside + "-real");
                    kept(dark, "copse-" + aside + "-real-shadowed");
                    kept(baked, "copse-" + aside + "-baked");
                    final double[] told = apart(baked, real, bare);
                    final double[] other = apart(baked, dark, bare);
                    System.out.printf(Locale.ROOT, "WOODS %d degrees from straight down, %.0f pixels: beside trees with"
                            + " no shadows %.1f of 255 apart on the mean, %.0f at most and %+.1f brighter than their"
                            + " %.1f; beside trees with shadows %.1f, %.0f and %+.1f than %.1f%n", aside, told[0],
                            told[1], told[4], told[2], told[3], other[1], other[4], other[2], other[3]);
                    if (aside == 0 && laid.rays()) {
                        assertTrue(told[0] > 500_000 && told[2] < 0 && other[2] > 0 && told[1] < 20, "straight down, by"
                                + " its lightness between the two: " + told[2] + " and " + other[2]);
                    }
                }
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    private GrowthDrawn growth(final Card card, final Laid laid, final int metres, final Gallery gallery) {
        System.setProperty(SHADOWS, Integer.toString(metres));
        return new GrowthDrawn(card, laid, land, gallery);
    }

    private void kept(final Picture picture, final String name) {
        try {
            Files.createDirectories(Path.of("target", "card"));
            ImageIO.write(picture.image(), "png", Path.of("target", "card", name + ".png").toFile());
        } catch (final IOException unwritten) {
            throw new UncheckedIOException(unwritten);
        }
    }

    @Test
    void withRoomForAFewTheNearestHaveItAndTheRestAreTheirTreesAndNoFrameWaits() {
        // room for three cells and no more
        try (Card card = new Card(); Gallery gallery = new Gallery(card, 0.85)) {
            final Laid laid = new Laid().asking(card.rays());
            try (WoodsDrawn woods = new WoodsDrawn(card, laid, land, new Copse().grown(land::high),
                    gallery, new Reach())) {
                woods.dials().getFirst().set(NEAR);
                woods.dials().getLast().set(300);
                final Vec3 west = new Vec3(-90_000, 6_500, -90_000);
                final Vec3 east = new Vec3(-10_000, 6_500, 90_000);
                woods.readied(west);
                assertTrue(woods.said().contains(" 0 baked,"), "before anything is made it is all trees: " + woods
                        .said());
                for (final Vec3 eye : List.of(west, east, west)) {
                    woods.readied(eye);
                    while (!woods.settled()) {
                        woods.readied(eye);
                    }
                    assertTrue(woods.said().contains(" 3 baked,") && woods.said().contains(" 3 sheets on the card"),
                            woods.said());
                }
                assertTrue(woods.said().contains("6 baked now") && woods.said().contains("found kept"), "those let go"
                        + " are taken from where they are kept: " + woods.said());
                woods.dials().getFirst().set(REAL);
                woods.readied(west);
                assertTrue(woods.settled() && woods.said().contains(" 0 baked,"), woods.said());
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }
}
