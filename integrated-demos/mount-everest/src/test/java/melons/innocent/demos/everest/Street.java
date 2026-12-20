package melons.innocent.demos.everest;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.works.Sited;
import melons.innocent.tenancies.lettings.Tenanted;
import melons.innocent.testkit.umbrella.AtWork;
import melons.innocent.towers.core.Tower;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * The camp's street as the tests have it, with no window: built and let as the map says, sited once; whether the
 * elevation cache has what it needs; where a tenancy and its row stand in the world; and a figure walked about it by a
 * script, each step handed to whoever is watching.
 */
final class Street {

    /** A step of the engine, of a second. */
    static final double TICK = 1.0 / 120;

    private final OnEverest built;
    private final Sited sited;
    private final Scene scene;

    Street() {
        built = new OnEverest(new RealLand(new Place("everest")), new Tower());
        sited = new Sited(built.camp().real().relief(), built.kinds(), built.composed(), built.lettings(),
                built.furniture());
        scene = sited.scene();
    }

    OnEverest built() {
        return built;
    }

    Sited sited() {
        return sited;
    }

    Scene scene() {
        return scene;
    }

    /** The tenancy called {@code address}. */
    Tenanted tenancy(final String address) {
        return sited.tenants().orElseThrow().all().stream().filter(one -> one.letting().address().equals(address))
                .findFirst().orElseThrow();
    }

    /** The plot of the row called {@code name}. */
    Sited.Plot plot(final String name) {
        return sited.plots().stream().filter(plot -> plot.name().equals(name)).findFirst().orElseThrow();
    }

    /** Where a tenancy's frame lies in the world: its row's, which is not turned, then its own in its row. */
    Frame frame(final Tenanted tenancy) {
        final Sited.Plot row = plot(tenancy.letting().host());
        return new Frame(new Spot(row.site().across(), row.site().foot(), row.site().along())).with(
                tenancy.frame());
    }

    /**
     * The bot (or the robot dog, for {@code figure} 1) set down {@code at} a spot of a tenancy's frame a metre over
     * what is under it, facing into it, and walked by {@code script}; each step's scene and how long it took handed to
     * {@code each} as they come.
     */
    void walked(final int figure, final Tenanted tenancy, final Spot at, final String script, final Consumer<Stepped>
            each) {
        walked(figure, tenancy, at, 0, script, each);
    }

    /** As the other, turned so many {@code degrees} to the right of facing into the tenancy. */
    void walked(final int figure, final Tenanted tenancy, final Spot at, final double degrees, final String script,
                final Consumer<Stepped> each) {
        final InScene setting = new InScene(scene, false);
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        engines.chosen(figure);
        final Frame frame = frame(tenancy);
        final Spot world = frame.outward(at);
        final Spot ahead = frame.outward(at.plus(new Spot(0, 0, 100))).minus(world);
        final double yaw = Math.toDegrees(Math.atan2(ahead.across(), ahead.along())) + degrees;
        final String start = world.across() / 100 + "," + world.along() / 100 + "," + yaw + ",1";
        final Roaming going = new AtWork(setting, engines, done -> { }).told(
                new Flying(new Underneath(setting, -1_000_000), start, new KeptOut(setting), engines)).roaming(
                new Scripted(script), Optional.empty(), new Skies(new Asked(0)));
        while (!going.over()) {
            final long began = System.nanoTime();
            going.stepped(TICK);
            each.accept(new Stepped(setting.scene(), System.nanoTime() - began));
        }
    }

    /** Where the figure is in {@code scene}, in a tenancy's frame. */
    Spot within(final Scene scene, final Tenanted tenancy) {
        return scene.frame(new Path(tenancy.letting().address())).inward(scene.frame(new Path("the figure")).at());
    }

    /** One step: the scene after it, and how long it took. */
    record Stepped(Scene scene, long nanos) {
    }
}
