package com.example.fxsuite.vulkan.bench.card;

import com.example.fxsuite.vulkan.bake.Bake;
import com.example.fxsuite.vulkan.bake.BakeShelf;
import com.example.fxsuite.vulkan.bake.Baker;
import com.example.fxsuite.vulkan.bake.Order;
import com.example.fxsuite.vulkan.bake.Stood;
import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Print;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.form.Panel;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Baked;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Scatter;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Share;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Term;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.term.Toward;
import com.example.fxsuite.vulkan.term.Upon;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Plane;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import com.example.fxsuite.vulkan.worked.Worked;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Bakes taken on the card and worn. A plate of round bumps, truly there and in squares of two colours, is baked
 * straight on: the same bytes however often it is baked; worn by a flat sheet it is lit as the bumps are where it is
 * looked at from where it was baked, by the card and by Java, whichever way the plate is turned and tilted, and less
 * and less so the further aside it is looked at from, which is said and not held. Told how shaded it is besides, it is
 * darker than the bumps themselves are drawn, since what is truly there is drawn as if all of it saw all the sky. A
 * plain colour comes back as it went. A groove is darker at its foot than on its shoulders, and a flat plate sees all
 * the sky.
 */
@Tag("slow")
class BakedOnTheCardTest {

    private static final int SIZE = 720;
    private static final int POINTS = 512;
    /** The plate, a metre each way, its bumps across it, and how far one stands out, in centimetres. */
    private static final double WIDE = 100;
    private static final int BUMPS = 6;
    private static final double PROUD = 3;
    private static final int FINE = 300;
    private static final List<Fact> ALL = List.of(Fact.COLOUR, Fact.FACING, Fact.RELIEF, Fact.HORIZON);

    private final Seen seen = new Seen();
    private final Daylight day = new Daylight();
    private final Light light = day.light().sunAt(35, 240);
    private final int sky = eight(day.sky().x()) << 16 | eight(day.sky().y()) << 8 | eight(day.sky().z());
    private final Colour none = new Colour(0, 0, 0);
    private final Plane front = new Plane(new Vec3(0, 0, 0), new Vec3(1, 0, 0), new Vec3(0, 1, 0), WIDE, WIDE,
            PROUD + 0.5, 0.5);
    private final Surface squared = new Surface(new Colour(0.62, 0.48, 0.33), List.of(new Term("squares",
            new Colour(0.3, 0.42, 0.5), new Scatter(seen.at().across().over(9).floored(), seen.at().up().over(9)
            .floored(), 77, 9).settling(seen.covers()), 9)), none, 1);
    /** What wears a bake, and what wears how shaded it is besides. */
    private final Surface worn = worn(false);
    private final Surface shaded = worn(true);
    @TempDir
    private Path kept;

    /** What wears a bake: its colour and facing, and its shade, read where the sheet says it is in its pictures. */
    private Surface worn(final boolean shade) {
        final Point at = seen.at();
        final Baked baked = new Baked(ALL, at.across(), at.up());
        final Surface faced = new Surface(baked.colour(), List.of(), none, 1).facing(new Upon().facing(baked
                .facing()));
        return shade ? faced.shaded(baked.share(Share.SHADE)) : faced;
    }

    private Order order(final String described, final Plane view, final int size) {
        return new Order(described, view, size, ALL, 60, false);
    }

    private List<Stood> bumps() {
        return List.of(new Stood(squared, new Vec3(1, 1, 1), relief(), new Mat4(), true));
    }

    @Test
    void aBakeIsTheSameBytesTakenTwiceAndAgainWithNothingKeptAndAStaleOrBrokenOneIsNeverTaken() throws IOException {
        try (Card card = new Card()) {
            final Order order = order("bumps", front, POINTS);
            final Baker baker = new Baker(card, new BakeShelf(kept));
            final Bake first = baker.baked(order, this::bumps);
            final Bake again = baker.baked(order, () -> {
                throw new AssertionError("it is kept, and what it is of is not asked for");
            });
            assertEquals(1, baker.made());
            same(first, again);
            final Path one = files().getFirst();
            final byte[] bytes = Files.readAllBytes(one);
            Files.delete(one);
            same(first, baker.baked(order, this::bumps));
            assertEquals(2, baker.made(), "nothing was kept, and it was baked again");
            assertArrayEquals(bytes, Files.readAllBytes(files().getFirst()), "to the same file");
            bytes[bytes.length / 2] ^= 1;
            Files.write(one, bytes);
            same(first, baker.baked(order, this::bumps));
            assertEquals(3, baker.made(), "one that is not whole is baked again");
            baker.baked(order("bumps, otherwise", front, POINTS), this::bumps);
            baker.baked(order("bumps", new Plane(front.middle(), front.across(), front.up(), WIDE, WIDE, PROUD + 1,
                    0.5), POINTS), this::bumps);
            assertEquals(5, baker.made(), "what is described or seen otherwise is another");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    private List<Path> files() throws IOException {
        try (Stream<Path> all = Files.list(kept)) {
            return all.toList();
        }
    }

    private void same(final Bake one, final Bake other) {
        for (final Fact fact : ALL) {
            assertArrayEquals(one.picture(fact), other.picture(fact), fact.name());
        }
        assertEquals(one.mean(), other.mean());
    }

    /** Everything a relief and the sheet that wears it are drawn with. */
    private record Drawing(Canvas canvas, Shaded shadows, Laid laid, Looked real, Looked baked, Shaped relief,
                           Shaped sheet, Print print) {

        private Picture drawn(final boolean wearing, final Mat4 stands, final Camera camera, final Light light,
                              final Vec3 sky, final boolean shadowed) {
            final Looked look = wearing ? baked : real;
            final Shaped form = wearing ? sheet : relief;
            final Framed framed = new Framed(laid, camera, light, false);
            if (shadowed) {
                shadows.drawn(canvas, sky, framed, Shadowing.RAYS, new Beam(new Vec3(0, 0, 0), light.sunTowards(), 400,
                        400), pass -> drawn(pass, look, form, stands, camera),
                        pass -> drawn(pass, look, form, stands, camera));
            } else {
                canvas.drawn(sky, framed.filling(1), pass -> drawn(pass, look, form, stands, camera));
            }
            return new Picture(SIZE, canvas.pixels());
        }

        private void drawn(final Pass pass, final Looked look, final Shaped form, final Mat4 stands,
                           final Camera camera) {
            look.drawn(pass, form, stands, camera, 1, new Vec3(1, 1, 1), print.place());
        }
    }

    @Test
    void aFlatSheetWearingItIsLitAsTheBumpsAreFromWhereItWasBakedAndLessSoTheFurtherAside() throws IOException {
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE)) {
            final long began = System.nanoTime();
            final Bake bake = new Baker(card, new BakeShelf(kept)).baked(order("bumps", front, POINTS), this::bumps);
            final Mesh flat = front.sheet(front.high(bake.mean()));
            System.out.printf("BAKED bumps: %.2f cm out on the mean; baked in %.0f ms%n", front.high(bake.mean()),
                    (System.nanoTime() - began) / 1e6);
            final Laid laid = new Laid().asking(card.rays()).picturing(true);
            try (Print print = card.print(bake.worn()); Shaded shadows = new Shaded(card, laid, 256);
                 Looked real = new Looked(card, new Look(laid, squared)); Looked look = new Looked(card,
                    new Look(laid, worn)); Looked dark = new Looked(card, new Look(laid, shaded));
                 Shaped relief = new Shaped(card, laid, relief()); Shaped sheet = new Shaped(card, laid, flat)) {
                final Drawing drawing = new Drawing(canvas, shadows, laid, real, look, relief, sheet, print);
                final Picture shade = new Drawing(canvas, shadows, laid, real, dark, relief, sheet, print).drawn(true,
                        new Mat4(), before(front, 0), light, day.sky(), false);
                kept(shade, "bumps-0-baked-and-shaded.png");
                final Picture bare = drawing.drawn(false, new Mat4(), before(front, 0), light, day.sky(), false);
                System.out.println("BAKED bumps from 0 degrees aside, no shadows, told how shaded besides: "
                        + new Apart(shade, bare, sky).said());
                for (final int aside : List.of(0, 30, 45, 60)) {
                    final Camera camera = before(front, aside);
                    for (final boolean shadowed : card.rays() ? List.of(false, true) : List.of(false)) {
                        final Picture there = drawing.drawn(false, new Mat4(), camera, light, day.sky(), shadowed);
                        final Picture taken = drawing.drawn(true, new Mat4(), camera, light, day.sky(), shadowed);
                        final String name = "bumps-" + aside + (shadowed ? "-shadowed" : "");
                        kept(there, name + "-real.png");
                        kept(taken, name + "-baked.png");
                        final Apart apart = new Apart(taken, there, sky);
                        System.out.println("BAKED bumps from " + aside + " degrees aside, " + (shadowed
                                ? "shadows by rays" : "no shadows") + ": " + apart.said());
                        if (aside == 0 && !shadowed) {
                            assertTrue(apart.looked() > 100_000 && apart.mean() < 3, apart.said());
                        }
                    }
                }
                java(bake, flat);
                if (card.rays()) {
                    shadowed(drawing, new Look(laid, sunned()), card);
                }
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** By a sun so low that the bumps keep it from one another, which a sheet knows only of its bake's horizon. */
    private void shadowed(final Drawing with, final Look look, final Card card) throws IOException {
        final Light low = day.light().sunAt(8, 262);
        final Camera camera = before(front, 0);
        final Picture there = with.drawn(false, new Mat4(), camera, low, day.sky(), true);
        final Apart without = new Apart(with.drawn(true, new Mat4(), camera, low, day.sky(), true), there, sky);
        try (Looked heeding = new Looked(card, look)) {
            final Picture taken = new Drawing(with.canvas(), with.shadows(), with.laid(), with.real(), heeding, with
                    .relief(), with.sheet(), with.print()).drawn(true, new Mat4(), camera, low, day.sky(), true);
            kept(there, "bumps-low-sun-real.png");
            kept(taken, "bumps-low-sun-baked.png");
            final Apart heeded = new Apart(taken, there, sky);
            System.out.println("BAKED bumps by a sun ten degrees off their plate, shadows by rays: " + without.said()
                    + "; with their horizon heeded: " + heeded.said());
            assertTrue(Math.abs(heeded.brighter()) < Math.abs(without.brighter()), "nearer for heeding it");
        }
    }

    /** What wears a bake and heeds its horizon. */
    private Surface sunned() {
        final Point at = seen.at();
        final Baked baked = new Baked(ALL, at.across(), at.up());
        final Upon upon = new Upon();
        return new Surface(baked.colour(), List.of(), none, 1).facing(upon.facing(baked.facing())).shaded(new Real(1),
                baked.sunned(upon));
    }

    /** The same straight on, both worked out by Java. */
    private void java(final Bake bake, final Mesh flat) throws IOException {
        final Camera camera = before(front, 0);
        final Laid laid = new Laid().picturing(true);
        final Picture there = new Worked(new Look(laid, squared), relief(), new Vec3(0, 0, 0), camera, light,
                day.sky(), 1).picture(SIZE, SIZE);
        final Picture taken = new Worked(new Look(laid, worn), flat, new Vec3(0, 0, 0), camera, light, day.sky(), 1)
                .wearing(bake.worn()).picture(SIZE, SIZE);
        kept(there, "bumps-by-java-real.png");
        kept(taken, "bumps-by-java-baked.png");
        final Apart apart = new Apart(taken, there, sky);
        System.out.println("BAKED bumps straight on, both by Java, no shadows: " + apart.said());
        assertTrue(apart.mean() < 3, apart.said());
    }

    @Test
    void aBakeIsWornAlikeHoweverThePlateIsTurnedAndTilted() throws IOException {
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE)) {
            final Bake bake = new Baker(card, new BakeShelf(kept)).baked(order("bumps", front, POINTS), this::bumps);
            final Laid laid = new Laid().asking(card.rays()).picturing(true);
            try (Print print = card.print(bake.worn()); Shaded shadows = new Shaded(card, laid, 256);
                 Looked real = new Looked(card, new Look(laid, squared)); Looked look = new Looked(card,
                    new Look(laid, worn)); Shaped relief = new Shaped(card, laid, relief()); Shaped sheet = new Shaped(
                            card, laid, front.sheet(front.high(bake.mean())))) {
                final Drawing drawing = new Drawing(canvas, shadows, laid, real, look, relief, sheet, print);
                final Light high = day.light().sunAt(60, 200);
                for (final int round : List.of(0, 90, 180, 270)) {
                    // leant back till it is a slope of 28 degrees, and then turned about the upright
                    final Mat4 stands = new Turned(new Vec3(0, 1, 0), round).matrix().times(new Turned(
                            new Vec3(1, 0, 0), 90 - 28).matrix());
                    final Plane there = new Plane(new Vec3(0, 0, 0), stands.clip(front.across()).shown(), stands.clip(
                            front.up()).shown(), WIDE, WIDE, 1, 1);
                    assertEquals(Math.cos(Math.toRadians(28)), there.out().y(), 1e-9, "a slope of 28 degrees");
                    final Camera camera = before(there, 0);
                    final Picture bumps = drawing.drawn(false, stands, camera, high, day.sky(), false);
                    final Picture taken = drawing.drawn(true, stands, camera, high, day.sky(), false);
                    kept(bumps, "bumps-sloped-" + round + "-real.png");
                    kept(taken, "bumps-sloped-" + round + "-baked.png");
                    final Apart apart = new Apart(taken, bumps, sky);
                    System.out.println("BAKED bumps on a slope turned " + round + " degrees: " + apart.said());
                    assertTrue(apart.looked() > 100_000 && apart.mean() < 3, apart.said());
                }
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** Half as many points up as across, of the same bumps: as if each two of the square ones had been evened. */
    @Test
    void aBakeMayHaveFewerPointsOneWayThanTheOtherAndIsTheSameThingSeen() throws IOException {
        try (Card card = new Card()) {
            final Baker baker = new Baker(card, new BakeShelf(kept));
            final Bake square = baker.baked(order("bumps", front, 128), this::bumps);
            final Order wide = new Order("bumps", front, 128, 64, ALL, 60, false);
            final Bake oblong = baker.baked(wide, this::bumps);
            assertEquals(2, baker.made());
            assertEquals(List.of(128, 64), List.of(oblong.width(), oblong.height()));
            assertEquals(square.mean(), oblong.mean(), 0.01);
            for (final Fact fact : List.of(Fact.COLOUR, Fact.RELIEF)) {
                double apart = 0;
                for (int point = 0; point < 128 * 64; point++) {
                    final int above = point / 128 * 2 * 128 + point % 128;
                    for (int part = 0; part < 24; part += 8) {
                        apart += Math.abs((oblong.picture(fact)[point] >> part & 0xff) - ((square.picture(fact)[above]
                                >> part & 0xff) + (square.picture(fact)[above + 128] >> part & 0xff)) / 2.0);
                    }
                }
                assertTrue(apart / (128 * 64 * 3) < 1.5, fact + ": " + apart / (128 * 64 * 3));
            }
            final Bake again = baker.kept(wide).orElseThrow();
            for (final Fact fact : ALL) {
                assertArrayEquals(oblong.picture(fact), again.picture(fact), "kept as it was made");
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void aPlainColourBakedAndWornIsLitAsThePlateItWasTakenOfWhetherBrightnessIsTrueOrNot() throws IOException {
        final Surface plain = new Surface(new Colour("#5c6b78"), List.of(), none, 1);
        final Mesh plate = new Panel(WIDE, WIDE, WIDE).formed();
        final Mat4 stands = new Mat4(new Vec3(0, -WIDE / 2, 0));
        try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE); Developing developing
                = new Developing(card)) {
            final Bake bake = new Baker(card, new BakeShelf(kept)).baked(order("a plate", front, 64), () -> List.of(
                    new Stood(plain, new Vec3(1, 1, 1), plate, stands, true)));
            for (int point = 0; point < 64 * 64; point++) {
                assertEquals(0xff5c6b78, bake.picture(Fact.COLOUR)[point]);
                final int out = bake.picture(Fact.FACING)[point];
                assertTrue(Math.abs((out >> 16 & 0xff) - 127.5) < 1 && Math.abs((out >> 8 & 0xff) - 127.5) < 1
                        && (out & 0xff) == 0xff, "straight out of the plane, as nearly as eight bits say it");
                assertEquals(1, Share.SHADE.of(bake.picture(Fact.RELIEF)[point]), "a flat plate sees all the sky");
                assertEquals(1, Share.COVER.of(bake.picture(Fact.RELIEF)[point]));
            }
            assertEquals(0, front.high(bake.mean()), 0.02);
            final Laid laid = new Laid().asking(card.rays()).picturing(true);
            try (Print print = card.print(bake.worn()); Shaded shadows = new Shaded(card, laid, 256);
                 Looked real = new Looked(card, new Look(laid, plain)); Looked look = new Looked(card,
                    new Look(laid, worn)); Shaped flat = new Shaped(card, laid, plate); Shaped sheet = new Shaped(card,
                            laid, front.sheet(0))) {
                final Camera camera = before(front, 20);
                for (final boolean truly : List.of(false, true)) {
                    final Daylight time = truly ? new com.example.fxsuite.vulkan.worked.Truly().set(35, 240, false)
                            : new Daylight(light, day.sky());
                    developing.told(canvas, new Asked.Brightness(true, truly, 0, 0), time.light());
                    final Framed framed = new Framed(laid, camera, time.light(), false).brightened(truly);
                    canvas.drawn(time.sky(), framed.filling(1), pass -> real.drawn(pass, flat, stands, camera, 1));
                    final Picture there = new Picture(SIZE, canvas.pixels());
                    canvas.drawn(time.sky(), framed.filling(1), pass -> look.drawn(pass, sheet, new Mat4(), camera,
                            1, new Vec3(1, 1, 1), print.place()));
                    final Picture taken = new Picture(SIZE, canvas.pixels());
                    kept(there, "plain-" + (truly ? "true" : "as-it-was") + "-real.png");
                    kept(taken, "plain-" + (truly ? "true" : "as-it-was") + "-baked.png");
                    final Apart apart = new Apart(taken, there, there.at(0, 0) & 0xffffff);
                    System.out.println("BAKED a plain colour, brightness " + (truly ? "true" : "as it was") + ": "
                            + apart.said());
                    assertTrue(apart.looked() > 100_000 && apart.most() <= 2, apart.said());
                }
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void aGrooveIsDarkerAtItsFootThanOnItsShouldersAndSeesLessOfTheSkyTheDeeperItIs() throws IOException {
        try (Card card = new Card()) {
            final Plane view = new Plane(new Vec3(0, 0, 0), new Vec3(1, 0, 0), new Vec3(0, 1, 0), WIDE, WIDE, 1, 11);
            final Bake bake = new Baker(card, new BakeShelf(kept)).baked(order("a groove", view, 256), () -> List.of(
                    new Stood(squared, new Vec3(1, 1, 1), groove(), new Mat4(), true)));
            final int[] relief = bake.picture(Fact.RELIEF);
            final int[] shown = new int[relief.length];
            for (int point = 0; point < shown.length; point++) {
                shown[point] = 0xff000000 | (int) (Share.SHADE.of(relief[point]) * 255) * 0x10101;
            }
            kept(new Picture(256, shown), "groove-shade.png");
            final int middle = 128 * 256;
            final double foot = Share.SHADE.of(relief[middle + 128]);
            final double wall = Share.SHADE.of(relief[middle + 128 - 13]);
            final double shoulder = Share.SHADE.of(relief[middle + 20]);
            System.out.printf("BAKED a groove 10 cm deep and 20 wide: its foot sees %.3f of the sky, half way up %.3f,"
                    + " its shoulder %.3f; its foot is %.2f cm down%n", foot, wall, shoulder, view.high(Share.HEIGHT.of(
                            relief[middle + 128])));
            if (card.rays()) {
                // at its foot each side, at 45 degrees, faces the other: that hides just the half of the ways it faces
                assertEquals(0.5, foot, 0.02);
                assertTrue(foot < wall && wall < shoulder, foot + ", " + wall + ", " + shoulder);
                final int[] horizon = bake.picture(Fact.HORIZON);
                assertEquals(0.5, Toward.LEFT.of(horizon[middle + 128]), 0.03, "from the foot, 45 degrees either way");
                assertEquals(0.5, Toward.RIGHT.of(horizon[middle + 128]), 0.03);
                assertEquals(0, Toward.UP.of(horizon[middle + 128]), "and nothing along the groove");
                assertEquals(0, Toward.RIGHT.of(horizon[middle + 20]), "nor from the shoulder");
            }
            assertEquals(1, shoulder);
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** A plate with a groove up its middle, ten centimetres deep, its sides at 45 degrees. */
    private Mesh groove() {
        final Forming forming = new Forming(new Vec3(0, 0, 100));
        final double[][] sides = {{-WIDE, 0}, {-10, 0}, {0, 10}, {10, 0}, {WIDE, 0}};
        for (int side = 0; side < sides.length - 1; side++) {
            final double fall = sides[side + 1][1] - sides[side][1];
            final double run = sides[side + 1][0] - sides[side][0];
            final Vec3 out = new Vec3(fall, 0, -run).unit();
            final int first = forming.point(new Vec3(sides[side][0], -300, sides[side][1]), out);
            forming.point(new Vec3(sides[side][0], 300, sides[side][1]), out);
            forming.point(new Vec3(sides[side + 1][0], -300, sides[side + 1][1]), out);
            forming.point(new Vec3(sides[side + 1][0], 300, sides[side + 1][1]), out);
            forming.faced(first, first + 1, first + 2);
            forming.faced(first + 1, first + 3, first + 2);
        }
        return forming.formed();
    }

    @Test
    void aPictureSeenLowAlongItsSurfaceIsReadFinelyAcrossItWhereTheCardCan() throws IOException {
        final Plane ground = new Plane(new Vec3(0, 0, 0), new Vec3(1, 0, 0), new Vec3(0, 0, 1), 1_600, 1_600, 4, 1);
        final Camera low = new Camera(new Vec3(0, 60, -780), new Vec3(1, 0, 0), new Vec3(0, 1, 0), new Vec3(0, 0, 1),
                30, 1);
        final int[] pictured = new int[1024 * 1024];
        for (int point = 0; point < pictured.length; point++) {
            // paving, a joint every eight points
            pictured[point] = point % 1024 % 8 == 0 || point / 1024 % 32 == 0 ? 0xff303030 : 0xffc8c0b0;
        }
        final Laid laid = new Laid().picturing(true);
        final Point at = seen.at();
        final Surface paved = new Surface(new Baked(List.of(Fact.COLOUR), at.across(), at.up()).colour(), List.of(),
                none, 1);
        final String before = System.getProperty("vulkan.slanted");
        final double[] told = new double[2];
        try {
            for (int way = 0; way < 2; way++) {
                System.setProperty("vulkan.slanted", way == 0 ? "1" : "16");
                try (Card card = new Card(); Canvas canvas = card.canvas(SIZE, SIZE); Print print = card.print(
                        new Layers(1024, List.of(pictured))); Looked look = new Looked(card, new Look(laid, paved));
                     Shaped sheet = new Shaped(card, laid, ground.sheet(0))) {
                    canvas.drawn(day.sky(), new Framed(laid, low, light).filling(1), pass -> look.drawn(pass, sheet,
                            new Mat4(), low, 1, new Vec3(1, 1, 1), print.place()));
                    final Picture picture = new Picture(SIZE, canvas.pixels());
                    kept(picture, "paving-seen-low-" + (way == 0 ? "read-evenly" : "read-along-the-slant") + ".png");
                    told[way] = contrast(picture);
                    assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
                }
            }
        } finally {
            if (before == null) {
                System.clearProperty("vulkan.slanted");
            } else {
                System.setProperty("vulkan.slanted", before);
            }
        }
        System.out.printf("BAKED paving seen low: its joints stand out by %.2f of 255 read evenly, %.2f read along the"
                + " slant%n", told[0], told[1]);
        assertTrue(told[1] >= told[0], "no blurrier for it");
    }

    /** How much neighbouring pixels along the rows a quarter of the way down the paving differ, on the mean. */
    private double contrast(final Picture picture) {
        double sum = 0;
        int many = 0;
        for (int y = SIZE * 45 / 100; y < SIZE * 60 / 100; y++) {
            for (int x = SIZE / 4; x < SIZE * 3 / 4; x++) {
                sum += Math.abs(picture.part(x, y, 0) - picture.part(x + 1, y, 0));
                many++;
            }
        }
        return sum / many;
    }

    @Test
    void whatIsToldItsColourLaterIsInEachColourAsItWouldHaveBeen() {
        // some of it takes no part in the colour told: grey squares, as pale tiles among the rest are
        final Colour told = new Tint().colour();
        final Real across = seen.at().across().over(5).floored();
        final Real over = seen.at().up().over(5).floored();
        final Surface clay = new Surface(told, List.of(new Term("shades", told.scaled(new Real(0.6)),
                new Scatter(across, over, 5, 5).settling(seen.covers()).times(0.7), 5), new Term("pale", new Colour("#a9a69c"), new Scatter(
                        across, over, 6, 5).some(0.3, seen.covers()).times(0.4), 5)), none, 1);
        final Mesh plate = new Panel(WIDE, WIDE, WIDE).formed();
        final Mat4 stands = new Mat4(new Vec3(0, -WIDE / 2, 0));
        try (Card card = new Card()) {
            final Baker baker = new Baker(card, new BakeShelf(kept));
            final Bake later = baker.baked(new Order("clay told later", front, 256, ALL, 60, true), () -> List.of(
                    new Stood(clay, new Vec3(1, 1, 1), plate, stands, true)));
            for (final Vec3 of : List.of(new Vec3(0.36, 0.39, 0.42), new Vec3(0.56, 0.31, 0.23), new Vec3(0.2, 0.21,
                    0.23))) {
                final Bake now = baker.baked(order("clay " + of, front, 256), () -> List.of(new Stood(clay, of, plate,
                        stands, true)));
                int most = 0;
                for (int point = 0; point < 256 * 256; point++) {
                    final int white = later.picture(Fact.COLOUR)[point];
                    final double own = Share.OWN.of(later.picture(Fact.RELIEF)[point]);
                    final double[] by = {of.x(), of.y(), of.z()};
                    for (int part = 0; part < 3; part++) {
                        final int shift = 16 - 8 * part;
                        final double worn = ((white >> shift & 0xff) / 255.0 - own) * by[part] + own;
                        most = Math.max(most, (int) Math.abs(Math.round(worn * 255) - (now.picture(Fact.COLOUR)[point]
                                >> shift & 0xff)));
                    }
                }
                System.out.println("BAKED clay told " + of + " later against baked so: " + most
                        + " of 255 at the most");
                assertTrue(most <= 6, "told later, " + most + " of 255 apart");
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** A camera far off with a long lens, before {@code plane} and {@code aside} degrees round it from straight on. */
    private Camera before(final Plane plane, final double aside) {
        final double round = Math.toRadians(aside);
        final Vec3 ahead = plane.out().times(-Math.cos(round)).plus(plane.across().times(Math.sin(round)));
        final Vec3 right = plane.across().times(Math.cos(round)).plus(plane.out().times(Math.sin(round)));
        return new Camera(plane.middle().minus(ahead.times(4_000)), right, plane.up(), ahead, 1.7, 1);
    }

    /** The bumps, truly there: each a cosine squared of how far a place is from its middle, against the third way. */
    private Mesh relief() {
        final Forming forming = new Forming(new Vec3(0, 0, 50));
        for (int row = 0; row <= FINE; row++) {
            for (int column = 0; column <= FINE; column++) {
                final double x = (column / (double) FINE - 0.5) * WIDE;
                final double y = (row / (double) FINE - 0.5) * WIDE;
                final double each = WIDE / BUMPS;
                final double aside = x + WIDE / 2 - (Math.floor((x + WIDE / 2) / each) + 0.5) * each;
                final double over = y + WIDE / 2 - (Math.floor((y + WIDE / 2) / each) + 0.5) * each;
                final double from = Math.hypot(aside, over);
                final double reach = each / 2;
                final double high = from < reach ? PROUD * Math.pow(Math.cos(Math.PI * from / (2 * reach)), 2) : 0;
                final double falls = from < reach ? PROUD * Math.PI / (2 * reach) * Math.sin(Math.PI * from / reach)
                        : 0;
                forming.point(new Vec3(x, y, -high), from > 0 ? new Vec3(falls * aside / from, falls * over / from, -1)
                        : new Vec3(0, 0, -1));
            }
        }
        for (int row = 0; row < FINE; row++) {
            for (int column = 0; column < FINE; column++) {
                final int corner = row * (FINE + 1) + column;
                forming.faced(corner, corner + 1, corner + FINE + 1);
                forming.faced(corner + 1, corner + FINE + 2, corner + FINE + 1);
            }
        }
        return forming.formed();
    }

    private int eight(final double share) {
        return (int) Math.round(share * 255);
    }

    private void kept(final Picture picture, final String name) throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        ImageIO.write(picture.image(), "png", folder.resolve(name).toFile());
    }
}
