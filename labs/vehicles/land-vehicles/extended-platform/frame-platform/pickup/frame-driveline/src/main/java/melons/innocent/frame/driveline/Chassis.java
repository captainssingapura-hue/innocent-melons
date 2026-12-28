package melons.innocent.frame.driveline;

import melons.innocent.frame.model.MadeChassis;
import melons.innocent.frame.pickup.axles.RollingFrame;
import melons.innocent.frame.pickup.axles.SprungOn;
import melons.innocent.frame.pickup.model.FrameSoFar;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Overlapping;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A pickup's chassis as it is chosen: its frame, light or heavy, its engine and what its rear stands on. Any of each
 * that its size is offered with ({@link Offered}) goes with any of the others; the frame's rear is made for the axle
 * the springs come with.
 *
 * @param frame   the frame, made for that axle whichever it was said for
 * @param engine  its engine
 * @param springs what its rear stands on
 */
public record Chassis(PickupFrame frame, PickupEngine engine, SprungOn springs) {

    /** How finely parts in each other are looked for, and how much of it is none, in cubic centimetres. */
    private static final double FINE = 0.25;
    private static final double NONE = 0.05;
    /**
     * What runs a little into what without being joined to it, and by how much at most: three pairs in the independent
     * rear's welded subframe, with either engine the same.
     */
    private static final Map<String, Double> LET_IN = Map.of("rear differential in tube cross member", 14.0,
            "tube cross member in upper rear link clevis", 6.0, "front subframe mount in tube cross member", 3.0);

    public Chassis {
        final Offered offered = new Offered(frame.size());
        if (!offered.engines().contains(engine) || !offered.springs().contains(springs)) {
            throw new IllegalArgumentException("the " + frame.size().title() + " is not made with a " + engine.title()
                    + " and " + springs.title());
        }
        frame = frame.on(springs.axle());
    }

    /**
     * It made: how its parts are joined, and them put together.
     *
     * @param chassis   what it was made as
     * @param platform  how its parts are joined
     * @param assembled them put together: the ground at nought, and the front axle's line at nought along
     */
    public record Made(Chassis chassis, Platform platform, Assembled assembled) implements MadeChassis {

        @Override
        public String title() {
            return chassis.frame().size().title().toLowerCase(Locale.ROOT);
        }

        @Override
        public PickupFrame frame() {
            return chassis.frame();
        }

        @Override
        public FrameSoFar ladder() {
            return new FrameSoFar(frame());
        }

        @Override
        public List<Overlapping.Pair> overlaps() {
            return new Overlapping(platform, assembled, FINE).found(NONE).stream()
                    .filter(p -> !chassis.known(p)).toList();
        }
    }

    /** With what drives it in it. */
    public DrivenPickup driven() {
        final RollingFrame rolling = springs.under(frame);
        return switch (frame.size()) {
            case LIGHT -> new DrivenFrame(rolling, engine.figures());
            case HEAVY -> new HeavyDriven(rolling, engine.figures());
        };
    }

    /** It made. */
    public Made made() {
        final Platform platform = driven().platform();
        return new Made(this, platform, new FrameSoFar(frame).stood(platform));
    }

    /** Whether a pair is as it should be: both inside the engine, whose own tests see to them, or one let in. */
    private boolean known(final Overlapping.Pair pair) {
        final Part one = pair.one().part();
        final Part other = pair.other().part();
        return inside(one) && inside(other) || pair.volume() <= Math.max(
                LET_IN.getOrDefault(one.name() + " in " + other.name(), 0.0),
                LET_IN.getOrDefault(other.name() + " in " + one.name(), 0.0));
    }

    /** Whether {@code part} is the engine's own, and not the oil pan, which is this frame's. */
    private boolean inside(final Part part) {
        final String own = engine.figures().name() + " ";
        return part.name().startsWith(own) && !part.name().equals(own + "oil pan");
    }
}
