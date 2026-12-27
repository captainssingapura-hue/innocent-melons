package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import com.example.fxsuite.vulkan.shade.Laid;
import melons.innocent.figures.walked.Picked;
import melons.innocent.testkit.Stepping;
import melons.innocent.core.scene.Scene;
import melons.innocent.testkit.umbrella.AtWork;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/**
 * The walk over a base: its land with whatever is composed on it, each building on its groundwork, as one scene
 * gone about on foot and on the wing; the land's edge and its peaks' signs in the walk's window. Every map is opened by
 * this and by nothing of its own. Its figure is the walks' bot unless {@code -Dfigure=shelled} or {@code framed}
 * says one of the Life unit's robots, walking by a simple gait whose feet are not planted.
 *
 * @param base    the base
 * @param besides what stands on its land besides what is composed on it
 */
public record BaseWalk(Base base, List<Besides> besides) {

    public BaseWalk {
        besides = List.copyOf(besides);
    }

    /** A base with nothing on it but what is composed. */
    public BaseWalk(final Base base) {
        this(base, List.of());
    }

    public void walked() throws IOException {
        outing().run();
    }

    /** The walk made ready to go, with nothing beside it. */
    public Outing outing() {
        return new Outing(walk());
    }

    /** The walk made ready to go, what it opens put on the card by {@code placing} and not by the usual place. */
    public Outing outing(final Function<Opened, BiFunction<Card, Laid, Place>> placing) {
        return new Outing(walk(roamer -> roamer, placing));
    }

    /** The walk, not yet begun: for whoever opens it beside something else, or is to stop it. */
    public Walk walk() {
        return walk(roamer -> roamer);
    }

    /** The same with {@code window} beside it, told where the figure is; unless it is filmed, which has no windows. */
    public Outing outing(final Window window) {
        return System.getProperty("bench.film", "").isBlank() ? new Outing(walk(roamer -> new Stepping(roamer,
                new Telling(window)::stepped)), Optional.of(window)) : outing();
    }

    /** Tells a window where the figure is: each step, but how high what is under it is only every few. */
    private static final class Telling {

        /** How many steps go by from one look at what is under the figure to the next: a look takes a while. */
        private static final int EVERY = 12;

        private final Window window;
        private int steps;
        private double on;

        Telling(final Window window) {
            this.window = window;
        }

        void stepped(final Step step, final Roaming going) {
            if (steps++ % EVERY == 0) {
                on = going.foot(1).y();
            }
            going.motion().ifPresent(motion -> window.told(motion.at(), on, going.yaw(1)));
        }
    }

    /** All of it, opened and with no window. */
    public Opened opened() {
        return new Opened(base, besides);
    }

    private Walk walk(final UnaryOperator<Roamer> with) {
        return walk(with, opened -> opened::place);
    }

    private Walk walk(final UnaryOperator<Roamer> with,
                      final Function<Opened, BiFunction<Card, Laid, Place>> placing) {
        final Opened opened = opened();
        final InScene setting = opened.setting();
        final Engines walking = opened.walking();
        // a figure that draws itself holds itself at rest too: the engines are told one is worn
        walking.worn(new Picked(System.getProperty("figure", "bot")).flier().isPresent() ? 1 : 0);
        final Roamer roamer = with.apply(new AtWork(setting, walking, scene -> { }, Map::of, (scene, seconds) -> {
            Scene now = scene;
            for (final Besides one : besides) {
                now = one.ticked(now, seconds);
            }
            return now;
        }).told(new Flying(base.over().apply(
                new Underneath(setting, -30_000)), base.start(), new KeptOut(setting), walking,
                new Picked(System.getProperty("figure", "bot")).flier())));
        return new Walk(base.title(), placing.apply(opened), roamer);
    }
}
