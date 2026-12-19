package melons.innocent.grounds.real;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.grounds.walk.LandPlace;
import melons.innocent.grounds.walk.Edge;
import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.grounds.works.Shown;
import melons.innocent.grounds.works.WorksPlace;
import melons.innocent.testkit.umbrella.AtWork;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * The walk over a place of the Earth: {@code mvn -pl ground-real exec:java} is Mount Everest, and
 * {@code -Dreal.place=aotai} the Ao-Tai ridge of the Qinling. It begins in the air south-west of the highest point,
 * looking toward it. The elevation files must be in the cache first:
 * {@code -Dground.main=Fetch} fetches them.
 */
public final class RealWalk {

    private RealWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final RealLand real = new RealLand();
        // the sun and the moon stand over the place itself, unless another is said
        if (System.getProperty("bench.sky.at") == null) {
            System.setProperty("bench.sky.at", real.place().north() + "," + real.place().east());
        }
        if (real.place().name().contains("Everest") && !Boolean.getBoolean("real.bare")) {
            new RealWalk().camped(real);
            return;
        }
        final Stacked land = real.land();
        final InScene setting = new InScene(land.scene(), false);
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final OverTheSea below = new OverTheSea(new Underneath(setting, -30_000), real.heights().base(),
                Optional.of(real.place()));
        new Walk(real.place().name() + ", from real elevation data", (card, look) -> new LandPlace(card, look, land,
                Optional.of(walking), real.said(), Optional.of(new Edge(land, setting)),
                new RealWalk().called(real)),
                new AtWork(setting, walking, scene -> { }).told(new Flying(below, new Start(real).at(),
                        new KeptOut(setting), walking))).run();
    }

    /** What a real land's summits are called: by the map's peaks, where they have been fetched. */
    private Called called(final RealLand real) {
        return new Called(new Matched(real.place(), new Names(real.place()).peaks(), real.heights().base()),
                100 * real.heights().base());
    }

    /** Everest with its base camp's tower: the land cut for it, the tower on its groundwork, walked as one scene. */
    private void camped(final RealLand real) throws IOException {
        final Camp camp = new Camp(real);
        final Shown shown = new Shown(camp.sited());
        final InScene setting = new InScene(shown.scenes().get(shown.first()), false);
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final OverTheSea below = new OverTheSea(new Underneath(setting, -30_000), real.heights().base(),
                Optional.of(real.place()));
        new Walk(real.place().name() + ", from real elevation data, with a glass tower at its base camp",
                (card, look) -> new WorksPlace(card, look, shown, setting, Optional.of(walking), Optional.of(
                        real.said()), called(real)),
                new AtWork(setting, walking, scene -> { }).told(new Flying(below, System.getProperty("real.at",
                        camp.start()), new KeptOut(setting), walking))).run();
    }
}
