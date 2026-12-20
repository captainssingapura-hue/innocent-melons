package com.example.fxsuite.vulkan.develop;

import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.sky.Sky;
import com.example.fxsuite.vulkan.sky.Stands;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Luminances;
import com.example.fxsuite.vulkan.worked.Truly;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The real sky's light, the meter and the film, with no card: the high sun and the sky's light as the figures say,
 * and nothing jumping as the sun goes down through the twilights to the night; a grey card in the light the meter
 * reads coming out at the screen's middle grey, a white one nearly white; a stop more twice the light; the film's
 * curve rising all the way and never past white.
 */
class TrueBrightnessTest {

    private final Truly truly = new Truly();
    private final Film film = new Film();

    private double seen(final Vec3 colour) {
        return colour.x() * 0.2126 + colour.y() * 0.7152 + colour.z() * 0.0722;
    }

    private Daylight at(final double high) {
        return truly.under(new Sky(new Stands(high, 180), new Stands(-40, 0), 0));
    }

    @Test
    void theHighSunAndTheSkyAreAsTheFiguresSayAndTheSunsFaceIsWithinWhatAWidePictureKeeps() {
        final Luminances figures = new Luminances();
        final Daylight noon = at(90);
        assertEquals(figures.sun(), seen(noon.light().sun()), 0.03 * figures.sun(), "the sun overhead");
        assertEquals(figures.skyLight(), seen(noon.light().ambient()), 1, "the sky's light, the sun overhead");
        assertEquals(figures.skySeen(), seen(noon.sky()), 1, "the sky seen, the sun overhead");
        assertEquals(figures.nightLight(), seen(at(-40).light().ambient()), 1e-6, "a night with no moon");
        assertTrue(figures.sunDisc() < 65_504 && figures.moonDisc() < figures.sunDisc());
        assertTrue(seen(at(5).light().sun()) < 0.3 * figures.sun(), "the low sun dimmed by the air");
        final Vec3 low = at(3).light().sun();
        assertTrue(low.x() > 2 * low.z(), "and redder: " + low);
    }

    @Test
    void nothingJumpsAsTheSunGoesDownToTheNight() {
        Daylight before = at(40);
        for (double high = 40; high >= -30; high -= 0.05) {
            final Daylight now = at(high);
            final double was = seen(before.light().ambient());
            final double is = seen(now.light().ambient());
            assertTrue(is <= was * 1.0001 && is > was * 0.85, "the sky's light at " + high + ": " + was + " to " + is);
            assertTrue(Math.abs(seen(now.light().sun()) - seen(before.light().sun())) < 400,
                    "the sun's light at " + high);
            assertTrue(Math.abs(seen(now.sky()) - seen(before.sky())) < 0.2 * seen(before.sky()) + 1e-6,
                    "the sky seen at " + high);
            before = now;
        }
    }

    @Test
    void aGreyCardInTheLightMeteredComesOutAtMiddleGreyAndAStopMoreIsTwiceTheLight() {
        final Light light = new Light(new Vec3(0, -1, 0), new Vec3(32_000, 32_000, 32_000),
                new Vec3(4_000, 4_000, 4_000));
        final double exposed = new Exposure().scale(light);
        assertEquals(118, film.shown(0.18 * 36_000 * exposed), 1, "the grey card");
        final long white = film.shown(36_000 * exposed);
        assertTrue(white > 210 && white < 255, "the white card, nearly white: " + white);
        assertEquals(2 * exposed, new Exposure(1).scale(light), 1e-12, "a stop more");
        assertTrue(new Exposure().ev(light) > 14 && new Exposure().ev(light) < 16, "about sunny sixteen's");
    }

    @Test
    void theFilmsCurveRisesAllTheWayAndNeverPastWhite() {
        double before = -1;
        for (double x = 0; x < 1000; x = x * 1.05 + 1e-4) {
            final double now = film.curved(x);
            assertTrue(now >= before && (now > before || now == 1) && now <= 1, "at " + x + ": " + now);
            before = now;
        }
        assertEquals(255, film.shown(1e6));
        assertEquals(0, film.shown(0));
    }
}
