package melons.innocent.plants.bench;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Counted;
import com.example.fxsuite.vulkan.device.Spent;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import melons.innocent.plants.tree.Stage;
import melons.innocent.plants.walk.Massed;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * A square block of bare wood as one mass by rule, held to the same block with every twig of every tree: from so far
 * off
 * and so high as it is asked, how far the two pictures are apart, which is lighter, how much of what is behind the wood
 * the twigs hide, and what each takes to draw. The true one is drawn four times as large each way and brought down, so
 * that a twig finer than a pixel counts for what it is. It says figures and holds nothing, so it is run only where
 * asked for, with {@code -Dbench.measure=true}.
 */
class MassedMeasuredOnTheCardTest {

    private static final int WIDE = 1_920;
    private static final int HIGH = 1_080;
    private static final int TIMES = 4;
    private static final int EVENED = 8;
    private static final int TIMED = 30;

    private final Daylight day = new Daylight();
    private final boolean shadowed = Boolean.getBoolean("mass.shadowed");
    private Massed rule;
    private final Path folder = Path.of(System.getProperty("mass.stills", "target/card"));

    /** The part of a picture anything of the wood is in. */
    private record Part(int left, int top, int right, int bottom) {
    }

    @Test
    void theMassBesideEveryTwig() throws IOException {
        Assumptions.assumeTrue(Boolean.getBoolean("bench.measure"), "run with -Dbench.measure=true");
        Files.createDirectories(folder);
        final Kinds kinds = Kinds.valueOf(System.getProperty("mass.kinds", "mixed").toUpperCase(Locale.ROOT));
        rule = new Massed(kinds.grown(), shown(kinds, Joined.EVEN, Optional.empty()).merged(), 25_000, false);
        final OnShow truth = shown(kinds, Joined.APART, Optional.of(Stage.FINE));
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDE, HIGH); Canvas large = card.canvas(TIMES * WIDE,
                TIMES * HIGH); Canvas larger = card.canvas(3_840, 2_080)) {
            final Laid laid = new Laid().asking(card.rays());
            try (PlantsView view = new PlantsView(card, laid, truth)) {
                for (final String up : System.getProperty("mass.up", "88,45,15,0").split(",")) {
                    for (final String off : System.getProperty("mass.off", "500,1000,2000,4000").split(",")) {
                        final Camera seen = new Orbit(new Vec3(0, 700, 0), 20, Double.parseDouble(up), 100 * Double
                                .parseDouble(off)).camera(48, 10);
                        measured(card, view, canvas, large, seen, kinds, up + " up, " + off + " m");
                    }
                }
                if (Boolean.getBoolean("mass.timed")) {
                    timed(card, view, larger, truth);
                    for (final Joined joined : Joined.values()) {
                        if (joined != Joined.AS_ONE) {
                            timed(card, view, larger, shown(kinds, joined, Optional.empty()));
                        }
                    }
                }
            }
        }
    }

    private OnShow shown(final Kinds kinds, final Joined joined, final Optional<Stage> stage) {
        return new OnShow(Subject.AREA, kinds, stage, false, 4, joined, Outline.SQUARE, 250);
    }

    private void measured(final Card card, final PlantsView view, final Canvas canvas, final Canvas large,
                          final Camera seen, final Kinds kinds, final String from) throws IOException {
        view.drawn(large, shown(kinds, Joined.APART, Optional.of(Stage.FINE)), seen, day, shadowed, Shadowing.RAYS);
        final int[] every = large.pixels();
        view.nothing(large, seen, day);
        final int[] bare = large.pixels();
        final int[] real = down(every);
        final int[] none = down(bare);
        final Part part = part(real, none);
        final Map<String, int[]> pictures = new LinkedHashMap<>();
        pictures.put("truth", real);
        final double up = Double.parseDouble(from.split(" ")[0]);
        System.out.printf(Locale.ENGLISH,
                "MASS %s: %d by %d pixels; the twigs hide %.0f%% of its middle, by the rule %.0f;"
                + " a twig is as light as %.0f%n", from, part.right() - part.left(), part.bottom() - part.top(), 100
                        * hidden(every, bare, part), up == 0 ? 100 : 100 * (1 - rule.lets(up)), twig(every, bare));
        for (final String way : System.getProperty("mass.ways", "even,carpet,trunks,whole").split(",")) {
            final OnShow one = way.equals("whole") ? shown(kinds, Joined.APART, Optional.empty()) : shown(kinds, Joined
                    .valueOf(way.toUpperCase(Locale.ROOT)), Optional.empty());
            do {
                view.drawn(canvas, one, seen, day, shadowed, Shadowing.RAYS);
            } while (one.joined().massed() && !view.said(one).contains("triangles"));
            final int[] mass = canvas.pixels();
            pictures.put(way, mass);
            System.out.println("MASS    " + way + ": " + apart(real, mass, none, part));
        }
        kept(pictures, part, from);
    }

    /** How light what is there of the wood is, on the mean. */
    private double twig(final int[] every, final int[] bare) {
        double sum = 0;
        long many = 0;
        for (int at = 0; at < every.length; at++) {
            if (every[at] != bare[at]) {
                sum += light(every[at]);
                many++;
            }
        }
        return sum / many;
    }

    /** How much of the middle of the wood is something else than it is with nothing there. */
    private double hidden(final int[] every, final int[] bare, final Part part) {
        final int left = TIMES * (part.left() + 3 * part.right()) / 4;
        final int right = TIMES * (3 * part.left() + part.right()) / 4;
        long all = 0;
        long other = 0;
        for (int y = TIMES * (3 * part.top() + part.bottom()) / 4; y < TIMES * (part.top() + 3 * part.bottom()) / 4;
                y++) {
            for (int x = Math.min(left, right); x < Math.max(left, right); x++) {
                all++;
                other += every[y * TIMES * WIDE + x] != bare[y * TIMES * WIDE + x] ? 1 : 0;
            }
        }
        return (double) other / all;
    }

    private String apart(final int[] real, final int[] mass, final int[] none, final Part part) {
        double sum = 0;
        double evened = 0;
        double lighter = 0;
        double was = 0;
        double open = 0;
        int pixels = 0;
        int squares = 0;
        for (int y = part.top(); y < part.bottom(); y += EVENED) {
            for (int x = part.left(); x < part.right(); x += EVENED) {
                final double[] each = new double[3];
                int in = 0;
                for (int at = 0; at < EVENED * EVENED; at++) {
                    final int down = y + at / EVENED;
                    final int across = x + at % EVENED;
                    if (down < part.bottom() && across < part.right()) {
                        final int pixel = down * WIDE + across;
                        in++;
                        lighter += light(mass[pixel]);
                        was += light(real[pixel]);
                        open += light(none[pixel]);
                        for (int colour = 0; colour < 3; colour++) {
                            final int by = (mass[pixel] >> 8 * colour & 255) - (real[pixel] >> 8 * colour & 255);
                            each[colour] += by;
                            sum += Math.abs(by) / 3.0;
                        }
                    }
                }
                pixels += in;
                squares++;
                evened += (Math.abs(each[0]) + Math.abs(each[1]) + Math.abs(each[2])) / 3 / in;
            }
        }
        return String.format(Locale.ENGLISH, "mean %.1f, evened %.1f, %+.1f%% (it darkens what is there by %.0f, the"
                + " twigs by %.0f)", sum / pixels, evened / squares, 100 * (lighter / was - 1), (open - lighter) /
                        pixels,
                (open - was) / pixels);
    }

    private double light(final int pixel) {
        return 0.2126 * (pixel >> 16 & 255) + 0.7152 * (pixel >> 8 & 255) + 0.0722 * (pixel & 255);
    }

    private Part part(final int[] real, final int[] none) {
        int left = WIDE;
        int top = HIGH;
        int right = 0;
        int bottom = 0;
        for (int at = 0; at < real.length; at++) {
            if (Math.abs(light(real[at]) - light(none[at])) > 2) {
                left = Math.min(left, at % WIDE);
                right = Math.max(right, at % WIDE + 1);
                top = Math.min(top, at / WIDE);
                bottom = Math.max(bottom, at / WIDE + 1);
            }
        }
        return new Part(left, top, right, bottom);
    }

    /** {@code large} brought down to a pixel for every so many of it each way. */
    private int[] down(final int[] large) {
        final int[] small = new int[WIDE * HIGH];
        for (int at = 0; at < small.length; at++) {
            final int[] sum = new int[3];
            for (int one = 0; one < TIMES * TIMES; one++) {
                final int pixel = large[(at / WIDE * TIMES + one / TIMES) * WIDE * TIMES + at % WIDE * TIMES + one
                        % TIMES];
                for (int colour = 0; colour < 3; colour++) {
                    sum[colour] += pixel >> 8 * colour & 255;
                }
            }
            for (int colour = 0; colour < 3; colour++) {
                small[at] |= Math.round(sum[colour] / (float) (TIMES * TIMES)) << 8 * colour;
            }
            small[at] |= 0xff000000;
        }
        return small;
    }

    /** The pictures side by side, each no more than the wood and a little round it, as large as a phone shows. */
    private void kept(final Map<String, int[]> pictures, final Part part, final String from) throws IOException {
        final int wide = Math.min(WIDE, (part.right() - part.left()) * 5 / 4 + 8);
        final int high = Math.min(HIGH, Math.max((part.bottom() - part.top()) * 5 / 4 + 8, wide / 3));
        final int left = Math.clamp((part.left() + part.right() - wide) / 2, 0, WIDE - wide);
        final int top = Math.clamp((part.top() + part.bottom() - high) / 2, 0, HIGH - high);
        final int times = Math.max(1, 480 / wide);
        final BufferedImage all = new BufferedImage((wide * times + 6) * pictures.size(), high * times,
                BufferedImage.TYPE_INT_RGB);
        int which = 0;
        for (final int[] picture : pictures.values()) {
            for (int at = 0; at < wide * times * high * times; at++) {
                final int x = at % (wide * times);
                final int y = at / (wide * times);
                all.setRGB(which * (wide * times + 6) + x, y, picture[(top + y / times) * WIDE + left + x / times]);
            }
            which++;
        }
        ImageIO.write(all, "png", folder.resolve("mass-" + from.replace(" up, ", "-").replace(" ", "") +
                ".png").toFile());
    }

    private void timed(final Card card, final PlantsView view, final Canvas canvas, final OnShow shown) {
        for (final double off : List.of(50_000.0, 200_000.0)) {
            final Camera seen = new Orbit(new Vec3(0, 700, 0), 20, 15, off).camera(48, 10);
            for (int frame = 0; frame < TIMED || shown.joined().massed() && !view.said(shown).contains("triangles");
                    frame++) {
                view.drawn(canvas, shown, seen, day, shadowed, Shadowing.RAYS);
            }
            card.spent();
            card.counted();
            for (int frame = 0; frame < TIMED; frame++) {
                view.drawn(canvas, shown, seen, day, shadowed, Shadowing.RAYS);
            }
            final Spent spent = card.spent();
            final Counted counted = card.counted();
            System.out.printf(Locale.ENGLISH,
                    "MASS drawn %s from %.0f m: %.2f ms written, %.2f the card; %,.0f triangles"
                    + " in %,d draws; %.0f MB in all%n", shown.joined(), off / 100, spent.recorded() / TIMED,
                            spent.done()
                            / TIMED, counted.triangles() / TIMED, counted.draws() / TIMED, card.memory().carded());
        }
    }
}
