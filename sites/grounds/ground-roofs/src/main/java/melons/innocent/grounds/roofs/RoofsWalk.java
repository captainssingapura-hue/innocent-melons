package melons.innocent.grounds.roofs;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import melons.innocent.testkit.umbrella.AtWork;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * A flight and a walk about two towers: a garden installed on the roof of one, a full football pitch on the other's.
 */
public final class RoofsWalk {

    private RoofsWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Roofs roofs = new Roofs();
        final InScene setting = new InScene(roofs.scene());
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        new Walk("Two towers: a garden installed on one roof, a full football pitch on the other",
                (card, look) -> new RoofsPlace(card, look, roofs, setting::scene, Optional.of(walking)),
                new AtWork(setting, walking, scene -> { }).told(new Flying((x, z) -> 0, "0,-40,0,70",
                        new KeptOut(setting), walking))).run();
    }
}
