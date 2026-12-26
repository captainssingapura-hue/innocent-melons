package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.grounds.core.PitchSize;
import melons.innocent.testkit.umbrella.AtWork;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * A flight and a walk over a football pitch of whatever size is said, in metres: {@code -Dpitch.length=} (105),
 * {@code -Dpitch.width=} (68) and {@code -Dpitch.margin=} (4); with a small one beside it, standing on the ground to
 * show the layers a pitch is laid in. As the bot or, with {@code -Dpitch.figure=dog}, the robot dog.
 */
public final class PitchWalk {

    private PitchWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Laid laid = new Laid(new PitchSize(Double.parseDouble(System.getProperty("pitch.length", "105")) * 100,
                Double.parseDouble(System.getProperty("pitch.width", "68")) * 100,
                Double.parseDouble(System.getProperty("pitch.margin", "4")) * 100));
        // no level ground is taken for granted: what is walked on is the yard, a thing of the scene
        final InScene setting = new InScene(laid.scene(), false);
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        new Walk("A football pitch: a box of ground laid in layers, its lines and goals fitted to its size",
                (card, look) -> new PitchPlace(card, look, laid, Optional.of(walking)),
                new AtWork(setting, walking, scene -> { }).told(new Flying(new Underneath(setting, -600), "0,-5,0,12",
                        new KeptOut(setting), walking))).run();
    }
}
