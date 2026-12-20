package melons.innocent.grounds.works;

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
 * The walk over a base: its land with whatever is composed on it, each building on its groundwork, as one scene
 * gone about on foot and on the wing; the land's edge, its peaks' signs and the ways its groundwork is shown in the
 * walk's window. Every map is opened by this and by nothing of its own.
 */
public record BaseWalk(Base base) {

    public void walked() throws IOException {
        final Shown shown = new Shown(new Sited(base.natural(), base.kinds(), base.composed(), base.lettings(),
                base.furniture()));
        final InScene setting = new InScene(shown.scenes().get(shown.first()), false);
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        new Walk(base.title(), (card, look) -> new WorksPlace(card, look, shown, setting, Optional.of(walking),
                Optional.of(base.said()), base.called()), new AtWork(setting, walking, scene -> { }).told(
                        new Flying(base.over().apply(new Underneath(setting, -30_000)), base.start(), new KeptOut(
                                setting), walking))).run();
    }
}
