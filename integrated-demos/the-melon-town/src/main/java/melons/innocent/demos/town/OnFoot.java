package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Grounding;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Afoot;
import melons.innocent.core.subworld.Footing;
import melons.innocent.core.subworld.Grounds;
import melons.innocent.core.subworld.OnFloor;
import melons.innocent.core.subworld.OnSmooth;
import melons.innocent.core.subworld.Pacing;
import melons.innocent.core.subworld.Rooms;
import melons.innocent.core.subworld.Trod;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.physics.existences.Pairing;
import melons.innocent.physics.existences.SubEngines;
import melons.innocent.physics.existences.SubWorlds;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * The town's figure on its feet. Sunk on its jets to within reach of a surface an engine is bound to walk on, it
 * lands and walks: W, S, A and D take it ahead, back and sideways, at a run unless Shift is held, and the mouse
 * turns it. Space takes it off again. What walks it is the engine bound to the kind of sub-world its surface's
 * provider belongs to, paired with walking. The ground, the streets with their kerbs and the elevated road are all
 * declared open, smooth surfaces, so one engine is bound for all three kinds. Each tick, what is within the
 * figure's reach is found once, by the ten-metre mesh and the metre mesh and then finely of each sub-world named,
 * and the engine asks only that. A thing lower than a share of the figure's height is walked over.
 */
final class OnFoot implements Grounding {

    /** How fast it walks and runs at full size, in centimetres a second. */
    private static final double WALKS = 320;
    private static final double RUNS = 760;
    /** How high a thing it walks over, and how far up it goes onto a surface beside its own, of its height. */
    private static final double OVER = 0.16;
    /** From how far over a surface it lands when sunk toward it, and how far down it goes from an edge. */
    private static final double REACH = 60;
    private static final double DROPS = 60;

    private final Indexed indexed;
    private final List<Walkable> open;
    private final Pairing pairing;
    private final Map<Pairing.Pair, Pacing> bound;
    private Grounds grounds;
    private Optional<Walkable> on = Optional.empty();
    private Afoot.Came came = Afoot.Came.KEPT;
    private Footing footing = new Footing(0, 1);
    private String near = "";
    private double strode;

    OnFoot(final Indexed indexed) {
        this.indexed = indexed;
        final Pacing smooth = new OnSmooth();
        this.open = indexed.surfaces();
        this.pairing = new Pairing(new SubWorlds().tree(), new SubEngines().tree());
        final SubEngines.GenericWalking walking = new SubEngines.GenericWalking();
        this.bound =
                Map.of(new Pairing.Pair(new SubWorlds.GenericOpenGround(), walking), smooth,
                        new Pairing.Pair(new SubWorlds.GenericRoad(), walking), smooth,
                        new Pairing.Pair(new SubWorlds.GenericElevatedRoad(), walking), smooth,
                        new Pairing.Pair(new SubWorlds.GenericBuilding(), walking), new OnFloor());
        this.grounds = new Grounds(open, pairing, bound, walking);
    }

    @Override
    public Optional<Aloft> walked(final Aloft before, final Step told, final double seconds) {
        final Spot feet = new Spot(before.feet().x(), before.feet().y(), before.feet().z());
        final double scale = indexed.scale();
        final Pacing.Figure figure = new Pacing.Figure(indexed.wide(), indexed.tall(), indexed.tall() * OVER);
        final double pace = (told.held().contains("SHIFT") ? WALKS : RUNS) * scale;
        // all it could reach this tick, going as fast as it can: found once, in stages
        final Rooms.Near around = indexed.around(figure.perimeter(feet, RUNS * scale * seconds));
        near = "within its reach the 10 m mesh names " + around.coarse() + ", the 1 m mesh " + around.fine().size()
                + ", and " + around.finely() + " asked finely";
        // the surfaces there are for this tick: those of the open, and the floors of each block within reach
        final List<Walkable> surfaces = new ArrayList<>(open);
        surfaces.addAll(indexed.floors(around.fine()));
        grounds = new Grounds(surfaces, pairing, bound, new SubEngines.GenericWalking());
        if (on.isEmpty()) {
            return landed(before, told, feet, figure, around);
        }
        if (told.held().contains("SPACE")) {
            on = Optional.empty();
            return Optional.empty();
        }
        final double yaw = before.yaw() + told.turn();
        final double turned = Math.toRadians(yaw);
        final double ahead = held(told, "W") - held(told, "S");
        final double aside = held(told, "D") - held(told, "A");
        final double asked = Math.max(1, Math.hypot(ahead, aside));
        final Spot wanted = new Spot(Math.sin(turned) * ahead + Math.cos(turned) * aside, 0,
                Math.cos(turned) * ahead - Math.sin(turned) * aside).times(pace / asked);
        final Afoot.Stood stood = new Afoot(grounds, DROPS).stepped(new Trod(feet, new Spot(before.going().x(), 0, before.going().z())),
                on.get(), new Pacing.Asked(wanted), figure, around.room(), seconds);
        strode += Math.hypot(stood.trod().feet().across() - feet.across(), stood.trod().feet().along() - feet.along());
        on = Optional.of(stood.on());
        came = stood.came();
        footing = stood.footing();
        return Optional.of(at(stood.trod(), yaw, before));
    }

    /** Sunk toward a surface it can walk on and within reach of it, with room there, it lands; else it flies on. */
    private Optional<Aloft> landed(final Aloft before, final Step told, final Spot feet, final Pacing.Figure figure,
                                   final Rooms.Near around) {
        if (!told.held().contains("CONTROL")) {
            return Optional.empty();
        }
        final Optional<Grounds.Landed> under = grounds.under(feet, 0, REACH);
        if (under.isEmpty()) {
            return Optional.empty();
        }
        final Spot down = new Spot(feet.across(), under.get().footing().high(), feet.along());
        if (!around.room().clear(figure.box(down))) {
            return Optional.empty();
        }
        on = Optional.of(under.get().on());
        footing = under.get().footing();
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
    public double rise(final double across, final double along) {
        final double step = indexed.tall() * OVER;
        return grounds.under(new Spot(across, footing.high(), along), step, step)
                .map(under -> under.footing().high() - footing.high()).orElse(0.0);
    }

    @Override
    public double strode() {
        return strode;
    }

    /** What the figure is doing, said in two lines. */
    String said() {
        if (on.isEmpty()) {
            return "The one flown is on its jets; sunk with Ctrl to the ground, a street or the elevated road, it"
                    + " lands and walks; " + near;
        }
        final String engine = grounds.pacing(on.get()).map(pacing -> pacing.getClass().getSimpleName())
                .orElse("none");
        return "The one flown is on its feet on " + on.get().provider() + ", a " + on.get().world().name()
                + ", walked by " + engine + "; its last step: " + came + "; Space takes it off"
                + System.lineSeparator() + String.format(Locale.ENGLISH, "The surface there is %.1f cm high and"
                        + " faces %.3f, %.3f, %.3f; ", footing.high(), footing.faces().across(),
                footing.faces().up(), footing.faces().along()) + near;
    }
}
