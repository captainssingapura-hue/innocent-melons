package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import melons.innocent.core.scene.Scene;
import melons.innocent.testkit.BaseMap;
import melons.innocent.testkit.TestKit;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * The bench for whatever umbrella objects it is handed: any module that makes some may open it on them, and is told of
 * nothing but them.
 *
 * @param title    what its window is called
 * @param subjects what may be worked on
 * @param figures  what it may be worked at as, besides the bench's own figures
 */
public record UmbrellaBench(String title, List<Subject> subjects, List<Figured> figures) {

    public UmbrellaBench {
        subjects = List.copyOf(subjects);
        figures = List.copyOf(figures);
    }

    /** The bench worked at as its own figures alone. */
    public UmbrellaBench(final String title, final List<Subject> subjects) {
        this(title, subjects, List.of());
    }

    /** Opened, and worked at until it is closed. */
    public void opened() throws IOException {
        walk().run();
    }

    /** It not yet opened, for another bench to open beside its own window. */
    public Walk walk() {
        final InScene setting = new InScene(new Scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final Stand stand = new Stand(subjects.get(Math.clamp(Integer.getInteger("umbrella.subject", 1) - 1, 0,
                subjects.size() - 1)));
        final String from = String.format(Locale.ENGLISH, "%.2f,%.2f,180,1", stand.before().across() / 100,
                stand.before().along() / 100);
        final AtWork work = new AtWork(stand, setting, engines);
        final BaseMap map = new BaseMap();
        final FigureWorn worn = new FigureWorn(engines, figures);
        return new TestKit(title, map)
                .with((card, laid) -> new UmbrellaPlace(card, laid, subjects, stand, setting, engines, map,
                        worn.names(), worn::share))
                .walk(work.told(new Flying((x, z) -> 0, from, new KeptOut(setting), engines,
                        java.util.Optional.of(worn))));
    }
}
