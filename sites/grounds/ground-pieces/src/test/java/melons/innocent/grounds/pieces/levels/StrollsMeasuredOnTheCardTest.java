package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.bake.Difference;
import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.bench.film.Encoder;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.grounds.pieces.Cutting;
import melons.innocent.grounds.pieces.Has;
import melons.innocent.grounds.pieces.Piece;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * What going from one level of land to another costs and shows, for whoever walks across a piece: measured for one
 * setting after another, and filmed. Run only with {@code -Dbench.measure=true}; which settings, by {@code
 * -Dlevels.runs=}, one after another with a semicolon between: {@code hill|floor|edge bare|full off|picture|rays <ratio>
 * <boundary> <start> <width> <eased> <rays> <easing> <speed>}, as far as it is said. {@code -Dlevels.film=<folder>}
 * films each instead, changing at once on the left and sliding on the right.
 */
class StrollsMeasuredOnTheCardTest {

    private static final double RATE = 60;

    @BeforeEach
    void askedFor() {
        Assumptions.assumeTrue(Boolean.getBoolean("bench.measure") && System.getProperty("levels.runs") != null,
                "run with -Dbench.measure=true and -Dlevels.runs=");
    }

    /** One run as it is said, what is not said being as usual. */
    private record Run(String[] said) {

        private String at(final int place, final String otherwise) {
            return said.length > place ? said[place] : otherwise;
        }

        Cutting of() {
            return Cutting.valueOf(at(0, "hill").toUpperCase(Locale.ROOT));
        }

        Piece piece() {
            return new Piece(of(), 500, at(1, "bare").equals("full") ? EnumSet.allOf(Has.class) : Set.of());
        }

        Asked light() {
            final Asked asked = new Asked(1, !at(2, "picture").equals("off"), new Asked.Sun(48, of().facing() + 130));
            asked.brightness(new Asked.Brightness(true, true, 0, 0.02));
            asked.shadowing(at(2, "picture").equals("rays") ? Shadowing.RAYS : Shadowing.PICTURE);
            return asked;
        }

        Setting setting() {
            final Setting setting = new Setting(Integer.parseInt(at(3, "8")), new Boundaries().named(at(4, "circle")),
                    new Band(number(5, "40"), number(6, "60"), !at(7, "eased").equals("even")), Setting.Rays.valueOf(at(
                            8, "drawn").toUpperCase(Locale.ROOT)));
            setting.dials().getLast().set(number(9, "0.5"));
            return setting;
        }

        double number(final int place, final String otherwise) {
            return Double.parseDouble(at(place, otherwise));
        }
    }

    private List<Run> runs() {
        return Arrays.stream(System.getProperty("levels.runs").split(";")).map(one -> new Run(one.trim()
                .split(" +"))).toList();
    }

    private List<Change> changes() {
        return Arrays.stream(System.getProperty("levels.changes", "swap,lit,blend").split(",")).map(name ->
                Arrays.stream(Change.values()).filter(one -> one.title().equals(name)).findFirst()
                        .orElseThrow()).toList();
    }

    @Test
    void eachSettingWalkedAcrossItsPiece() {
        Assumptions.assumeTrue(System.getProperty("levels.film") == null && !Boolean.getBoolean("levels.timed"));
        final double from = Double.parseDouble(System.getProperty("levels.from", "20"));
        final double lasts = Double.parseDouble(System.getProperty("levels.lasts", "20"));
        // standing still and turning so many degrees a second, in place of walking
        final double turning = Double.parseDouble(System.getProperty("levels.turning", "0"));
        for (final Run run : runs()) {
            try (Card card = new Card(); Strolled strolled = new Strolled(card, run.piece(), run.setting(), run.light());
                 Canvas canvas = card.canvas(1_280, 960)) {
                final Stroll stroll = new Stroll(strolled.land(), run.of().facing(), run.number(10, "3.2"));
                System.out.println("LEVELS " + String.join(" ", run.said()));
                for (final Change change : changes()) {
                    System.out.println("LEVELS   " + change.title() + ": " + strolled.strolled(canvas, change,
                            turning > 0 ? at -> turned(stroll.camera(from), turning * (at - from))
                                    : stroll::camera, from, lasts, RATE).said() + shifted(run, strolled, stroll,
                                            change, from, lasts));
                }
            }
        }
    }

    private String shifted(final Run run, final Strolled strolled, final Stroll stroll, final Change change,
                           final double from, final double lasts) {
        if (!run.at(4, "circle").equals("circle") || System.getProperty("levels.turning") != null) {
            return "";
        }
        final Shifted shifted = new Shifted(new Grid(strolled.land()), run.setting());
        double most = 0;
        for (double at = from; at < from + lasts; at += 1 / RATE) {
            most = Math.max(most, shifted.most(stroll.camera(at), stroll.camera(at + 1 / RATE), change
                    == Change.BLENDED));
        }
        return String.format(Locale.ENGLISH, "; a point moves %.3f of a pixel at the most", most);
    }

    @Test
    void whatEachTakesInAGamesWindow() {
        Assumptions.assumeTrue(Boolean.getBoolean("levels.timed"));
        for (final Run run : runs()) {
            for (final Change change : changes()) {
                try (Card card = new Card(); Strolled strolled = new Strolled(card, run.piece(), run.setting(), run
                        .light()); Canvas canvas = card.canvas(3_840, 2_080)) {
                    final double before = card.memory().carded();
                    final long began = System.nanoTime();
                    final Place place = strolled.by(change);
                    final double made = (System.nanoTime() - began) / 1e9;
                    final Camera seen = new Stroll(strolled.land(), run.of().facing(), 3.2).camera(30);
                    System.out.printf(Locale.ENGLISH, "LEVELS %s %s: %s; %.0f MB, made in %.1f s%n", String.join(" ", run
                            .said()), change.title(), strolled.viewing().timed(card, canvas, place, seen).said(), card
                                    .memory().carded() - before, made);
                }
            }
        }
    }

    @Test
    void filmedAtOnceBesideSliding() {
        Assumptions.assumeTrue(System.getProperty("levels.film") != null);
        final boolean apart = Boolean.getBoolean("levels.apart");
        final int wide = 640;
        final int tall = apart ? 480 : 720;
        final double from = Double.parseDouble(System.getProperty("levels.from", "20"));
        final double lasts = Double.parseDouble(System.getProperty("levels.lasts", "16"));
        final double turning = Double.parseDouble(System.getProperty("levels.turning", "0"));
        final List<Change> two = changes();
        for (final Run run : runs()) {
            final Path film = Path.of(System.getProperty("levels.film"), String.join("-", run.said()) + (apart ? "-apart"
                    : "") + (turning > 0 ? "-turning" : "") + ".mp4");
            try (Card card = new Card(); Strolled strolled = new Strolled(card, run.piece(), run.setting(), run.light());
                 Canvas canvas = card.canvas(wide, tall);
                 Encoder encoder = new Encoder(film, 2 * wide, apart ? 2 * tall : tall, RATE, System.getProperty(
                         "bench.film.ffmpeg", "ffmpeg"))) {
                final Stroll stroll = new Stroll(strolled.land(), run.of().facing(), run.number(10, "3.2"));
                for (int frame = 0; frame < lasts * RATE; frame++) {
                    final Camera walked = stroll.camera(turning > 0 ? from : from + frame / RATE);
                    final Camera seen = turning > 0 ? turned(walked, turning * Math.sin(frame / RATE * Math.PI / 4))
                            : walked;
                    final BufferedImage all = new BufferedImage(2 * wide, apart ? 2 * tall : tall,
                            BufferedImage.TYPE_INT_ARGB);
                    final Graphics2D pen = all.createGraphics();
                    pen.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
                    for (int side = 0; side < 2; side++) {
                        final Picture picture = strolled.taken(canvas, two.get(side), seen);
                        pen.drawImage(picture.image(), side * wide, 0, null);
                        if (apart) {
                            pen.drawImage(new Difference(strolled.taken(canvas,
                                    Change.NEVER, seen), picture, strolled.viewing().open(canvas)).shown().image(), side
                                            * wide, tall, null);
                        }
                        pen.setColor(Color.WHITE);
                        pen.drawString(two.get(side).said(), side * wide + 12, 28);
                    }
                    pen.fillRect(wide - 1, 0, 2, all.getHeight());
                    pen.dispose();
                    encoder.frame(all.getRGB(0, 0, all.getWidth(), all.getHeight(), null, 0, all.getWidth()));
                }
            }
            System.out.println("LEVELS filmed " + film);
        }
    }

    /** {@code from}, turned so many degrees to the right where it stands. */
    private Camera turned(final Camera from, final double degrees) {
        final double way = Math.toRadians(degrees);
        final var ahead = from.ahead().times(Math.cos(way)).plus(from.right().times(Math.sin(way)));
        return new Camera(from.eye(), from.up().cross(ahead), from.up(), ahead, from.fieldOfView(), from.near());
    }
}
