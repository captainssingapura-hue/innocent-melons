package melons.innocent.plants.bench;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Counted;
import com.example.fxsuite.vulkan.device.Spent;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import melons.innocent.plants.tree.Stage;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * A tree as its impostor and by its stages, each held to the tree with every twig of it: from so far off, from so high
 * and from so far round as it is asked, how far each picture is from the true one, whether it is lighter, and how much
 * of what the tree darkens it darkens. The true one is drawn four times as large each way and brought down, so that a
 * twig finer than a pixel counts for what it is. It says figures and holds nothing, so it is run only where asked for,
 * with {@code -Dbench.measure=true}.
 */
class ImpostorsMeasuredOnTheCardTest {

    private static final int WIDE = 1_920;
    private static final int HIGH = 1_080;
    private static final int TIMES = 4;
    private static final int EVENED = 8;
    private static final int TIMED = 30;
    private static final int FULL = 0xff000000;

    private final Daylight day = new Daylight();
    private final Path folder = Path.of(System.getProperty("impostor.stills", "target/card"));

    /** The part of a picture the tree is in. */
    private record Part(int left, int top, int right, int bottom) {
    }

    /** How the impostors are drawn. */
    private final Joined way = Boolean.getBoolean("impostor.through") ? Joined.SEEN_THROUGH : Joined.IMPOSTOR;

    private String[] asked(final String what, final String unless) {
        return System.getProperty("impostor." + what, unless).split(",");
    }

    @Test
    void anImpostorBesideEveryTwig() throws IOException {
        Assumptions.assumeTrue(Boolean.getBoolean("bench.measure"), "run with -Dbench.measure=true");
        Files.createDirectories(folder);
        final Subject subject = Subject.valueOf(asked("subject", "tree")[0].toUpperCase(Locale.ROOT));
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDE, HIGH);
             Canvas large = card.canvas(TIMES * WIDE, TIMES * HIGH)) {
            final Laid laid = new Laid().asking(card.rays());
            try (PlantsView view = new PlantsView(card, laid, shown(subject, Kinds.OAK, Joined.APART,
                    Optional.empty()))) {
                for (final String kind : asked("kinds", "oak,birch,pine")) {
                    final Kinds kinds = Kinds.valueOf(kind.toUpperCase(Locale.ROOT));
                    for (final String up : asked("up", "3,30,70")) {
                        for (final String off : asked("off", "100,200,400,1000")) {
                            held(view, canvas, large, subject, kinds, Double.parseDouble(up), Double.parseDouble(off));
                        }
                    }
                    System.out.println("IMPOSTOR " + view.said(shown(subject, kinds, Joined.IMPOSTOR,
                            Optional.empty())));
                }
                if (Boolean.getBoolean("impostor.turned")) {
                    turned(view, canvas);
                }
                if (Boolean.getBoolean("impostor.timed")) {
                    timed(card, view);
                }
                System.out.println("IMPOSTOR heard " + card.heard());
            }
        }
    }

    private OnShow shown(final Subject subject, final Kinds kinds, final Joined joined, final Optional<Stage> stage) {
        return new OnShow(subject, kinds, stage, false, 8, joined);
    }

    /** One way of drawing it held to the truth, over as many ways round as are asked; and a picture of the first. */
    private void held(final PlantsView view, final Canvas canvas, final Canvas large, final Subject subject,
                      final Kinds kinds, final double up, final double off) throws IOException {
        final Sum impostor = new Sum();
        final Sum stages = new Sum();
        final Sum swap = new Sum();
        final String[] rounds = asked("round", "20,77,141,205,290");
        for (final String round : rounds) {
            final Camera seen = new Orbit(new Vec3(0, 700, 0), Double.parseDouble(round), up, 100 * off)
                    .camera(48, 10);
            view.drawn(large, shown(subject, kinds, Joined.APART, Optional.of(Stage.FINE)), seen, day, true,
                    Shadowing.RAYS);
            final int[] real = down(large.pixels());
            view.nothing(large, seen, day);
            final int[] none = down(large.pixels());
            final int[] card = drawn(view, canvas, shown(subject, kinds, way, Optional.empty()), seen);
            final int[] stage = drawn(view, canvas, shown(subject, kinds, Joined.APART, Optional.empty()), seen);
            final Part part = part(real, none);
            impostor.add(real, card, none, part);
            stages.add(real, stage, none, part);
            swap.add(stage, card, none, part);
            if (round.equals(rounds[0])) {
                kept(List.of(real, card, stage), part, String.format(Locale.ROOT, "%s-%s-%.0fup-%.0fm", subject.name()
                        .toLowerCase(Locale.ROOT), kinds.name().toLowerCase(Locale.ROOT), up, off));
            }
        }
        System.out.printf(Locale.ENGLISH,
                "IMPOSTOR %-6s %2.0f up %4.0f m: impostor %s; by its stage (%s) %s; from that to"
                + " the impostor %s%n", kinds, up, off, impostor.said(), view.stages().getFirst().name().toLowerCase(
                        Locale.ROOT), stages.said(), swap.said());
    }

    /** How much a picture changes as the eye goes round by a degree: the impostor's, and the tree's as grown. */
    private void turned(final PlantsView view, final Canvas canvas) {
        for (final Kinds kinds : List.of(Kinds.OAK, Kinds.PINE)) {
            for (final Joined joined : List.of(Joined.APART, Joined.IMPOSTOR)) {
                double most = 0;
                double all = 0;
                int[] last = null;
                final int many = 90;
                for (int step = 0; step <= many; step++) {
                    final Camera seen = new Orbit(new Vec3(0, 700, 0), step, 12, 25_000).camera(20, 10);
                    view.nothing(canvas, seen, day);
                    final int[] none = canvas.pixels();
                    final int[] now = drawn(view, canvas, shown(Subject.TREE, kinds, joined, joined == Joined.APART
                            ? Optional.of(Stage.FINE) : Optional.empty()), seen);
                    if (last != null) {
                        final Sum sum = new Sum();
                        sum.add(last, now, none, part(now, none));
                        most = Math.max(most, sum.evened / sum.squares);
                        all += sum.evened / sum.squares;
                    }
                    last = now;
                }
                System.out.printf(Locale.ENGLISH, "IMPOSTOR %s going round, %s: %.1f a degree evened over 8 by 8, %.1f"
                        + " at the most%n", kinds, joined, all / many, most);
            }
        }
    }

    /**
     * What some thousands of trees take to draw as impostors, in a picture as large as the window's and a small one.
     */
    private void timed(final Card card, final PlantsView view) {
        try (Canvas window = card.canvas(3_840, 2_080); Canvas small = card.canvas(960, 520)) {
            for (final Kinds kinds : List.of(Kinds.OAK, Kinds.PINE)) {
                for (final int across : new int[] {220, 1_000}) {
                    for (final Joined joined : List.of(Joined.IMPOSTOR, Joined.SEEN_THROUGH, Joined.APART)) {
                        for (final Canvas on : List.of(window, small)) {
                            timed(card, view, on, new OnShow(Subject.AREA, kinds, Optional.empty(), false, 4, joined,
                                    Outline.SQUARE, across));
                        }
                    }
                }
            }
        }
    }

    private void timed(final Card card, final PlantsView view, final Canvas on, final OnShow shown) {
        final Camera seen = new Orbit(new Vec3(0, 700, 0), 20, 8, 100.0 * shown.across()).camera(48, 10);
        for (int frame = 0; frame < TIMED; frame++) {
            view.drawn(on, shown, seen, day, true, Shadowing.RAYS);
        }
        card.spent();
        card.counted();
        for (int frame = 0; frame < TIMED; frame++) {
            view.drawn(on, shown, seen, day, true, Shadowing.RAYS);
        }
        final Spent spent = card.spent();
        final Counted counted = card.counted();
        for (int frame = 0; frame < TIMED; frame++) {
            view.nothing(on, seen, day);
        }
        final double empty = card.spent().done() / TIMED;
        for (int frame = 0; frame < TIMED; frame++) {
            view.drawn(on, shown, seen, day, false, Shadowing.RAYS);
        }
        final double unshaded = card.spent().done() / TIMED;
        System.out.printf(Locale.ENGLISH,
                "IMPOSTOR drawn %s %s, %d trees on %d by %d: %.2f ms written, %.2f the card (%.2f with"
                + " no shadows asked, %.2f the ground alone); %.1f cards deep;"
                + " %,.0f triangles in %,d draws; %.0f MB in all%n", shown.kinds(), shown.joined(), shown.merged()
                        .size(), on.width(), on.height(), spent.recorded() / TIMED, spent.done() / TIMED, unshaded,
                empty, deep(shown, seen, on),
                counted.triangles() / TIMED, counted.draws() / TIMED, card.memory().carded());
    }

    /** How many cards lie one over another, on the mean of what of the picture any of the wood's box is in. */
    private double deep(final OnShow shown, final Camera seen, final Canvas on) {
        final double pixels = on.height() / (2 * Math.tan(Math.toRadians(seen.fieldOfView()) / 2));
        double sum = 0;
        double left = on.width();
        double right = 0;
        double top = on.height();
        double bottom = 0;
        for (final melons.innocent.plants.walk.WoodDrawn.Planted tree : shown.merged()) {
            final Vec3 from = new Vec3(tree.placed().at(0, 3), 800, tree.placed().at(2, 3)).minus(seen.eye());
            final double ahead = from.dot(seen.ahead());
            final double half = 1_050 * tree.times() * pixels / ahead;
            final double x = on.width() / 2.0 + from.dot(seen.right()) * pixels / ahead;
            final double y = on.height() / 2.0 - from.dot(seen.up()) * pixels / ahead;
            sum += 4 * half * half;
            left = Math.min(left, x - half);
            right = Math.max(right, x + half);
            top = Math.min(top, y - half);
            bottom = Math.max(bottom, y + half);
        }
        return sum / ((Math.min(right, on.width()) - Math.max(left, 0)) * (Math.min(bottom, on.height()) - Math.max(top,
                0)));
    }

    private int[] drawn(final PlantsView view, final Canvas canvas, final OnShow what, final Camera seen) {
        view.drawn(canvas, what, seen, day, true, Shadowing.RAYS);
        return canvas.pixels();
    }

    /** How far some pictures are from the true ones, added up. */
    private final class Sum {
        private double apart;
        private double evened;
        private double darker;
        private double dark;
        private double lighter;
        private double light;
        private int pixels;
        private int squares;

        private void add(final int[] real, final int[] other, final int[] none, final Part part) {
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
                            lighter += lightness(other[pixel]);
                            light += lightness(real[pixel]);
                            darker += lightness(none[pixel]) - lightness(other[pixel]);
                            dark += lightness(none[pixel]) - lightness(real[pixel]);
                            for (int colour = 0; colour < 3; colour++) {
                                final int by = (other[pixel] >> 8 * colour & 255) - (real[pixel] >> 8 * colour & 255);
                                each[colour] += by;
                                apart += Math.abs(by) / 3.0;
                            }
                        }
                    }
                    pixels += in;
                    squares++;
                    evened += (Math.abs(each[0]) + Math.abs(each[1]) + Math.abs(each[2])) / 3 / in;
                }
            }
        }

        private String said() {
            return String.format(Locale.ENGLISH, "mean %4.1f, evened %4.1f, %+5.1f%% (it darkens %.2f as much)", apart
                    / pixels, evened / squares, 100 * (lighter / light - 1), darker / dark);
        }
    }

    private double lightness(final int pixel) {
        return 0.2126 * (pixel >> 16 & 255) + 0.7152 * (pixel >> 8 & 255) + 0.0722 * (pixel & 255);
    }

    /** Where anything of the tree or of its shadow is. */
    private Part part(final int[] real, final int[] none) {
        int left = WIDE;
        int top = HIGH;
        int right = 0;
        int bottom = 0;
        for (int at = 0; at < real.length; at++) {
            if (Math.abs(lightness(real[at]) - lightness(none[at])) > 2) {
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
            small[at] = FULL;
            for (int colour = 0; colour < 3; colour++) {
                int sum = 0;
                for (int one = 0; one < TIMES * TIMES; one++) {
                    sum += large[(at / WIDE * TIMES + one / TIMES) * WIDE * TIMES + at % WIDE * TIMES + one % TIMES]
                            >> 8 * colour & 255;
                }
                small[at] |= Math.round(sum / (float) (TIMES * TIMES)) << 8 * colour;
            }
        }
        return small;
    }

    /** The pictures side by side, each no more than the tree and a little round it, as large as a phone shows. */
    private void kept(final List<int[]> pictures, final Part part, final String name) throws IOException {
        final int wide = Math.min(WIDE, (part.right() - part.left()) * 9 / 8 + 6);
        final int high = Math.min(HIGH, (part.bottom() - part.top()) * 9 / 8 + 6);
        final int left = Math.clamp((part.left() + part.right() - wide) / 2, 0, WIDE - wide);
        final int top = Math.clamp((part.top() + part.bottom() - high) / 2, 0, HIGH - high);
        final int times = Math.max(1, 560 / Math.max(wide, high));
        final BufferedImage all = new BufferedImage((wide * times + 6) * pictures.size(), high * times,
                BufferedImage.TYPE_INT_RGB);
        for (int which = 0; which < pictures.size(); which++) {
            for (int at = 0; at < wide * times * high * times; at++) {
                final int x = at % (wide * times);
                final int y = at / (wide * times);
                all.setRGB(which * (wide * times + 6) + x, y, pictures.get(which)[(top + y / times) * WIDE + left + x
                        / times]);
            }
        }
        ImageIO.write(all, "png", folder.resolve(name + ".png").toFile());
    }
}
