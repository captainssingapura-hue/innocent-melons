package melons.innocent.grounds.winter;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.bench.Viewing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.grounds.real.Cut;
import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Valley;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.towers.core.Tower;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * The valley's woods in winter, or a cut of its hillside's, pictured and timed from where it is asked: {@code
 * -Dwinter.eyes=} each a name, metres across, along and over the land, and degrees round and up, commas between and
 * semicolons after. It says figures and holds nothing, so it is run only with {@code -Dbench.measure=true}.
 */
class WinterMeasuredOnTheCardTest {

    private final int wide = Integer.getInteger("winter.wide", 3_840);
    private final int high = Integer.getInteger("winter.high", 2_080);

    @Test
    void theWoodsFromWhereItIsAsked() throws IOException {
        Assumptions.assumeTrue(Boolean.getBoolean("bench.measure"), "run with -Dbench.measure=true");
        final String[] cut = System.getProperty("winter.cut", "").split(",");
        final RealLand real = cut.length < 3 ? new RealLand(new Valley().place(), List.of(), 5) : new Cut(new Valley()
                .place(), "a hillside", Double.parseDouble(cut[0]), Double.parseDouble(cut[1]),
                        Double.parseDouble(cut[2]),
                Double.parseDouble(cut[2])).land(5);
        final Base base = new Mapped(real).base("the valley", List.of(new Tower()), List.of(), "0,0,0,10");
        final Asked asked = new Asked(1, true, new Asked.Sun(Double.parseDouble(System.getProperty("winter.sun", "48")),
                Double.parseDouble(System.getProperty("winter.round", "232"))));
        asked.brightness(new Asked.Brightness(true, !Boolean.getBoolean("winter.plain"), Double.parseDouble(
                System.getProperty("winter.stops", "0")), 0.02));
        asked.night(Boolean.getBoolean("winter.night"));
        final long began = System.nanoTime();
        try (Card card = new Card(); Canvas canvas = card.canvas(wide, high)) {
            final Laid laid = new Laid().asking(card.rays());
            try (Viewing viewing = new Viewing(card, laid, asked);
                 Place place = new BaseWalk(base, new Winter.Asked(real.relief(),
                         real.heights().base()).besides()).opened()
                         .place(card, laid)) {
                System.out.printf(Locale.ENGLISH, "WINTER made in %.1f s, %.0f MB%n", (System.nanoTime() - began) /
                        1e9, card
                        .memory().carded());
                for (final String eye : System.getProperty("winter.eyes").split(";")) {
                    seen(card, canvas, viewing, place, real, eye.split(","));
                }
                System.out.println("WINTER " + place.said().lines().filter(line -> line.contains("bare")).toList() +
                        " heard "
                        + card.heard());
            }
        }
    }

    private void seen(final Card card, final Canvas canvas, final Viewing viewing, final Place place, final RealLand
            real,
                      final String[] eye) throws IOException {
        final double across = 100 * Double.parseDouble(eye[1]);
        final double along = 100 * Double.parseDouble(eye[2]);
        final double turned = Math.toRadians(Double.parseDouble(eye[4]));
        final double tilted = Math.toRadians(Double.parseDouble(eye[5]));
        final Vec3 ahead = new Vec3(Math.sin(turned) * Math.cos(tilted), Math.sin(tilted), Math.cos(turned) * Math.cos(
                tilted));
        final Vec3 right = new Vec3(Math.cos(turned), 0, -Math.sin(turned));
        final Camera camera = new Camera(new Vec3(across, (eye[3].startsWith("=") ? 0 : real.relief().high(across,
                along))
                + 100 * Double.parseDouble(eye[3].replace("=", "")), along), right, ahead.cross(right), ahead,
                        eye.length > 6
                        ? Double.parseDouble(eye[6]) : 48, 10);
        viewing.settled(place, camera);
        if (Boolean.getBoolean("winter.timed")) {
            final Viewing.Took took = viewing.timed(card, canvas, place, camera);
            System.out.printf(Locale.ENGLISH, "WINTER %s: %s; %.0f MB%n", eye[0], took.said(), card.memory().carded());
        }
        viewing.frame(canvas, place, camera);
        final Path to = Path.of(System.getProperty("winter.stills"), eye[0] + ".png");
        Files.createDirectories(to.getParent());
        ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png", to.toFile());
    }
}
