package com.example.fxsuite.vulkan.bench.card;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Desk;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Print;
import com.example.fxsuite.vulkan.device.Spent;
import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.form.Panel;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Pictured;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Picture;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Consumer;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What a long list of pictures costs, said and not held: a thousand plates that each wear a picture of their own, told
 * it by a draw to each and by a copy to each, in two sizes of window; and four thousand pictures of many sizes and
 * shapes, twenty of them let go and twenty others put on the card between every two frames. The card is opened as it
 * is played on, the validation layer left out, since the layer is most of a frame here. Run only where it is asked for,
 * with {@code -Dbench.measure=true}.
 */
class PicturesMeasuredOnTheCardTest {

    private static final int WIDE = 100;
    private static final int FRAMES = 200;
    private static final Vec3 WHITE = new Vec3(1, 1, 1);

    private final Laid laid = new Laid().picturing(true);
    private final Light light = new Light(new Vec3(0, -1, 1), new Vec3(0.6, 0.6, 0.6), new Vec3(0.4, 0.4, 0.4));

    @BeforeEach
    void onlyWhereAskedFor() {
        Assumptions.assumeTrue(Boolean.getBoolean("bench.measure"), "run with -Dbench.measure=true");
    }

    private Look look() {
        final Point at = new Seen().at();
        return new Look(laid, new Surface(new Pictured(0, at.across().over(WIDE).plus(new Real(0.5)), new Real(1).less(
                at.up().over(WIDE))).colour(), List.of(), new Colour(0, 0, 0), 8));
    }

    /** A chequer of squares thirty-two points each way, in a colour of the picture's own. */
    private Layers chequer(final int width, final int height, final int one) {
        final int own = 40 + one % 10 * 21 << 16 | 40 + one / 10 % 10 * 21 << 8 | 40 + one / 100 % 10 * 21;
        final int[] all = new int[width * height];
        for (int point = 0; point < all.length; point++) {
            all[point] = 0xff000000 | ((point / width / 32 + point % width / 32) % 2 == 0 ? own : own / 2 & 0x7f7f7f);
        }
        return new Layers(width, height, List.of(all));
    }

    /** Where plate {@code one} stands, of rows of {@code across}, {@code down} of them, over the same ground. */
    private Mat4 stands(final int one, final int across, final int down) {
        final double wide = 800.0 / across;
        final double tall = 450.0 / down;
        return new Mat4(new Vec3((one % across - (across - 1) / 2.0) * wide, (one / across - down / 2.0) * tall, 0))
                .times(new Sized(0.95 * wide / WIDE, 0.95 * tall / WIDE, 1).matrix());
    }

    private void frame(final Canvas canvas, final Camera seen, final Consumer<Pass> all) {
        canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, seen, light).filling((double) canvas.width() / canvas
                .height()), all);
    }

    /** For as long as the card takes to come to its full pace from standing idle. */
    private void warmed(final Canvas canvas, final Camera seen, final Consumer<Pass> all) {
        final long idle = System.nanoTime();
        while (System.nanoTime() - idle < 1_500_000_000L) {
            frame(canvas, seen, all);
        }
    }

    private int[] timed(final Card card, final Canvas canvas, final Camera seen, final Consumer<Pass> all,
                        final String said) {
        warmed(canvas, seen, all);
        final double[] took = new double[FRAMES];
        card.spent();
        for (int one = 0; one < FRAMES; one++) {
            final long began = System.nanoTime();
            frame(canvas, seen, all);
            took[one] = (System.nanoTime() - began) / 1e6;
        }
        final Spent spent = card.spent();
        Arrays.sort(took);
        System.out.printf(Locale.ROOT, "PICTURES %d by %d, %s: %.2f ms a frame, %.2f of nineteen in twenty; writing it"
                + " %.2f, the card %.2f%n", canvas.width(), canvas.height(), said, took[FRAMES / 2], took[FRAMES * 19
                        / 20], spent.recorded() / FRAMES, spent.done() / FRAMES);
        return canvas.pixels();
    }

    @Test
    void aThousandPlatesEachItsOwnPictureByADrawToEachAndByACopyToEach() throws IOException {
        final int many = 1_000;
        try (Desk desk = new Desk(); Card card = new Card(desk, false); Looked look = new Looked(card, look());
             Shaped form = new Shaped(card, laid, new Panel(WIDE, WIDE, WIDE).formed()); Copies copies = card.copies(
                     laid, many)) {
            final List<Layers> points = IntStream.range(0, many).mapToObj(one -> chequer(256, 256, one)).toList();
            final double held = card.memory().carded();
            final long began = System.nanoTime();
            final List<Print> prints = new ArrayList<>();
            points.forEach(one -> prints.add(card.print(one)));
            final double entered = (System.nanoTime() - began) / 1e6 / many;
            System.out.printf(Locale.ROOT, "PICTURES %s; %.0f MB more of the card's own; each put on it in %.2f ms by"
                    + " itself", card.printed().said(), card.memory().carded() - held, entered);
            final long letting = System.nanoTime();
            prints.forEach(Print::close);
            final double let = (System.nanoTime() - letting) / 1e6 / many;
            prints.clear();
            final long together = System.nanoTime();
            for (int one = 0; one < many; one += 20) {
                prints.addAll(card.prints(points.subList(one, one + 20)));
            }
            System.out.printf(Locale.ROOT, ", in %.2f twenty at a time, and let go in %.3f%n", (System.nanoTime()
                    - together) / 1e6 / many, let);
            copies.filled(IntStream.range(0, many).mapToObj(one -> laid.copied(stands(one, 40, 25), prints.get(one)
                    .place())).toList());
            for (final int[] size : List.of(new int[] {1_920, 1_080}, new int[] {3_840, 2_080})) {
                try (Canvas canvas = card.canvas(size[0], size[1])) {
                    for (final int tilt : List.of(0, 65)) {
                        final Camera seen = new Orbit(new Vec3(0, 0, 0), 0, tilt, 600).camera(40, 1);
                        final int[] each = timed(card, canvas, seen, pass -> {
                            for (int one = 0; one < many; one++) {
                                look.drawn(pass, form, stands(one, 40, 25), seen, 1, WHITE, prints.get(one).place());
                            }
                        }, tilt + " degrees aside, a draw to each");
                        final int[] all = timed(card, canvas, seen, pass -> look.drawn(pass, form, new Mat4(), seen, 1,
                                WHITE, copies), tilt + " degrees aside, a copy to each");
                        assertArrayEquals(each, all, "the same picture either way");
                        kept(new Picture(size[0], all), "pictures-" + size[1] + "-" + tilt + ".png");
                    }
                }
            }
            prints.forEach(Print::close);
        }
    }

    @Test
    void fourThousandPicturesOfManySizesTwentyComingAndTwentyGoingBetweenEveryTwoFrames() throws IOException {
        final int many = 4_000;
        final int apiece = 20;
        final Random chance = new Random(11);
        // most of them small, as most things are far off; one in five wider than tall or taller than wide
        final List<Integer> ways = List.of(64, 64, 64, 96, 128, 128, 128, 192, 256, 256, 384, 512, 768, 1_024);
        final List<Layers> points = IntStream.range(0, 600).mapToObj(one -> {
            final int width = ways.get(chance.nextInt(ways.size()));
            return chequer(width, chance.nextInt(5) == 0 ? ways.get(chance.nextInt(ways.size())) : width, one);
        }).toList();
        try (Desk desk = new Desk(); Card card = new Card(desk, false); Looked look = new Looked(card, look());
             Shaped form = new Shaped(card, laid, new Panel(WIDE, WIDE, WIDE).formed()); Copies copies = card.copies(
                     laid, many)) {
            final List<Print> prints = new ArrayList<>();
            final long began = System.nanoTime();
            while (prints.size() < many) {
                prints.addAll(card.prints(IntStream.range(0, apiece).mapToObj(one -> points.get(chance.nextInt(points
                        .size()))).toList()));
            }
            System.out.printf(Locale.ROOT, "PICTURES %s, in %d pieces, put there in %.1f s%n", card.printed().said(),
                    card.printed().fields(), (System.nanoTime() - began) / 1e9);
            for (final int[] size : List.of(new int[] {1_920, 1_080}, new int[] {3_840, 2_080})) {
                try (Canvas canvas = card.canvas(size[0], size[1])) {
                    final Camera seen = new Orbit(new Vec3(0, 0, 0), 0, 0, 640).camera(40, 1);
                    final Consumer<Pass> all = pass -> look.drawn(pass, form, new Mat4(), seen, 1, WHITE, copies);
                    copies.filled(placed(prints));
                    timed(card, canvas, seen, all, "four thousand, none coming or going");
                    double longest = 0;
                    double sum = 0;
                    double changing = 0;
                    double worst = 0;
                    for (int frame = 0; frame < 1_000; frame++) {
                        final long at = System.nanoTime();
                        for (int one = 0; one < apiece; one++) {
                            prints.remove(chance.nextInt(prints.size())).close();
                        }
                        final List<Layers> come = IntStream.range(0, apiece).mapToObj(one -> points.get(chance.nextInt(
                                points.size()))).toList();
                        prints.addAll(card.prints(come));
                        final double changed = (System.nanoTime() - at) / 1e6;
                        copies.filled(placed(prints));
                        frame(canvas, seen, all);
                        final double took = (System.nanoTime() - at) / 1e6;
                        longest = Math.max(longest, took);
                        worst = Math.max(worst, changed);
                        sum += took;
                        changing += changed;
                    }
                    System.out.printf(Locale.ROOT, "PICTURES %d by %d, twenty coming and twenty going each frame, a"
                            + " thousand frames: %.2f ms on the mean, the longest %.2f; of it the coming and going"
                            + " %.2f, %.2f at the most; %s, in %d pieces%n", canvas.width(), canvas.height(), sum
                            / 1_000, longest, changing / 1_000, worst, card.printed().said(), card.printed().fields());
                    kept(new Picture(size[0], canvas.pixels()), "pictures-coming-and-going-" + size[1] + ".png");
                }
            }
            assertEquals(many, card.printed().pictures());
            Collections.shuffle(prints, chance);
            prints.forEach(Print::close);
            assertEquals(0, card.printed().pictures());
        }
    }

    private List<com.example.fxsuite.vulkan.layout.Filling> placed(final List<Print> prints) {
        return IntStream.range(0, prints.size()).mapToObj(one -> laid.copied(stands(one, 80, 50), prints.get(one)
                .place())).toList();
    }

    private void kept(final Picture picture, final String name) throws IOException {
        Files.createDirectories(Path.of("target", "card"));
        ImageIO.write(picture.image(), "png", Path.of("target", "card", name).toFile());
    }
}
