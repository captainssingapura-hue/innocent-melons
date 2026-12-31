package com.example.fxsuite.vulkan.bench.card;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Bending;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.form.Follows;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.render.Bender;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A mesh that bends, on the card: a red box a metre each way on grey ground, its lower points following one bone and
 * its upper points another. Posed with both bones moved, the box is drawn where they took it and its shadow lies
 * where it now stands, by the sun's picture and by rays alike, and the ground it stood over is in the sun again.
 * Posed with only its upper bone moved, its top is where that bone took it and its foot where it was. A form sent
 * once does not bend. The validation layer has nothing to say of any of it. The pictures are kept in
 * {@code target/card}.
 */
class BendingOnTheCardTest {

    private static final int WIDTH = 320;
    private static final int HEIGHT = 240;
    private static final int PIXELS = 1024;

    private final Daylight day = new Daylight();
    private final Surface grey = new Surface(new Colour("#b0b0b0"), List.of(), new Colour(0, 0, 0), 1);
    private final Surface red = new Surface(new Colour("#c02818"), List.of(), new Colour(0, 0, 0), 1);
    private final Camera camera = new Orbit(new Vec3(-30, 0, 0), 200, 55, 700).camera(48, 10);
    private final Beam beam = new Beam(new Vec3(0, 0, 0), day.light().sunTowards(), 900, 900);
    private final Mesh box = new Cuboid(1, 1, 1).formed();
    /** The box stands on the ground, a metre each way. */
    private final Mat4 stands = new Mat4(new Vec3(0, 50, 0)).times(new Sized(100, 100, 100).matrix());
    /** How far, in the box's own measure, both bones are moved; and where its shadow then lies, and lay. */
    private final Vec3 moved = new Vec3(-1.2, 0, -0.6);
    private final Vec3 shadedThen = new Vec3(-50, 0, -20);
    private final Vec3 shadedFirst = new Vec3(70, 0, 40);
    private final Vec3 sunny = new Vec3(120, 0, -60);

    /** The box bound: what is over its middle to the second bone, the rest to the first. */
    private Bending bound(final Laid laid) {
        final List<Follows> follows = new ArrayList<>();
        for (final Vec3 point : box.points()) {
            follows.add(new Follows(point.y() > 0 ? 1 : 0));
        }
        return new Bending(laid.point(), box, follows);
    }

    @Test
    void posedItIsDrawnWhereItsBonesTookItAndItsShadowLiesWhereItNowStandsByEitherWay() throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            final Laid laid = new Laid().asking(card.rays());
            try (Shaded shadows = new Shaded(card, laid, PIXELS);
                 Looked ground = new Looked(card, new Look(laid, grey));
                 Looked paint = new Looked(card, new Look(laid, red));
                 Shaped level = new Shaped(card, laid, box);
                 Shaped bends = new Shaped(card, bound(laid))) {
                final Framed framed = new Framed(laid, camera, day.light());
                final Consumer<Pass> standing = pass -> paint.drawn(pass, bends, stands, camera, 1);
                final Consumer<Pass> all = pass -> {
                    ground.drawn(pass, level, new Mat4(new Vec3(0, -50, 0))
                            .times(new Sized(4000, 100, 4000).matrix()), camera, 1);
                    standing.accept(pass);
                };
                for (final Shadowing by : Shadowing.values()) {
                    bends.bent(List.of(new Mat4(), new Mat4()));
                    shadows.drawn(canvas, day.sky(), framed, by, beam, standing, all);
                    final Picture first = new Picture(canvas.width(), canvas.pixels());
                    bends.bent(List.of(new Mat4(moved), new Mat4(moved)));
                    shadows.drawn(canvas, day.sky(), framed, by, beam, standing, all);
                    final Picture then = new Picture(canvas.width(), canvas.pixels());
                    ImageIO.write(first.image(), "png", folder.resolve("bending-at-rest-by-" + by + ".png").toFile());
                    ImageIO.write(then.image(), "png", folder.resolve("bending-moved-by-" + by + ".png").toFile());
                    assertTrue(bright(first, shadedFirst) < bright(first, sunny) - 150, by + ", at rest its shadow");
                    assertTrue(reddish(first, new Vec3(0, 100, 0)), by + ", at rest its top where it was bound");
                    assertTrue(reddish(then, new Vec3(-120, 100, -60)), by + ", posed its top where it was taken");
                    assertTrue(bright(then, shadedThen) < bright(then, sunny) - 150,
                            by + ", posed its shadow where it now stands: " + bright(then, shadedThen));
                    assertEquals(bright(then, sunny), bright(then, shadedFirst), 6,
                            by + ", posed the ground it shaded is in the sun again");
                }
                assertThrows(IllegalStateException.class, () -> level.bent(List.of(new Mat4())),
                        "a form sent once does not bend");
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void posedWithOnlyItsUpperBoneMovedItsTopIsWhereThatBoneTookItAndItsFootWhereItWas() throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            final Laid laid = new Laid().asking(card.rays());
            try (Shaded shadows = new Shaded(card, laid, PIXELS);
                 Looked paint = new Looked(card, new Look(laid, red));
                 Shaped bends = new Shaped(card, bound(laid))) {
                final Framed framed = new Framed(laid, camera, day.light());
                final Consumer<Pass> standing = pass -> paint.drawn(pass, bends, stands, camera, 1);
                bends.bent(List.of(new Mat4(), new Mat4(new Vec3(-1.5, 0, 0))));
                shadows.drawn(canvas, day.sky(), framed, Shadowing.PICTURE, beam, standing, standing);
                final Picture leant = new Picture(canvas.width(), canvas.pixels());
                ImageIO.write(leant.image(), "png", folder.resolve("bending-leant.png").toFile());
                assertTrue(reddish(leant, new Vec3(-150, 100, 0)), "its top, a metre and a half aside");
                assertTrue(reddish(leant, new Vec3(-75, 50, 51)), "its side, leaning between the two");
                assertTrue(!reddish(leant, new Vec3(40, 100, 0)), "nothing of it where its top was");
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void bentByTheCardItIsThePictureThatBendingItInJavaGivesShadowAndAll() {
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            final Laid laid = new Laid().asking(card.rays());
            try (Shaded shadows = new Shaded(card, laid, PIXELS);
                 Looked ground = new Looked(card, new Look(laid, grey));
                 Looked paint = new Looked(card, new Look(laid, red));
                 Shaped level = new Shaped(card, laid, box);
                 Bender bender = new Bender(card, laid.point());
                 Shaped inJava = new Shaped(card, bound(laid));
                 Shaped onTheCard = new Shaped(card, bound(laid), bender);
                 Shaped another = new Shaped(card, bound(laid), bender)) {
                final Framed framed = new Framed(laid, camera, day.light());
                final List<Mat4> pose = List.of(new Mat4(new Vec3(0.3, 0, 0.2)), new Mat4(new Vec3(-1.5, 0, 0.4)));
                final List<Mat4> aside = List.of(new Mat4(new Vec3(2.5, 0, 0)), new Mat4(new Vec3(2.5, 0.4, 0)));
                inJava.bent(pose);
                // two at once, each told its own pose: the second stands elsewhere and is not in this picture's way
                bender.bent(List.of(onTheCard, another), List.of(pose, aside));
                for (final Shadowing by : Shadowing.values()) {
                    final int[] java = seen(canvas, shadows, framed, by, ground, paint, level, inJava);
                    final int[] carded = seen(canvas, shadows, framed, by, ground, paint, level, onTheCard);
                    int differing = 0;
                    for (int pixel = 0; pixel < java.length; pixel++) {
                        differing += java[pixel] == carded[pixel] ? 0 : 1;
                    }
                    assertTrue(differing <= 4, by + ": " + differing + " pixels differ from Java's bending");
                }
                assertThrows(IllegalStateException.class, () -> onTheCard.bent(pose),
                        "a form the card bends is not bent in Java");
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    private int[] seen(final Canvas canvas, final Shaded shadows, final Framed framed, final Shadowing by,
                       final Looked ground, final Looked paint, final Shaped level, final Shaped bends) {
        final Consumer<Pass> standing = pass -> paint.drawn(pass, bends, stands, camera, 1);
        shadows.drawn(canvas, day.sky(), framed, by, beam, standing, pass -> {
            ground.drawn(pass, level, new Mat4(new Vec3(0, -50, 0)).times(new Sized(4000, 100, 4000).matrix()),
                    camera, 1);
            standing.accept(pass);
        });
        return canvas.pixels();
    }

    /** How bright the picture is where {@code point} of the world falls in it: its red, green and blue together. */
    private int bright(final Picture picture, final Vec3 point) {
        return part(picture, point, 0) + part(picture, point, 1) + part(picture, point, 2);
    }

    /** Whether the picture shows the box's paint where {@code point} of the world falls in it. */
    private boolean reddish(final Picture picture, final Vec3 point) {
        return part(picture, point, 0) > 2 * part(picture, point, 2) + 20;
    }

    private int part(final Picture picture, final Vec3 point, final int which) {
        final Vec3 shown = camera.seen((double) WIDTH / HEIGHT).clip(camera.from(point)).shown();
        final int x = (int) ((shown.x() + 1) / 2 * WIDTH);
        final int y = (int) ((shown.y() + 1) / 2 * HEIGHT);
        return picture.part(x, y, which);
    }
}
