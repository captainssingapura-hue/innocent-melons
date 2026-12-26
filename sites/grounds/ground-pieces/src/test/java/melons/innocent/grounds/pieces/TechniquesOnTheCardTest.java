package melons.innocent.grounds.pieces;

import com.example.fxsuite.vulkan.bake.Difference;
import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Viewing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.TrueSize;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.real.LandCover;
import melons.innocent.grounds.real.MappedWaters;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.Valley;
import melons.innocent.grounds.works.Opened;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pieces on the card with no window, as they are and by the other techniques: from straight down, from half way up and
 * from hardly over level, at 300 m, a kilometre and three, how far apart the two are; pictures of both and of where
 * they differ, in {@code target/card}. One piece unless {@code -Dbench.measure=true}, which also times each. Its bakes
 * are kept in a folder of the test's own. Passed over where the data is not in the cache.
 */
@Tag("slow")
class TechniquesOnTheCardTest {

    private static final String BAKED_DIR = "baked.dir";
    private static final TrueSize SIZE = new TrueSize();
    @TempDir
    private Path kept;
    private String before;

    @BeforeEach
    void theDataIsThereAndBakesKeptApart() {
        final Place valley = new Valley().place();
        Assumptions.assumeTrue(new MappedWaters(valley).had() && new LandCover().had(valley.north(), valley.east()),
                "the valley's data is not in the cache");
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

    private Asked light(final double high) {
        final Asked asked = new Asked(1, true, new Asked.Sun(high, 232));
        asked.brightness(new Asked.Brightness(true, true, 0, 0.02));
        return asked;
    }

    @Test
    void theBakeBesideTheThingItselfFromAboveFromHalfWayUpAndFromLowDown() throws IOException {
        final boolean all = Boolean.getBoolean("bench.measure");
        for (final Cutting of : all ? Cutting.values() : new Cutting[] {Cutting.EDGE}) {
            final Map<Double, Map<Double, Double>> apart = beside(new Piece(of), "baked", 48);
            // what a picture taken from straight above has none of is seen the lower the eye is
            apart.forEach((metres, by) -> assertTrue(of != Cutting.EDGE || by.get(5.0) > 2 * by.get(90.0),
                    "a wood's edge is far worse from low down, " + metres + " m off: " + by));
            if (all) {
                beside(new Piece(of), "baked", 20);
                beside(new Piece(of), "map", 48);
            }
        }
    }

    /** The mean difference of a pixel, by how far off and how high over level; said, and pictured. */
    private Map<Double, Map<Double, Double>> beside(final Piece piece, final String technique, final double sun)
            throws IOException {
        final Map<Double, Map<Double, Double>> apart = new LinkedHashMap<>();
        final Opened opened = piece.walk().opened();
        final Relief land = opened.composed().sited().relief();
        final Asked asked = light(sun);
        try (Card card = new Card()) {
            final Laid laid = new Laid().asking(card.rays());
            try (Viewing viewing = new Viewing(card, laid, asked);
                 Weighed real = new Weighed(card, () -> new Techniques().named("real").place(opened, card, laid));
                 Weighed other = new Weighed(card, () -> new Techniques().named(technique).place(opened, card, laid));
                 Canvas canvas = card.canvas(1_280, 960)) {
                for (final double metres : List.of(300.0, 1_000.0, 3_000.0)) {
                    for (final double over : List.of(90.0, 45.0, 5.0)) {
                        final Vantage from = new Vantage(metres, over, piece.of().facing());
                        final Camera seen = from.camera(land, SIZE, canvas.height(), 1);
                        final Difference difference = difference(viewing, canvas, real, other, seen);
                        final Difference.Apart is = difference.apart();
                        apart.computeIfAbsent(metres, far -> new LinkedHashMap<>()).put(over, is.mean());
                        System.out.printf(Locale.ENGLISH, "PIECE %s, %s, sun %.0f, %.0f m, %.0f degrees: %s%n", piece
                                .of(), technique, sun, metres, over, is.said());
                        final String name = String.format(Locale.ROOT, "piece-%s-%s-sun%.0f-%.0fm-%.0f", piece.of()
                                .name().toLowerCase(Locale.ROOT), technique, sun, metres, over);
                        written(difference.row(), name);
                        final double times = from.filling(SIZE, piece.metres(), canvas.width());
                        if (metres > 300) {
                            written(difference(viewing, canvas, real, other, from.camera(land, SIZE, canvas.height(),
                                    times)).row(), name + "-enlarged");
                        }
                    }
                }
                System.out.printf(Locale.ENGLISH, "PIECE %s: as it is holds %.0f MB, %s %.0f MB%n%s%n", piece.of(), real
                        .megabytes(), technique, other.megabytes(), other.baked());
                assertTrue(real.megabytes() > 0 && other.megabytes() > 0);
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
        return apart;
    }

    private Difference difference(final Viewing viewing, final Canvas canvas, final Weighed real, final Weighed other,
                                  final Camera seen) {
        final Picture one = viewing.taken(canvas, real, seen);
        return new Difference(one, viewing.taken(canvas, other, seen), viewing.open(canvas));
    }

    private void written(final Picture picture, final String name) throws IOException {
        final Path to = Path.of("target", "card", name + ".png");
        Files.createDirectories(to.getParent());
        ImageIO.write(picture.image(), "png", to.toFile());
    }

    @Test
    void whatEachTechniqueTakesInAGamesWindow() {
        Assumptions.assumeTrue(Boolean.getBoolean("bench.measure"), "run with -Dbench.measure=true");
        for (final Cutting of : Cutting.values()) {
            final Piece piece = new Piece(of);
            final Opened opened = piece.walk().opened();
            final Relief land = opened.composed().sited().relief();
            for (final Technique technique : new Techniques().all()) {
                try (Card card = new Card()) {
                    final Laid laid = new Laid().asking(card.rays());
                    final long began = System.nanoTime();
                    try (Viewing viewing = new Viewing(card, laid, light(48));
                         Weighed place = new Weighed(card, () -> technique.place(opened, card, laid));
                         Canvas canvas = card.canvas(3_840, 2_080)) {
                        final double made = (System.nanoTime() - began) / 1e9;
                        final List<String> took = new ArrayList<>();
                        for (final double metres : List.of(300.0, 1_000.0, 3_000.0)) {
                            for (final double over : List.of(45.0, 5.0)) {
                                took.add(String.format(Locale.ENGLISH, "%.0f m, %.0f degrees: %s", metres, over, viewing
                                        .timed(card, canvas, place, new Vantage(metres, over, of.facing()).camera(land,
                                                SIZE, canvas.height(), 1)).said()));
                            }
                        }
                        System.out.printf(Locale.ENGLISH, "PIECE %s, %s: made in %.1f s, holds %.0f MB%n  %s%n%s%n", of,
                                technique.name(), made, place.megabytes(), String.join("\n  ", took), place.baked());
                    }
                }
            }
        }
    }
}
