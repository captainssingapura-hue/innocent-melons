package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Standard;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Shader;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Orbit;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.testkit.umbrella.AtWork;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Whoever comes near a tower does not wait for its lifts: the slow part, their looks, was done at the start. */
@Tag("slow")
class LiftsLoadedTest {

    @Test
    void nothingIsCompiledWhenATowersLiftsCome() {
        final List<Shader> compiled = new ArrayList<>();
        final Town town = new Town();
        final TownScene made = new TownScene(town);
        final InScene setting = new InScene(made.scene());
        final TownLifts lifts = new TownLifts(town, AtWork.FIGURE);
        try (Card card = new Card(shader -> {
            compiled.add(shader);
            return new Standard().compiled(shader);
        })) {
            final Laid laid = new Laid().asking(card.rays());
            try (TownPlace place = new TownPlace(card, laid, made, setting, new Group(new KeptOut(setting), 1),
                    new Engines(setting, List.of(new SurfaceWalk(setting))), lifts)) {
                final int atTheStart = compiled.size();
                final long unlike = town.designs().stream().filter(design -> !design.structure().wells().isEmpty())
                        .count();
                assertTrue(unlike > 80, "many towers, each with lifts of its own");
                for (final String name : List.of("Republic Plaza", "SGX Centre 1", "MBFC Tower 2")) {
                    final Housing.Block block = town.housing().stream().filter(one -> one.name().equals(name))
                            .findFirst().orElseThrow();
                    final Frame there = new Frame(made.stands(block).at());
                    final Changes changes = setting.scene().changes();
                    if (setting.scene().things().containsKey(AtWork.FIGURE)) {
                        changes.moved(AtWork.FIGURE, there);
                    } else {
                        changes.rooted(AtWork.FIGURE, new Plain(new Bounds(new Spot(0, 90, 0), 30)), there);
                    }
                    setting.become(changes.scene());
                    setting.become(lifts.near(setting.scene()));
                    assertTrue(lifts.in(block), name);
                    final long began = System.nanoTime();
                    place.readied(new Orbit(new Vec3(0, 0, 0), 30, 55, 140_000).camera(48, 10));
                    System.out.printf("TOWN %s: %.0f ms%n", name, (System.nanoTime() - began) / 1e6);
                }
                assertEquals(atTheStart, compiled.size(), "nothing more was compiled");
            }
        }
    }
}
