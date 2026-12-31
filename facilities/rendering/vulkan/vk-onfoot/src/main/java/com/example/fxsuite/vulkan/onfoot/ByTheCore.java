package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.bench.Afoot;
import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * A walk whose figure goes by the core: the core's walker, stepped by the walking engine with the world it is in,
 * in place of the old engine's avatar. It begins where the run says by {@code -Dbench.at=x,z,yaw}, in metres and
 * degrees, at the middle facing ahead unless said; and is drawn as the bot the run names by {@code -Dbench.bot=}.
 *
 * <p>A walk may be handed its own figure, one that draws itself ({@link OwnFigure}), made afresh for each run:
 * its walker is then as big as that figure and those who walk with it are bots still.
 *
 * @param staging what makes the world the walker goes in, for each run
 * @param own     its own figure, made for each run; none, where the bot is its figure
 */
public record ByTheCore(Supplier<Stage> staging, Supplier<Optional<OwnFigure>> own) implements Roamer {

    private static final double METRE = 100;

    /** A walk of any place of boxes on level ground, whose blocks are handed to the core. */
    public ByTheCore() {
        this(OnBlocks::new);
    }

    /** A walk whose world is made by {@code staging}, its figure the bot. */
    public ByTheCore(final Supplier<Stage> staging) {
        this(staging, Optional::empty);
    }

    @Override
    public Roaming roaming(final Source source, final Optional<Keeping> keeping, final Skies skies) {
        final String[] numbers = System.getProperty("bench.at", "0,0,0").split(",");
        if (numbers.length < 3) {
            throw new IllegalArgumentException("a walk starts so far across and along, in metres, and so far round,"
                    + " in degrees: " + System.getProperty("bench.at"));
        }
        return new Walked(source, keeping, skies, staging.get(),
                new Bot(new Afoot.Said(System.getProperty("bench.bot", "man")).build()),
                new Spot(Double.parseDouble(numbers[0].trim()) * METRE, 0,
                        Double.parseDouble(numbers[1].trim()) * METRE), Double.parseDouble(numbers[2].trim()),
                new Held().kinds(), own.get());
    }

    @Override
    public List<String> keys() {
        return List.of("In the card's window, walking by the core's own engine:",
                "  mouse: turn, and look up or down (Esc stops the game and lets it go)", "  W, S: ahead and back",
                        "  A, D: sideways",
                "  Shift: walk, not run", "  Space: hold to gather a jump, let go to leap; a tap is a hop",
                "  in the air: the keys reach its feet a little, and bend nothing",
                "  Q, E: swing the view round; C: back behind", "  scroll: nearer or further",
                "  F: jets on and off, a held hover; flying, Space climbs and Ctrl sinks,",
                "    Shift goes at a quarter, and Shift with the up or down arrow shifts a gear",
                "  M: the next way of going on foot: a walk, the quick march (qibu), the parade step",
                "    (zhengbu), the British quick march, the British slow march; -Dbench.gait= begins in one",
                "  -Dbench.test= says what it is tried with: few (four figures abreast: bare hands, a sword,",
                "    a melon, the gun's legs), single (one figure, -Dbench.figure=bare, sword, melon or gun,",
                "    with melons and small boxes loose) or crowd (-Dbench.crowd= figures in ranks, 24 unless said)",
                "  -Dbench.holds=sword, melon or gun puts one in its hands (sword+melon, both)",
                "  no sound yet: the old avatar has it, by -Dbench.avatar=old");
    }
}
