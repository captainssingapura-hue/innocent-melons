package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.testkit.umbrella.AtWork;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * A flight and a walk over a square of natural land stacked in tiles: a basin in the near left corner, a plateau 400 m
 * up over the far right one, and a valley coming down from it between them. Opened with {@code -Dground.main=LandWalk}.
 */
public final class LandWalk {

    private LandWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Stacked land = new Stacked();
        final InScene setting = new InScene(land.scene(), false);
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        new Walk("Natural land stacked in tiles: a basin, a plateau, and a valley between",
                (card, look) -> new LandPlace(card, look, land, Optional.of(walking), "a basin, a plateau and a"
                        + " valley between", Optional.of(new Edge(land, setting))),
                new AtWork(setting, walking, scene -> { }).told(new Flying(new Underneath(setting, -30_000),
                        "-400,-900,35,250", new KeptOut(setting), walking))).run();
    }
}
