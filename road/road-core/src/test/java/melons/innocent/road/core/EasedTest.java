package melons.innocent.road.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * An attribute all along a road: uniform but where it changes, eased half before each change and half after, so that
 * what it adds up to along the road is what its sections' values add up to; the same however the road is parted into
 * sections; and the same gone along the other way, a crest a crest and a sag a sag.
 */
class EasedTest {

    private final Design design = new Design(60, 900);

    @Test
    void easedAddsUpToWhatItsSectionsDo() {
        final Eased<Grade> slope = slope(List.of(0.0, 25_000.0, 45_000.0), 3, 0, -3);
        double risen = 0;
        for (int s = 0; s < 70_000; s++) {
            risen += slope.at(s + 0.5).percent() / 100;
        }
        assertEquals(0, risen, 1e-6);
        assertEquals(1.5, slope.at(25_000).percent(), 1e-9);
        assertEquals(3, slope.at(slope.seams().getFirst().begins()).percent(), 1e-9);
        assertEquals(0, slope.at(slope.seams().getFirst().ends()).percent(), 1e-9);
        // at 60 km/h a crest of 3% would be 31 m to see over, and is laid no shorter than 36 m
        assertEquals(3_600, slope.seams().getFirst().length(), 1e-6);
    }

    @Test
    void theSameHoweverItIsParted() {
        assertEquals(slope(List.of(0.0, 25_000.0), 3, 0), slope(List.of(0.0, 10_000.0, 25_000.0, 30_000.0), 3, 3, 0,
                0));
    }

    @Test
    void aCrestACrestWhicheverWayItIsGoneAlong() {
        final double crest = slope(List.of(0.0, 50_000.0), 6, -6).seams().getFirst().length();
        assertEquals(crest, slope(List.of(0.0, 50_000.0), 6, -6).seams().getFirst().length());
        assertEquals(12 * 1_047, crest, 12);
        final double sag = slope(List.of(0.0, 50_000.0), -6, 6).seams().getFirst().length();
        assertEquals(12 * 1_678, sag, 12);
    }

    @Test
    void aSpiralAsLongAsThePushSidewaysTakes() {
        // into a curve of 150 m at 60 km/h, half a metre a second squared more each second
        assertEquals(6_173, new Spiral(new Curvature(0), new Curvature(1.0 / 15_000)).length(design), 1);
        assertTrue(new Spiral(new Curvature(-1e-4), new Curvature(1e-4)).at(0.5).value() == 0);
    }

    @Test
    void madeNoShorterThanAnotherChangeJustThere() {
        final Eased<Grade> slope = slope(List.of(0.0, 25_000.0, 45_000.0), 3, 0, -3);
        final Seam<Grade> longer = new Seam<>(25_000, slope.seams().getFirst().transition(), false, 9_000);
        assertEquals(List.of(9_000.0, 3_600.0), slope.noShorter(List.of(longer)).seams().stream()
                .map(Seam::length).toList());
    }

    private Eased<Grade> slope(final List<Double> starts, final double... percent) {
        return new Eased<>(starts, java.util.Arrays.stream(percent).mapToObj(Grade::new).toList(),
                VerticalCurve::new, (curve, rising) -> rising ? curve.sag(design) : curve.crest(design));
    }
}
