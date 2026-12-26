package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.lifts.spec.Well;
import melons.innocent.testkit.umbrella.AtWork;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The town's lifts: there where the figure is and nowhere else, and one ridden by keys alone. */
@Tag("slow")
class LiftsRiddenTest {

    private static final double TICK = 1.0 / 120;

    private final Town town = new Town();
    private final TownScene made = new TownScene(town);
    private final InScene setting = new InScene(made.scene());
    private final TownLifts lifts = made();

    private TownLifts made() {
        return new TownLifts(town, AtWork.FIGURE);
    }

    /** As the town's walk has it, but with no window. */
    private Roaming going(final Spot from, final double yaw, final String script) {
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting)));
        final KeptOut kept = new KeptOut(setting);
        final String at = String.format(Locale.ENGLISH, "%.2f,%.2f,%.0f,0.1", from.across() / 100, from.along() / 100,
                yaw);
        return new AtWork(setting, engines, scene -> setting.become(lifts.near(scene)), lifts::motions).told(
                new Grouped(new Flying((x, z) -> 0, at, kept, engines), new Group(kept, 1))).roaming(
                new Scripted(script), Optional.empty(), new Skies(new Asked(0)));
    }

    @Test
    void aLiftOfRepublicPlazaIsRiddenToItsSixtiethFloorInTheTown() {
        final Housing.Block plaza = town.housing().stream().filter(block -> block.name().equals("Republic Plaza"))
                .findFirst().orElseThrow();
        final Well well = town.designs().get(plaza.design()).structure().wells().getLast();
        final double across = -(well.bank().cars() - 1) / 2.0 * 295;
        final Frame stands = made.stands(plaza).with(new Frame(new Spot(well.across(), 0, well.along()),
                well.turned()));
        final Roaming going = going(stands.outward(new Spot(across, 0, well.bank().shaft().deep() / 2 + well.wall()
                + 90)), well.turned() + plaza.built().turned() + 180, "CONTROL:0.6;T;:2.5;SHIFT+W:0.8;:0.3;T;:0.2;SIX;"
                + ":0.1;ZERO;:0.2;T;@180:1;:7;W:50;:0.5");
        while (!going.over()) {
            going.stepped(TICK);
        }
        final double sixtieth = well.bank().landings().stream().filter(at -> at.name().equals("60")).findFirst()
                .orElseThrow().high();
        assertEquals(sixtieth + made.stands(plaza).at().up(), going.motion().orElseThrow().at().up(), 0.01);
        assertEquals("Republic Plaza", setting.scene().thing(AtWork.FIGURE).attached().on().orElseThrow().thing());
    }

    @Test
    void whoeverGoesThroughTheTownHasTheLiftsOfWhatIsNearAndOfNothingElse() {
        final Roaming going = going(new Spot(11_230, 0, -48_000), 0, "SPACE:1;SHIFT+UP;SHIFT+UP;W:45");
        int most = 0;
        while (!going.over()) {
            going.stepped(TICK);
            most = Math.max(most, lifts.motions().size());
        }
        assertTrue(most > 0);
        for (final String lift : lifts.motions().keySet()) {
            assertTrue(setting.scene().things().containsKey(lift), lift);
        }
        final long there = setting.scene().things().keySet().stream().filter(name -> name.contains(", bank ")
                || name.contains(", the lift")).filter(name -> town.housing().stream().noneMatch(block -> block.name()
                .equals(name))).count();
        assertEquals(lifts.motions().size(), there, "and no other");
        assertTrue(setting.scene().frame(new Path(AtWork.FIGURE)).at().along() > 0, "it has gone far");
    }
}
