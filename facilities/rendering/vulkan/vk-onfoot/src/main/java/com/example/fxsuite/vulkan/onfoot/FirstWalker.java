package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.walk.Standing;

import java.util.Locale;
import java.util.Optional;

/**
 * The core's first walker as a walk engine: the one that finds what it stands on and what it meets by the shapes of
 * the core's own things, in a {@link Stage} of them, and knows nothing of sub-worlds. Its jets are the flight's, as
 * every walk engine's are here, and it has the figure only off them. It climbs nothing, its jump is its own, and it
 * walks, runs and steps as a figure of full size does whatever size it is.
 */
public final class FirstWalker implements WalkEngine {

    /** How long Ctrl has sunk the figure no further before it lands, in seconds. */
    private static final double SETTLED = 0.1;

    private final Setting setting;
    private final Stage stage;
    private boolean jets = true;
    private double size = 1;
    /** Whether the walker is to be set down afresh, where the figure is, before its next tick. */
    private boolean afresh = true;
    private double sunk;

    /** The first walker going about in {@code stage}, which holds the things {@code setting} does. */
    public FirstWalker(final Setting setting, final Stage stage) {
        this.setting = setting;
        this.stage = stage;
    }

    @Override
    public Optional<Aloft> walked(final Aloft before, final Step told, final double seconds) {
        if (told.flies()) {
            jets = !jets;
            afresh = true;
        } else if (jets) {
            // sunk as far as the flight goes, it lands
            sunk = told.held().contains("CONTROL") && before.going().y() == 0 ? sunk + seconds : 0;
            jets = sunk < SETTLED;
            afresh = true;
        }
        if (jets) {
            return Optional.empty();
        }
        sunk = 0;
        // made another size, it is set down again at that size
        afresh = afresh || size != setting.scale();
        if (afresh) {
            size = setting.scale();
            stage.sized(new Biped().scaled(size));
            stage.set(new Spot(before.feet().x(), before.feet().y(), before.feet().z()), before.yaw());
            afresh = false;
        }
        final Standing now = stage.ticked(new Keyed(told.held(), told.pressed()).wish(told.turn()));
        return Optional.of(new Aloft(new Vec3(now.feet().across(), now.feet().up(), now.feet().along()), now.yaw(),
                new Vec3(now.going().across(), now.going().up(), now.going().along()), before.gear(), 0));
    }

    @Override
    public boolean afoot() {
        return doing() == Doing.ON_ITS_FEET;
    }

    @Override
    public double rise(final double across, final double along) {
        // its own footwork sets each foot down, in a posture a flight does not draw
        return 0;
    }

    @Override
    public double strode() {
        return stage.set() ? stage.standing().stride() : 0;
    }

    @Override
    public String name() {
        return "the core's first walker: by shapes";
    }

    @Override
    public Doing doing() {
        if (jets) {
            return Doing.ON_ITS_JETS;
        }
        return !afresh && stage.standing().afoot() ? Doing.ON_ITS_FEET : Doing.FALLING;
    }

    @Override
    public void dropped() {
        jets = false;
        afresh = true;
    }

    @Override
    public void left() {
        jets = true;
        afresh = true;
    }

    @Override
    public void jumping(final double speed) {
        // how hard it jumps is the walker's own, and is not asked of it here
    }

    @Override
    public String said() {
        return switch (doing()) {
            case ON_ITS_JETS -> "The one flown is on its jets (F turns them off; Ctrl held at the lowest it goes"
                    + " lands)";
            case ON_ITS_FEET -> String.format(Locale.ENGLISH, "The one flown is on its feet on %s, %.1f cm high, by the"
                    + " core's first walker", stage.standing().on().orElse("nothing"), stage.standing().feet().up());
            default -> "The one flown is in the air, by the core's first walker";
        };
    }
}
