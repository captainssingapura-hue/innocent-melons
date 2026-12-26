package com.example.fxsuite.vulkan.bench.card;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Lamps;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Print;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.form.Panel;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Lighting;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Lamp;
import com.example.fxsuite.vulkan.shade.Lamping;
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
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import com.example.fxsuite.vulkan.worked.Worked;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pictures worn by flat plates on the card. A plate of one oblong wears a picture of a chequer for its colour and one
 * of a field of round bumps for the way it faces: the card draws it as Java works it out from the same points; and it
 * is lit as a plate is whose own mesh faces at its many points as the bumps do, by the sun with shadows found either
 * way, and by a lamp where brightness is true. An oblong picture is Java's too. And a thousand plates, each told a
 * picture of its own, are drawn with one look, each in its own colour, by a draw to each and by one for all. The
 * validation layer has nothing to say of any of it, and the pictures are kept in {@code target/card} to be looked at.
 */
@Tag("slow")
class PicturesWornOnTheCardTest {

    private static final int SIZE = 720;
    /** How many points each way the pictures are, and how many bumps and squares lie across the plate. */
    private static final int POINTS = 256;
    private static final int BUMPS = 6;
    private static final int SQUARES = 8;
    /** The plate, a metre each way, and how far a bump stands out of it, in centimetres. */
    private static final double WIDE = 100;
    private static final double PROUD = 3;
    /** How far apart the card and Java may be at a pixel, of 255, and be the same. */
    private static final int CLOSE = 3;

    private final Laid laid = new Laid().picturing(true);
    private final Daylight day = new Daylight();
    /** The sun over the eye's left shoulder, forty degrees up. */
    private final Light light = day.light().sunAt(40, 215);
    private final Mesh plate = new Panel(WIDE, WIDE, WIDE).formed();
    private final Vec3 here = new Vec3(0, 0, 0);
    private final Camera camera = new Orbit(new Vec3(0, WIDE / 2, 0), -20, 15, 170).camera(40, 1);
    private final Surface smooth = new Surface(picture(0).colour(), List.of(), new Colour(0.4, 0.4, 0.4), 24)
            .mirroring(new Colour(0.05, 0.05, 0.05)).glancing(new Colour(0.6, 0.6, 0.6));
    private final Surface worn = smooth.facing(picture(1).facing());
    private final int[] chequer = chequer();
    private final int[] bumps = bumps();
    /** The two as one picture of two layers. */
    private final Layers relief = new Layers(POINTS, List.of(chequer, bumps));

    /** What draws a plate in {@code look}, its mesh {@code form}, standing where it is said to. */
    private record Plate(Looked look, Shaped form, int wears) {

        private void drawn(final Pass pass, final Vec3 at, final Camera seen) {
            look.drawn(pass, form, new Mat4(at), seen, 1, new Vec3(1, 1, 1), wears);
        }
    }

    @Test
    void aFlatPlateWearingAPictureOfAReliefIsJavasAtEveryPixelAndIsLitAsOneThatHasIt() throws IOException {
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE);
             Print print = card.print(relief); Looked wearing = new Looked(card, new Look(laid, worn));
             Looked plain = new Looked(card, new Look(laid, smooth)); Shaped flat = new Shaped(card, laid, plate);
             Shaped faced = new Shaped(card, laid, faced())) {
            final Picture baked = drawn(canvas, pass -> new Plate(wearing, flat, print.place()).drawn(pass, here,
                    camera));
            kept(baked, "relief-worn.png");
            final Picture java = new Worked(new Look(laid, worn), plate, here, camera, light, day.sky(), 1)
                    .wearing(relief).picture(SIZE, SIZE);
            kept(java, "relief-worn-by-java.png");
            final Apart within = new Apart(baked, java, day.sky(), true);
            final Apart whole = new Apart(baked, java, day.sky(), false);
            System.out.println("a relief worn, the card against Java, away from its edge: " + within.said());
            System.out.println("the same, its edge and all: " + whole.said());
            final Picture formed = drawn(canvas, pass -> new Plate(plain, faced, print.place()).drawn(pass, here,
                    camera));
            kept(formed, "relief-on-the-mesh.png");
            final Apart mesh = new Apart(baked, formed, day.sky(), true);
            System.out.println("a relief worn against one on the mesh's own points: " + mesh.said());
            final Picture unworn = drawn(canvas, pass -> new Plate(plain, flat, print.place()).drawn(pass, here,
                    camera));
            kept(unworn, "relief-left-off.png");
            final Apart left = new Apart(baked, unworn, day.sky(), true);
            System.out.println("a relief worn against none: " + left.said());
            final Camera aside = new Orbit(new Vec3(0, WIDE / 2, 0), -20, 15, 330).camera(40, 1);
            kept(drawn(canvas, aside, pass -> {
                new Plate(wearing, flat, print.place()).drawn(pass, new Vec3(-WIDE * 0.55, 0, 0), aside);
                new Plate(plain, faced, print.place()).drawn(pass, new Vec3(WIDE * 0.55, 0, 0), aside);
            }), "relief-worn-beside-the-mesh.png");
            assertTrue(within.looked() > 100_000, "the plate fills the picture: " + within.looked());
            assertTrue(within.most() <= CLOSE, "the card and Java: " + within.said());
            assertTrue(mesh.most() <= CLOSE, "worn and on the mesh: " + mesh.said());
            assertTrue(left.most() > 60, "and it is no small thing to wear one: " + left.said());
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void withShadowsFoundEitherWayAndByALampWhereBrightnessIsTrueItIsStillLitAsTheMeshThatHasIt() throws IOException {
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE);
             Print print = card.print(relief); Developing developing = new Developing(card);
             Lamps lamps = card.lamps()) {
            final Laid asking = laid.asking(card.rays());
            try (Looked wearing = new Looked(card, new Look(asking, worn));
                 Looked plain = new Looked(card, new Look(asking, smooth));
                 Shaped flat = new Shaped(card, asking, plate); Shaped faced = new Shaped(card, asking, faced());
                 Shaded shadows = new Shaded(card, asking, 1024)) {
                // no ray sent for what a mirror shows: one from a mesh that is flat, and says it faces steeply aside,
                // goes down into the mesh itself, which is not what is compared here
                for (final Shadowing way : shadows.offered()) {
                    final Framed framed = new Framed(asking, camera, light, false);
                    final Picture baked = shaded(canvas, shadows, framed, way, new Plate(wearing, flat, print.place()));
                    final Picture formed = shaded(canvas, shadows, framed, way, new Plate(plain, faced, print.place()));
                    kept(baked, "relief-shaded-by-" + way + ".png");
                    final Apart apart = new Apart(baked, formed, day.sky(), true);
                    System.out.println("shadows by " + way + ", worn against on the mesh: " + apart.said());
                    assertTrue(apart.most() <= CLOSE, "shadows by " + way + ": " + apart.said());
                    // and with such rays sent, the plate alone in the world has only the sky and the ground to mirror
                    final Picture mirroring = shaded(canvas, shadows, new Framed(asking, camera, light), way,
                            new Plate(wearing, flat, print.place()));
                    final Apart itself = new Apart(mirroring, baked, day.sky(), true);
                    assertTrue(itself.most() <= 1, "it never mirrors itself, by " + way + ": " + itself.said());
                }
                // a dark place, and one lamp a metre and a half before the plate, high to its right
                final Light dark = new Light(new Vec3(0, -1, 0), new Vec3(0, 0, 0), new Vec3(1, 1, 1));
                lamps.filled(new Lamping(List.of(new Lamp(new Vec3(90, 130, -120), new Vec3(15, 0, 0),
                        new Vec3(0, 15, 0), new Vec3(9_000, 9_000, 9_000)))).packed());
                canvas.lit(Optional.of(lamps));
                developing.told(canvas, new Asked.Brightness(true, true, -4, 0), dark);
                final Framed framed = new Framed(asking, camera, dark, false).brightened(true)
                        .lamped(new Framed.Lamped(Lighting.NEAREST, 0, 1, 0));
                final Shadowing way = shadows.offered().getLast();
                final Picture baked = shaded(canvas, shadows, framed, way, new Plate(wearing, flat, print.place()));
                final Picture formed = shaded(canvas, shadows, framed, way, new Plate(plain, faced, print.place()));
                kept(baked, "relief-by-a-lamp.png");
                kept(formed, "relief-by-a-lamp-on-the-mesh.png");
                final Apart apart = new Apart(baked, formed, new Vec3(0, 0, 0), true);
                System.out.println("by a lamp, brightness true, worn against on the mesh: " + apart.said());
                assertTrue(apart.most() <= 8, "by a lamp: " + apart.said());
                assertTrue(brightest(baked) > 100, "the lamp lights it: " + brightest(baked));
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /**
     * Each told its own picture with its own draw, and then all of them copies in one draw, each copy told its own; and
     * then with every seventh picture let go and made again in another colour, which has a place that was free.
     */
    @Test
    void aThousandPlatesOfAThousandPicturesAreOneLookAndEachIsInItsOwnColourDrawnByItselfOrAsACopy()
            throws IOException {
        final int across = 40;
        final int many = 1_000;
        final int points = 64;
        final Light even = new Light(new Vec3(0, -1, 0), new Vec3(0, 0, 0), new Vec3(1, 1, 1));
        final Camera before = new Camera(new Vec3(0, 0, -1_000), new Vec3(1, 0, 0), new Vec3(0, 1, 0),
                new Vec3(0, 0, 1), 40, 1);
        final Surface flat = new Surface(picture(0).colour(), List.of(), new Colour(0, 0, 0), 8);
        try (Card card = new Card(); Canvas canvas = card.canvas(1_280, 1_280);
             Looked look = new Looked(card, new Look(laid, flat)); Shaped form = new Shaped(card, laid, plate);
             Copies copies = card.copies(laid, many)) {
            final List<Print> prints = new ArrayList<>(card.prints(IntStream.range(0, many).mapToObj(one -> plain(
                    points, colour(one))).toList()));
            System.out.println("a thousand plates of a thousand pictures: " + card.printed().said());
            final Consumer<Pass> each = pass -> {
                for (int one = 0; one < many; one++) {
                    look.drawn(pass, form, stands(one, across), before, 1, new Vec3(1, 1, 1), prints.get(one).place());
                }
            };
            canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, before, even).filling(1), each);
            final Picture picture = new Picture(canvas.width(), canvas.pixels());
            kept(picture, "a-thousand-plates.png");
            coloured(picture, before, across, one -> colour(one));
            for (int one = 0; one < many; one += 7) {
                prints.get(one).close();
            }
            for (int one = 0; one < many; one += 7) {
                prints.set(one, card.print(plain(one % 2 == 0 ? 16 : 100, colour(many - 1 - one))));
            }
            copies.filled(IntStream.range(0, many).mapToObj(one -> laid.copied(stands(one, across), prints.get(one)
                    .place())).toList());
            canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, before, even).filling(1), pass -> look.drawn(pass, form,
                    new Mat4(), before, 1, new Vec3(1, 1, 1), copies));
            coloured(new Picture(canvas.width(), canvas.pixels()), before, across, one -> colour(one % 7 == 0 ? many
                    - 1 - one : one));
            prints.forEach(Print::close);
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    private Layers plain(final int points, final int colour) {
        final int[] all = new int[points * points];
        Arrays.fill(all, colour);
        return new Layers(points, List.of(all));
    }

    /** Every plate's middle in the picture is of the colour {@code expected} has for it. */
    private void coloured(final Picture picture, final Camera before, final int across,
                          final IntUnaryOperator expected) {
        for (int one = 0; one < 1_000; one++) {
            final Vec3 middle = new Vec3((one % across - 19.5) * 17, (one / across - 12) * 17, 0);
            final Vec3 shown = before.seen(1).clip(before.from(middle)).shown();
            assertEquals(expected.applyAsInt(one), picture.at((int) ((shown.x() + 1) / 2 * picture.width()),
                    (int) ((shown.y() + 1) / 2 * picture.height())), "plate " + one);
        }
    }

    /** A picture wider than it is tall, and no power of two either way, is read by the card as Java reads it. */
    @Test
    void anOblongPictureIsJavasAtEveryPixelToo() throws IOException {
        final int across = 300;
        final int down = 130;
        final int[] colours = new int[across * down];
        for (int point = 0; point < colours.length; point++) {
            final int x = point % across;
            final int y = point / across;
            colours[point] = 0xff000000 | (int) (127 + 120 * Math.sin(x / 9.0)) << 16 | (int) (127 + 120 * Math.cos(y
                    / 7.0)) << 8 | (x * 255 / across);
        }
        final Layers oblong = new Layers(across, down, List.of(colours));
        final Surface plain = new Surface(picture(0).colour(), List.of(), new Colour(0, 0, 0), 8);
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE); Print print = card.print(oblong);
             Looked look = new Looked(card, new Look(laid, plain)); Shaped flat = new Shaped(card, laid, plate)) {
            final Picture shown = drawn(canvas, pass -> new Plate(look, flat, print.place()).drawn(pass, here, camera));
            kept(shown, "oblong-worn.png");
            final Apart apart = new Apart(shown, new Worked(new Look(laid, plain), plate, here, camera, light, day
                    .sky(), 1).wearing(oblong).picture(SIZE, SIZE), day.sky(), true);
            System.out.println("an oblong picture worn, the card against Java: " + apart.said());
            assertTrue(apart.looked() > 100_000 && apart.most() <= CLOSE, apart.said());
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /**
     * A whole of three plates in one look, two of them wearing a picture each and the third none: each as its piece
     * says; and all of them as a copy says, where the copy says a picture of its own.
     */
    @Test
    void thePiecesOfAWholeWearEachItsOwnPictureUnlessACopySaysOne() {
        final Surface flat = new Surface(picture(0).colour(), List.of(), new Colour(0, 0, 0), 8);
        final Light even = new Light(new Vec3(0, -1, 0), new Vec3(0, 0, 0), new Vec3(1, 1, 1));
        final Vec3 white = new Vec3(1, 1, 1);
        final Camera wide = new Orbit(new Vec3(0, WIDE / 2, 0), 0, 0, 700).camera(40, 1);
        try (Card card = new Card(); Canvas canvas = card.canvas(300, 300); Looked look = new Looked(card,
                new Look(laid, flat)); Print red = card.print(plain(4, 0xffc02040));
             Print blue = card.print(plain(8, 0xff10a0f0));
             Print green = card.print(plain(1, 0xff20c040)); Whole whole = new Whole(card, laid, List.of(
                     new Whole.Piece(look, white, plate, new Mat4(new Vec3(-120, 0, 0)), red.place()),
                     new Whole.Piece(look, white, plate, new Mat4(), blue.place()),
                     new Whole.Piece(look, white, plate, new Mat4(new Vec3(120, 0, 0)))));
             Copies plain = card.copies(laid, 1).filled(List.of(laid.copied(new Mat4())));
             Copies own = card.copies(laid, 1).filled(List.of(laid.copied(new Mat4(), green.place())))) {
            assertEquals(3, whole.draws(), "one look, and a draw to each picture");
            canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, wide, even).filling(1), pass -> whole.drawn(pass, wide,
                    plain));
            final Picture each = new Picture(300, canvas.pixels());
            assertEquals(List.of(0xffc02040, 0xff10a0f0, 0xffffffff), List.of(each.at(80, 150), each.at(150, 150), each
                    .at(220, 150)));
            canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, wide, even).filling(1), pass -> whole.drawn(pass, wide,
                    own));
            final Picture copied = new Picture(300, canvas.pixels());
            assertEquals(List.of(0xff20c040, 0xff20c040, 0xff20c040), List.of(copied.at(80, 150), copied.at(150, 150),
                    copied.at(220, 150)));
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** Where plate {@code one} of them stands: fourteen centimetres each way, seventeen from the next. */
    private Mat4 stands(final int one, final int across) {
        final double x = (one % across - (across - 1) / 2.0) * 17;
        final double y = (one / across - 12) * 17;
        return new Mat4(new Vec3(x, y - 7, 0)).times(new Sized(0.14, 0.14, 1).matrix());
    }

    /** A colour of plate {@code one}'s own: no two of a thousand alike. */
    private int colour(final int one) {
        return 0xff000000 | (40 + one % 10 * 21) << 16 | (40 + one / 10 % 10 * 21) << 8 | 40 + one / 100 * 21;
    }

    private Picture drawn(final Canvas canvas, final Consumer<Pass> drawing) {
        return drawn(canvas, camera, drawing);
    }

    private Picture drawn(final Canvas canvas, final Camera seen, final Consumer<Pass> drawing) {
        canvas.drawn(day.sky(), new Framed(laid, seen, light).filling(1), drawing);
        return new Picture(SIZE, canvas.pixels());
    }

    private Picture shaded(final Canvas canvas, final Shaded shadows, final Framed framed, final Shadowing way,
                           final Plate one) {
        final Vec3 sky = framed.bright() ? new Vec3(0, 0, 0) : day.sky();
        shadows.drawn(canvas, sky, framed, way, new Beam(new Vec3(0, WIDE / 2, 0), framed.light().sunTowards(), 400,
                400), pass -> one.drawn(pass, here, camera), pass -> {
                    one.drawn(pass, here, camera);
                    pass.laidOver();
                });
        return new Picture(SIZE, canvas.pixels());
    }

    private int brightest(final Picture picture) {
        int most = 0;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                most = Math.max(most, picture.part(x, y, 1));
            }
        }
        return most;
    }

    /** The plate's own picture {@code layer}, laid over the whole of it, its top at the plate's top. */
    private Pictured picture(final int layer) {
        final Point at = new Seen().at();
        return new Pictured(layer, at.across().over(WIDE).plus(new Real(0.5)), new Real(1).less(at.up().over(WIDE)));
    }

    private int[] chequer() {
        final int[] points = new int[POINTS * POINTS];
        for (int down = 0; down < POINTS; down++) {
            for (int across = 0; across < POINTS; across++) {
                points[down * POINTS + across] = (across * SQUARES / POINTS + down * SQUARES / POINTS) % 2 == 0
                        ? 0xffb08050 : 0xff507090;
            }
        }
        return points;
    }

    /** The way the relief faces at each point's middle, each of its three numbers kept a half and a half of itself. */
    private int[] bumps() {
        final int[] points = new int[POINTS * POINTS];
        for (int down = 0; down < POINTS; down++) {
            for (int across = 0; across < POINTS; across++) {
                final Vec3 way = way((across + 0.5) / POINTS * WIDE - WIDE / 2, WIDE - (down + 0.5) / POINTS * WIDE);
                points[down * POINTS + across] = 0xff000000 | part(way.x()) << 16 | part(way.y()) << 8
                        | part(way.z());
            }
        }
        return points;
    }

    private int part(final double number) {
        return (int) Math.round((0.5 + 0.5 * number) * 255);
    }

    /**
     * The way the relief faces at a place on the plate: round bumps, {@link #BUMPS} across and as many up, each a
     * cosine squared of how far the place is from its middle, standing out against the world's third way.
     */
    private Vec3 way(final double x, final double y) {
        final double each = WIDE / BUMPS;
        final double aside = x + WIDE / 2 - (Math.floor((x + WIDE / 2) / each) + 0.5) * each;
        final double over = y - (Math.floor(y / each) + 0.5) * each;
        final double from = Math.hypot(aside, over);
        final double reach = each / 2;
        if (from >= reach || from == 0) {
            return new Vec3(0, 0, -1);
        }
        // how fast it falls going out from its middle
        final double falls = PROUD * Math.PI / (2 * reach) * Math.sin(Math.PI * from / reach);
        return new Vec3(falls * aside / from, falls * over / from, -1).unit();
    }

    /** The plate, flat, with a point at the middle of each of the pictures' points, each facing as the relief does. */
    private Mesh faced() {
        final Forming forming = new Forming(new Vec3(0, WIDE / 2, 1));
        final int rows = POINTS + 2;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < rows; column++) {
                final double x = placed(column) - WIDE / 2;
                final double y = placed(row);
                forming.point(new Vec3(x, y, 0), way(Math.clamp(x, -WIDE / 2 + 1e-6, WIDE / 2 - 1e-6),
                        Math.clamp(y, 1e-6, WIDE - 1e-6)));
            }
        }
        for (int row = 0; row < rows - 1; row++) {
            for (int column = 0; column < rows - 1; column++) {
                final int corner = row * rows + column;
                forming.triangle(corner, corner + 1, corner + rows);
                forming.triangle(corner + 1, corner + rows + 1, corner + rows);
            }
        }
        return forming.formed();
    }

    /** How far along the plate mesh point {@code which} is: its edges, and the middle of each picture point. */
    private double placed(final int which) {
        return Math.clamp((which - 0.5) / POINTS, 0, 1) * WIDE;
    }

    private void kept(final Picture picture, final String name) throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        ImageIO.write(picture.image(), "png", folder.resolve(name).toFile());
    }

    /**
     * How far apart two pictures of a plate are, the sky left out: of how many pixels, the most any is apart, how many
     * are by more than two and by more than {@link #CLOSE}, and the mean.
     */
    private record Apart(int looked, int most, int overTwo, int overClose, double mean) {

        /** {@code one} against {@code other} under {@code sky}; {@code within}, only what is two pixels from it. */
        private Apart(final Picture one, final Picture other, final Vec3 sky, final boolean within) {
            this(new Counting(one, other, sky, within).counted());
        }

        private Apart(final double[] counted) {
            this((int) counted[0], (int) counted[1], (int) counted[2], (int) counted[3], counted[4] / counted[0]);
        }

        private String said() {
            return String.format(Locale.ROOT, "%d of 255 at the most, %.3f on the mean; of %d pixels %d"
                    + " over 2, %d over %d", most, mean, looked, overTwo, overClose, CLOSE);
        }
    }

    private record Counting(Picture one, Picture other, Vec3 sky, boolean within) {

        private double[] counted() {
            final double[] all = new double[5];
            for (int y = 2; y < one.height() - 2; y++) {
                for (int x = 2; x < one.width() - 2; x++) {
                    if (counts(x, y)) {
                        int most = 0;
                        for (int part = 0; part < 3; part++) {
                            most = Math.max(most, Math.abs(one.part(x, y, part) - other.part(x, y, part)));
                        }
                        all[0]++;
                        all[1] = Math.max(all[1], most);
                        all[2] += most > 2 ? 1 : 0;
                        all[3] += most > CLOSE ? 1 : 0;
                        all[4] += most;
                    }
                }
            }
            return all;
        }

        private boolean counts(final int x, final int y) {
            final int round = within ? 2 : 0;
            for (int down = -round; down <= round; down++) {
                for (int across = -round; across <= round; across++) {
                    if (empty(one, x + across, y + down) || empty(other, x + across, y + down)) {
                        return false;
                    }
                }
            }
            return true;
        }

        private boolean empty(final Picture picture, final int x, final int y) {
            return picture.part(x, y, 0) == Math.round(sky.x() * 255) && picture.part(x, y, 1) == Math.round(sky.y()
                    * 255) && picture.part(x, y, 2) == Math.round(sky.z() * 255);
        }
    }
}
