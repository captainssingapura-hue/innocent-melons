package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Grounding;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Afoot;
import melons.innocent.core.subworld.Grounds;
import melons.innocent.core.subworld.InTheOpen;
import melons.innocent.core.subworld.Pacing;
import melons.innocent.core.subworld.Room;
import melons.innocent.core.subworld.Trod;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.physics.existences.Pairing;
import melons.innocent.physics.existences.SubEngines;
import melons.innocent.physics.existences.SubWorlds;

import java.util.Map;
import java.util.Optional;

/**
 * The town's figure on its feet. Sunk on its jets to within reach of a surface an engine is bound to walk on, it
 * lands and walks: W, S, A and D take it ahead, back and sideways, at a run unless Shift is held, and the mouse
 * turns it. Space takes it off again. What walks it is the engine bound to the kind of sub-world its surface's
 * provider belongs to, paired with walking; one pair is bound, the open ground with walking, so it walks the ground
 * and the streets and lands on nothing else. Whether there is room for it is asked as a flight asks, of the town's
 * index by the pair of kinds.
 */
final class OnFoot implements Grounding {

    /** How fast it walks and runs at full size, in centimetres a second, and how high a step it takes. */
    private static final double WALKS = 320;
    private static final double RUNS = 760;
    private static final double STEPS = 20;
    /** From how far over a surface it lands when sunk toward it, and how far it drops from an edge at once. */
    private static final double REACH = 60;
    private static final double DROPS = 60;

    private final Indexed indexed;
    private final Grounds grounds;
    private final Afoot afoot;
    private Optional<Walkable> on = Optional.empty();
    private Afoot.Came came = Afoot.Came.KEPT;
    private double strode;

    OnFoot(final Indexed indexed) {
        this.indexed = indexed;
        this.grounds = new Grounds(indexed.surfaces(), new Pairing(new SubWorlds().tree(), new SubEngines().tree()),
                Map.of(new Pairing.Pair(new SubWorlds.GenericOpenGround(), new SubEngines.GenericWalking()),
                        new InTheOpen()), new SubEngines.GenericWalking());
        this.afoot = new Afoot(grounds, DROPS);
    }

    @Override
    public Optional<Aloft> walked(final Aloft before, final Step told, final double seconds) {
        final Spot feet = new Spot(before.feet().x(), before.feet().y(), before.feet().z());
        final double scale = indexed.scale();
        final Pacing.Figure figure = new Pacing.Figure(indexed.wide(), indexed.tall(), STEPS * scale);
        final Room room = box -> indexed.barring(box).isEmpty();
        if (on.isEmpty()) {
            return landed(before, told, feet, figure, room);
        }
        if (told.held().contains("SPACE")) {
            on = Optional.empty();
            return Optional.empty();
        }
        final double yaw = before.yaw() + told.turn();
        final double turned = Math.toRadians(yaw);
        final double pace = (told.held().contains("SHIFT") ? WALKS : RUNS) * scale;
        final double ahead = held(told, "W") - held(told, "S");
        final double aside = held(told, "D") - held(told, "A");
        final double asked = Math.max(1, Math.hypot(ahead, aside));
        final Spot wanted = new Spot(Math.sin(turned) * ahead + Math.cos(turned) * aside, 0,
                Math.cos(turned) * ahead - Math.sin(turned) * aside).times(pace / asked);
        final Afoot.Stood stood = afoot.stepped(new Trod(feet, new Spot(before.going().x(), 0, before.going().z())),
                on.get(), new Pacing.Asked(wanted), figure, room, seconds);
        strode += stood.trod().feet().minus(feet).length();
        on = Optional.of(stood.on());
        came = stood.came();
        return Optional.of(at(stood.trod(), yaw, before));
    }

    /** Sunk toward a surface it can walk on and within reach of it, with room there, it lands; else it flies on. */
    private Optional<Aloft> landed(final Aloft before, final Step told, final Spot feet, final Pacing.Figure figure,
                                   final Room room) {
        if (!told.held().contains("CONTROL")) {
            return Optional.empty();
        }
        final Optional<Grounds.Landed> under = grounds.under(feet, 0, REACH);
        if (under.isEmpty()) {
            return Optional.empty();
        }
        final Spot down = new Spot(feet.across(), under.get().footing().high(), feet.along());
        if (!room.clear(figure.box(down))) {
            return Optional.empty();
        }
        on = Optional.of(under.get().on());
        came = Afoot.Came.LANDED_ON;
        return Optional.of(at(new Trod(down), before.yaw() + told.turn(), before));
    }

    private Aloft at(final Trod trod, final double yaw, final Aloft before) {
        return new Aloft(new Vec3(trod.feet().across(), trod.feet().up(), trod.feet().along()), yaw,
                new Vec3(trod.going().across(), 0, trod.going().along()), before.gear(), 0);
    }

    private double held(final Step told, final String key) {
        return told.held().contains(key) ? 1 : 0;
    }

    @Override
    public boolean afoot() {
        return on.isPresent();
    }

    @Override
    public double strode() {
        return strode;
    }

    /** What the figure is doing, said in a line. */
    String said() {
        if (on.isEmpty()) {
            return "The one flown is on its jets; sunk to the ground or a street with Ctrl, it lands and walks";
        }
        final String engine = grounds.pacing(on.get()).map(pacing -> pacing.getClass().getSimpleName())
                .orElse("none");
        return "The one flown is on its feet on " + on.get().provider() + ", a " + on.get().world().name()
                + ", walked by " + engine + "; its last step: " + came + "; Space takes it off";
    }
}
