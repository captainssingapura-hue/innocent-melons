package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import com.example.fxsuite.vulkan.worked.Truly;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.houses.walk.Roofed;
import melons.innocent.houses.walk.Roofs;
import melons.innocent.houses.walk.Shown;
import melons.innocent.houses.walk.Variations;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;
import melons.innocent.towers.walk.TowersPlace;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.DoubleBinaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Village houses whose roofs wear bakes of their tiles, beside a wood whose cells wear bakes of their trees, in one
 * frame: pictures of two sizes and of unlike things, all of one list and within one budget. Which of them came first,
 * and so what place each has, makes no difference to a single pixel; both look as they do with every tile and every
 * tree; and with room for a few the nearest have it, roofs or woods.
 */
@Tag("slow")
class RoofsBesideAWoodOnTheCardTest {

    private static final String BAKED_DIR = "baked.dir";
    private static final int REAL = 0;
    private static final int BAKED = 1;

    private final Relief land = new Relief(new Beside(new Copse()), 200_000, 200_000, 100_000, 2_500);
    private final Variations houses = new Variations();
    private final Stand stand = new Stand(houses.house(), new Matrix(new Tower(), houses.stood()));
    private final Scene scene = stand.scene();
    private final Camera camera = new Orbit(new Vec3(-3_000, 0, 0), 300, 16, 16_000).camera(48, 10);
    @TempDir
    private Path kept;
    private String before;

    /** The made-up wood moved west of a level field for the houses to stand on, and let down to it. */
    private record Beside(Copse wood) implements Heights {

        private static final double WEST = 7_000;
        private static final double DOWN = 6_000;

        @Override
        public double high(final double across, final double along) {
            return Math.clamp((-across - WEST) / 5_000, 0, 1) * (wood.high(across + WEST, along) - DOWN);
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }

        @Override
        public Ground cover(final double across, final double along, final double high, final double upward) {
            return wood.cover(across + WEST, along, high, upward);
        }

        @Override
        public boolean grows() {
            return true;
        }

        @Override
        public List<Grown> grown(final DoubleBinaryOperator high) {
            return moved(wood.grown((x, z) -> high.applyAsDouble(x - WEST, z)));
        }

        @Override
        public List<Grown> grown(final double across, final double along, final double reach,
                                 final DoubleBinaryOperator high) {
            return moved(wood.grown(across + WEST, along, reach, (x, z) -> high.applyAsDouble(x - WEST, z)));
        }

        private List<Grown> moved(final List<Grown> all) {
            return all.stream().map(one -> new Grown(one.foot().minus(new Spot(WEST, 0, 0)), one.up(), one.turned(), one
                    .sized(), one.sort())).toList();
        }
    }

    @BeforeEach
    void bakesAreKeptApart() {
        before = System.getProperty(BAKED_DIR);
        System.setProperty(BAKED_DIR, kept.toString());
    }

    @AfterEach
    void andAsTheyWereAfter() {
        if (before == null) {
            System.clearProperty(BAKED_DIR);
        } else {
            System.setProperty(BAKED_DIR, before);
        }
    }

    /** The two and the ground they stand on, on a card, their pictures in one gallery. */
    private record Both(Card card, Canvas canvas, Laid laid, Shaded shadows, Developing developing, LandPlace ground,
                        Gallery gallery, GrowthDrawn wood, Roofed roofs) implements AutoCloseable {

        /** Made ready until nothing more is wanted, the roofs asking first or the wood. */
        private void readied(final Camera seen, final boolean roofsFirst) {
            do {
                ground.readied(seen);
                if (roofsFirst) {
                    roofs.readied(seen);
                }
                wood.readied(seen);
                roofs.readied(seen);
            } while (!ground.settled() || !wood.settled());
        }

        private Picture taken(final Camera seen, final int how, final boolean roofsFirst) {
            wood.dials().getFirst().set(how);
            roofs.shown(how == REAL ? Shown.REAL : Shown.BAKED);
            readied(seen, roofsFirst);
            final Daylight day = new Truly().set(48, 200, false);
            final Consumer<Pass> all = pass -> {
                ground.drawn(pass, seen);
                wood.drawn(pass, seen);
                roofs.drawn(pass, seen);
            };
            developing.told(canvas, new Asked.Brightness(true, true, 0, 0.02), day.light());
            shadows.drawn(canvas, day.sky(), new Framed(laid, seen, day.light()).brightened(true), laid.rays()
                    ? Shadowing.RAYS : Shadowing.PICTURE, new Beam(new Vec3(0, 0, 0), day.light().sunTowards(), 6_000,
                            6_000), all, pass -> {
                                all.accept(pass);
                                roofs.seenThrough(pass, seen);
                            });
            return new Picture(canvas.width(), canvas.pixels());
        }

        @Override
        public void close() {
            roofs.close();
            wood.close();
            gallery.close();
            ground.close();
            developing.close();
            shadows.close();
        }
    }

    private Both both(final Card card, final Canvas canvas, final double megabytes) {
        final Laid laid = new Laid().asking(card.rays());
        final Gallery gallery = new Gallery(card, megabytes);
        final LandPlace ground = new LandPlace(card, laid, new Stacked(land), Optional.empty(), "beside a village");
        final TowersPlace walls = new TowersPlace(card, laid, stand, () -> scene, Optional.empty(), false);
        return new Both(card, canvas, laid, new Shaded(card, laid, 1_024), new Developing(card), ground, gallery,
                new GrowthDrawn(card, laid, land, gallery), new Roofed(card, laid, walls, new Roofs(stand, houses
                        .house()).all(), () -> scene, Shown.REAL, Optional.of(gallery)));
    }

    @Test
    void bothWearTheirBakesInOneFrameWhicheverCameFirst() throws IOException {
        int[] first = {};
        for (final boolean roofsFirst : List.of(true, false)) {
            try (Card card = new Card(); Canvas canvas = card.canvas(1_920, 1_080);
                 Both both = both(card, canvas, 512)) {
                final Picture baked = both.taken(camera, BAKED, roofsFirst);
                assertEquals(15, both.roofs().baked(), "every tiled roof");
                assertTrue(both.wood().said().contains(" 0 cells every tree"), both.wood().said());
                System.out.println("TOGETHER " + (roofsFirst ? "the roofs first: " : "the wood first: ") + both
                        .gallery().said() + "; " + card.printed().said());
                if (roofsFirst) {
                    first = canvas.pixels();
                    kept(baked, "roofs-beside-a-wood-baked");
                    final Picture real = both.taken(camera, REAL, true);
                    assertEquals(0, both.roofs().baked());
                    kept(real, "roofs-beside-a-wood-real");
                    said(baked, real);
                } else {
                    assertArrayEquals(first, canvas.pixels(), "whatever place each has, the same at every pixel");
                }
                assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
            }
        }
    }

    private void said(final Picture baked, final Picture real) {
        double apart = 0;
        double lighter = 0;
        double light = 0;
        for (int y = 0; y < real.height(); y++) {
            for (int x = 0; x < real.width(); x++) {
                for (int part = 0; part < 3; part++) {
                    apart += Math.abs(baked.part(x, y, part) - real.part(x, y, part)) / 3.0;
                    lighter += (baked.part(x, y, part) - real.part(x, y, part)) / 3.0;
                    light += real.part(x, y, part) / 3.0;
                }
            }
        }
        final double all = real.height() * real.width();
        System.out.printf(Locale.ROOT, "TOGETHER baked against every tile and every tree, over the whole picture: %.1f"
                + " of 255 apart on the mean, %+.1f brighter than their %.1f%n", apart / all, lighter / all, light
                        / all);
        assertTrue(apart / all < 12 && Math.abs(lighter / all) < 4, "they are the same things seen");
    }

    /** With room for the five roofs' pictures and a little more, from over the houses and then from over the wood. */
    @Test
    void withRoomForAFewTheNearestHaveItRoofsOrWoods() {
        try (Card card = new Card(); Canvas canvas = card.canvas(320, 180)) {
            final double roofs;
            try (Both both = both(card, canvas, 512)) {
                both.roofs().shown(Shown.BAKED);
                both.roofs().readied(camera);
                assertEquals(5, card.printed().pictures());
                roofs = card.printed().used();
            }
            try (Both both = both(card, canvas, roofs + 0.6)) {
                both.wood().dials().getFirst().set(BAKED);
                both.roofs().shown(Shown.BAKED);
                final Camera village = new Orbit(new Vec3(0, 0, 0), 0, 60, 8_000).camera(48, 10);
                both.readied(village, true);
                assertEquals(15, both.roofs().baked(), "over the houses their roofs have it");
                assertEquals(2, baked(both.wood()), "and two cells what is left: " + both.wood().said());
                final Camera wood = new Orbit(new Vec3(-80_000, 0, 0), 0, 60, 8_000).camera(48, 10);
                both.readied(wood, true);
                both.readied(wood, true);
                assertTrue(both.roofs().baked() < 15, "far off over the wood fewer do: " + both.roofs().baked());
                assertTrue(baked(both.wood()) > 20, "and the wood under it has it: " + both.wood().said());
                System.out.println("TOGETHER over the wood with little room: " + both.roofs().baked() + " roofs and "
                        + baked(both.wood()) + " cells baked, " + both.gallery().said());
                assertTrue(card.printed().used() < roofs + 1, both.gallery().said());
                both.taken(village, BAKED, true);
                assertEquals(15, both.roofs().baked(), "and back again");
            }
            assertEquals(0, card.printed().pictures());
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** How many cells the wood says are drawn baked. */
    private int baked(final GrowthDrawn wood) {
        final Matcher said = Pattern.compile("(\\d+) baked,").matcher(wood.said());
        assertTrue(said.find(), wood.said());
        return Integer.parseInt(said.group(1));
    }

    private void kept(final Picture picture, final String name) throws IOException {
        Files.createDirectories(Path.of("target", "card"));
        ImageIO.write(picture.image(), "png", Path.of("target", "card", name + ".png").toFile());
    }
}
