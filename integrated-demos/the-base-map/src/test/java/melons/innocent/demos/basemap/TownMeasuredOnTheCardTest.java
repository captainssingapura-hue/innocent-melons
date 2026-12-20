package melons.innocent.demos.basemap;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Lamps;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Lighting;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Lamping;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Truly;
import melons.innocent.grounds.works.Shown;
import melons.innocent.grounds.works.Sited;
import melons.innocent.grounds.works.WorksPlace;
import melons.innocent.towers.core.Tower;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What the town on the base map costs a frame, with no window, at 1,920 by 1,080 with true brightness and shadows by
 * rays: from the air over the basin, from the lower street's west end and from among the towers by day, and from the
 * lower street's end by night lit by the nearest lights. It says figures and holds nothing but that it ran; run only
 * when {@code -Dbench.measure=true} asks.
 */
@EnabledIfSystemProperty(named = "bench.measure", matches = "true")
class TownMeasuredOnTheCardTest {

    private static final int WARMED = 15;
    private static final int TIMED = 60;

    private double timed(final Runnable frame) {
        for (int warm = 0; warm < WARMED; warm++) {
            frame.run();
        }
        final long began = System.nanoTime();
        for (int picture = 0; picture < TIMED; picture++) {
            frame.run();
        }
        return (System.nanoTime() - began) / 1e6 / TIMED;
    }

    /** A camera at {@code eye} looking at {@code at}, metres. */
    private Camera looking(final Vec3 eye, final Vec3 at) {
        final Vec3 ahead = at.minus(eye).unit();
        final Vec3 right = new Vec3(0, 1, 0).cross(ahead).unit();
        return new Camera(eye.times(100), right, ahead.cross(right), ahead, 48, 10);
    }

    @Test
    void theTownIsMeasuredFromFourViews() throws InterruptedException {
        final long making = System.nanoTime();
        final OnTheBaseMap built = new OnTheBaseMap(new Tower());
        final Shown shown = new Shown(new Sited(built.rim().natural(), built.kinds(), built.composed(),
                built.lettings(), built.furniture()));
        final InScene setting = new InScene(shown.scenes().get(shown.first()), false);
        try (Card card = new Card(); Canvas full = card.canvas(1_920, 1_080)) {
            final Laid laid = new Laid().asking(card.rays());
            try (WorksPlace place = new WorksPlace(card, laid, shown, setting, Optional.empty(), Optional.empty());
                 Shaded shadows = new Shaded(card, laid, 4_096); Developing developing = new Developing(card);
                 Lamps lamps = card.lamps()) {
                lamps.filled(new Lamping(place.lights()).packed());
                System.out.printf(Locale.ROOT, "TOWN made and on the card in %.0f ms, %d lights; %s%n",
                        (System.nanoTime() - making) / 1e6, place.lights().size(), card.memory().said());
                final List<String> names = List.of("from the air over the basin", "from the lower street's end",
                        "from among the towers", "from the lower street's end by night, the nearest lights");
                final List<Camera> cameras = List.of(looking(new Vec3(-1_000, 60, -1_250), new Vec3(-600, 10, -950)),
                        looking(new Vec3(-792, 1.7, -1_040), new Vec3(-700, 3, -1_040)),
                        looking(new Vec3(-380, 1.7, -1_000), new Vec3(-700, 15, -950)),
                        looking(new Vec3(-792, 1.7, -1_040), new Vec3(-700, 3, -1_040)));
                for (int view = 0; view < cameras.size(); view++) {
                    final boolean night = view == 3;
                    final Camera camera = cameras.get(view);
                    place.readied(camera);
                    for (int waited = 0; !place.settled() && waited < 4_000; waited++) {
                        Thread.sleep(4);
                        place.readied(camera);
                    }
                    final Consumer<Pass> all = pass -> {
                        place.drawn(pass, camera);
                        place.seenThrough(pass, camera);
                    };
                    final Daylight light = new Truly().set(night ? 40 : 45, 200, night);
                    final Framed framed = new Framed(laid, camera, light.light()).brightened(true).lamped(
                            new Framed.Lamped(night ? Lighting.NEAREST : Lighting.GLOW, 0, 1, 0));
                    final Vec3 eye = camera.eye();
                    final Beam beam = new Beam(new Vec3(eye.x(), 0, eye.z()), light.light().sunTowards(), 12_000,
                            12_000);
                    final Runnable frame = () -> {
                        developing.told(full, new Asked.Brightness(true, true, 0, 0.02), light.light());
                        full.lit(night ? Optional.of(lamps) : Optional.empty());
                        shadows.drawn(full, light.sky(), framed, Shadowing.RAYS, beam, all, all);
                        full.lit(Optional.empty());
                        developing.told(full, new Asked.Brightness(), light.light());
                    };
                    for (int turn = 0; turn < 3; turn++) {
                        System.out.printf(Locale.ROOT, "TOWN %s: %.2f ms a frame; %s%n", names.get(view),
                                timed(frame), card.memory().said());
                    }
                }
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }
}
