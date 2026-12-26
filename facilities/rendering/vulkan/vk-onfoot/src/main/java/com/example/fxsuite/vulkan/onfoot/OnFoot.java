package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Afoot;
import melons.innocent.core.subworld.Auto;
import melons.innocent.core.subworld.Descent;
import melons.innocent.core.subworld.Fell;
import melons.innocent.core.subworld.Footing;
import melons.innocent.core.subworld.FreeFall;
import melons.innocent.core.subworld.Grounds;
import melons.innocent.core.subworld.Leap;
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
 * A figure off its jets: on its feet, or in free fall. It is one of three ways at any step, and a small
 * engine of its own moves it in each: on its jets, the flight; on its feet, the walking engine bound to the kind of
 * sub-world its surface's provider belongs to; in the air with its jets off, free fall.
 *
 * <ul>
 * <li>F turns the jets on and off: on, it flies from where it is; off in the air, it falls.</li>
 * <li>On its jets, sunk with Ctrl to within reach of a surface it can walk on, it lands and its jets go off.</li>
 * <li>On its feet W, S, A and D take it ahead, back and sideways, at a run unless Shift is held, and the mouse turns
 * it. Space jumps: let go at once a hop, held to gather a full jump. Walked off an edge with nothing to step down
 * onto, it falls.</li>
 * <li>Falling, it comes down onto whatever surface under it an engine is bound to walk on.</li>
 * </ul>
 *
 * <p>Each tick, what is within the figure's reach is found once, by the ten-metre mesh and the metre mesh and then
 * finely of each sub-world named; every engine asks only that.
 */
public final class OnFoot implements WalkEngine {

    /** How fast it walks and runs at full size, in centimetres a second. */
    private static final double WALKS = 320;
    private static final double RUNS = 760;
    /** How high a thing it walks over, and how far up it goes onto a surface beside its own, of its height. */
    private static final double OVER = 0.16;
    /** From how far over a surface it lands when sunk toward it, and how far down it steps from an edge. */
    private static final double REACH = 60;
    private static final double DROPS = 60;
    /** How hard the ground pulls, in centimetres a second each second: the Earth's. */
    private static final double PULL = 981;
    /** Gone on less than this share of what it was asked, it is taken as held by what is in its way. */
    private static final double HELD = 0.3;

    private final Setting setting;
    private final List<Walkable> open;
    private final Pairing pairing;
    private final Map<Pairing.Pair, Pacing> bound;
    private final Leap leap = new Leap();
    private final Auto auto = new Auto();
    private Optional<Auto.Begun> climb = Optional.empty();
    private Grounds grounds;
    private Doing way = Doing.ON_ITS_JETS;
    private Optional<Walkable> on = Optional.empty();
    private Afoot.Came came = Afoot.Came.KEPT;
    private Footing footing = new Footing(0, 1);
    private String near = "";
    private double strode;
    private double gathered;
    private double jumps = 400;

    /** Afoot in {@code setting}, on its jets to begin with. */
    public OnFoot(final Setting setting) {
        this.setting = setting;
        final Pacing smooth = new OnSmooth();
        this.open = setting.surfaces();
        this.pairing = new Pairing(new SubWorlds().tree(), new SubEngines().tree());
        final SubEngines.GenericWalking walking = new SubEngines.GenericWalking();
        this.bound = Map.of(new Pairing.Pair(new SubWorlds.GenericOpenGround(), walking), smooth,
                new Pairing.Pair(new SubWorlds.GenericRoad(), walking), smooth,
                new Pairing.Pair(new SubWorlds.GenericElevatedRoad(), walking), smooth,
                new Pairing.Pair(new SubWorlds.GenericBuilding(), walking), new OnFloor());
        this.grounds = new Grounds(open, pairing, bound, walking);
    }

    @Override
    public void jumping(final double speed) {
        jumps = speed;
    }

    @Override
    public Optional<Aloft> walked(final Aloft before, final Step told, final double seconds) {
        final Spot feet = new Spot(before.feet().x(), before.feet().y(), before.feet().z());
        final double scale = setting.scale();
        final Pacing.Figure figure = new Pacing.Figure(setting.wide(), setting.tall(), setting.tall() * OVER);
        // all it could reach this tick, as fast as it goes or could run: found once, in stages
        final double reach = Math.max(RUNS * scale, Math.abs(before.going().y())) * seconds;
        final Rooms.Near around = setting.around(figure.perimeter(feet, reach));
        near = "within its reach the 10 m mesh names " + around.coarse() + ", the 1 m mesh " + around.fine().size()
                + ", and " + around.finely() + " asked finely";
        // the surfaces there are for this tick: those of the open, and the floors of each block within reach
        final List<Walkable> surfaces = new ArrayList<>(open);
        surfaces.addAll(setting.within(around.fine()));
        grounds = new Grounds(surfaces, pairing, bound, new SubEngines.GenericWalking());
        final double yaw = before.yaw() + told.turn();
        if (told.flies()) {
            // the jets on, from wherever it is; or off, and it falls from where it flies
            final boolean flew = way == Doing.ON_ITS_JETS;
            way = flew ? Doing.FALLING : Doing.ON_ITS_JETS;
            on = Optional.empty();
            gathered = 0;
            climb = Optional.empty();
            return flew ? fallen(new Fell(feet, going(before)), yaw, before, figure, around, seconds)
                    : Optional.empty();
        }
        return switch (way) {
            case ON_ITS_JETS -> landed(before, told, feet, figure, around);
            case FALLING -> fallen(new Fell(feet, going(before)), yaw, before, figure, around, seconds);
            case ON_ITS_FEET -> trodden(before, told, yaw, figure, around, seconds);
            case CLIMBING -> climbed(yaw, before, seconds);
        };
    }

    /** A step on its feet: walked, or jumped, or walked off an edge into a fall. */
    private Optional<Aloft> trodden(final Aloft before, final Step told, final double yaw, final Pacing.Figure figure,
                                    final Rooms.Near around, final double seconds) {
        final Spot feet = new Spot(before.feet().x(), before.feet().y(), before.feet().z());
        final double turned = Math.toRadians(yaw);
        final double pace = (told.held().contains("SHIFT") ? WALKS : RUNS) * setting.scale();
        final double ahead = held(told, "W") - held(told, "S");
        final double aside = held(told, "D") - held(told, "A");
        final double asked = Math.max(1, Math.hypot(ahead, aside));
        final Spot wanted = new Spot(Math.sin(turned) * ahead + Math.cos(turned) * aside, 0,
                Math.cos(turned) * ahead - Math.sin(turned) * aside).times(pace / asked);
        final Trod trod = new Trod(feet, new Spot(before.going().x(), 0, before.going().z()));
        if (told.held().contains("SPACE") || told.pressed().contains("SPACE")) {
            gathered += seconds;
        } else if (gathered > 0) {
            // let go: off its feet, with as much of a jump as was gathered
            final Fell leapt = leap.leapt(trod, wanted, jumps * setting.scale(), leap.share(gathered - seconds));
            gathered = 0;
            climb = Optional.empty();
            way = Doing.FALLING;
            on = Optional.empty();
            return fallen(leapt, yaw, before, figure, around, seconds);
        }
        final Afoot.Stood stood = new Afoot(grounds, DROPS).stepped(trod, on.orElseThrow(),
                new Pacing.Asked(wanted), figure, around.room(), seconds);
        strode += Math.hypot(stood.trod().feet().across() - feet.across(), stood.trod().feet().along() - feet.along());
        came = stood.came();
        footing = stood.footing();
        if (came == Afoot.Came.WALKED_OFF) {
            way = Doing.FALLING;
            on = Optional.empty();
            gathered = 0;
            climb = Optional.empty();
        } else {
            on = Optional.of(stood.on());
            // asked on and hardly gone on: something stands in its way, which it may climb of itself
            final double gone = (stood.trod().feet().across() - feet.across()) * wanted.across()
                    + (stood.trod().feet().along() - feet.along()) * wanted.along();
            if (wanted.length() > 0 && gone < HELD * wanted.dot(wanted) * seconds) {
                climb = auto.climb(stood.trod(), wanted, figure, grounds, around.room());
                way = climb.isPresent() ? Doing.CLIMBING : way;
            }
        }
        return Optional.of(at(stood.trod().feet(), way == Doing.CLIMBING ? new Spot(0, 0, 0) : stood.trod().going(),
                yaw, before));
    }

    /** A step of a climb: further up and over, or done and on its feet on what it climbed. */
    private Optional<Aloft> climbed(final double yaw, final Aloft before, final double seconds) {
        final Auto.Begun begun = climb.orElseThrow();
        final Auto.Begun further = new Auto.Begun(begun.climbing().stepped(seconds), begun.onto());
        climb = Optional.of(further);
        if (further.climbing().over()) {
            way = Doing.ON_ITS_FEET;
            on = Optional.of(further.onto().on());
            footing = further.onto().footing();
            came = Afoot.Came.STEPPED_ONTO;
        }
        return Optional.of(at(further.climbing().feet(), new Spot(0, 0, 0), yaw, before));
    }

    /** A step of free fall: falling still, or come down onto something and on its feet there. */
    private Optional<Aloft> fallen(final Fell fell, final double yaw, final Aloft before, final Pacing.Figure figure,
                                   final Rooms.Near around, final double seconds) {
        final Descent.Came down = new Descent(grounds, new FreeFall(), PULL).stepped(fell, figure, around.room(),
                seconds);
        if (down.landed().isPresent()) {
            way = Doing.ON_ITS_FEET;
            on = Optional.of(down.landed().get().on());
            footing = down.landed().get().footing();
            came = Afoot.Came.LANDED_ON;
            return Optional.of(at(down.trod().feet(), down.trod().going(), yaw, before));
        }
        return Optional.of(at(down.fell().feet(), down.fell().going(), yaw, before));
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
        if (!figure.fits(around.room(), down)) {
            return Optional.empty();
        }
        way = Doing.ON_ITS_FEET;
        on = Optional.of(under.get().on());
        footing = under.get().footing();
        came = Afoot.Came.LANDED_ON;
        return Optional.of(at(down, new Spot(0, 0, 0), before.yaw() + told.turn(), before));
    }

    private Spot going(final Aloft flying) {
        return new Spot(flying.going().x(), flying.going().y(), flying.going().z());
    }

    private Aloft at(final Spot feet, final Spot going, final double yaw, final Aloft before) {
        return new Aloft(new Vec3(feet.across(), feet.up(), feet.along()), yaw,
                new Vec3(going.across(), going.up(), going.along()), before.gear(), 0);
    }

    private double held(final Step told, final String key) {
        return told.held().contains(key) ? 1 : 0;
    }

    @Override
    public void dropped() {
        way = Doing.FALLING;
        on = Optional.empty();
        gathered = 0;
        climb = Optional.empty();
    }

    @Override
    public void left() {
        dropped();
        way = Doing.ON_ITS_JETS;
    }

    @Override
    public Doing doing() {
        return way;
    }

    @Override
    public String name() {
        return "the first town walk: a surface at a time";
    }

    @Override
    public boolean afoot() {
        return way == Doing.ON_ITS_FEET || way == Doing.CLIMBING;
    }

    @Override
    public double rise(final double across, final double along) {
        final double step = setting.tall() * OVER;
        return grounds.under(new Spot(across, footing.high(), along), step, step)
                .map(under -> under.footing().high() - footing.high()).orElse(0.0);
    }

    @Override
    public double strode() {
        return strode;
    }

    @Override
    public String said() {
        if (way == Doing.ON_ITS_JETS) {
            return "The one flown is on its jets (F turns them off, and it falls; Ctrl sinks it onto what it can"
                    + " walk on); " + near;
        }
        if (way == Doing.CLIMBING) {
            return "The one flown is " + climb.map(begun -> begun.climbing().said()).orElse("climbing") + "; " + near;
        }
        if (way == Doing.FALLING) {
            return "The one flown is in free fall (F turns its jets on); " + near;
        }
        final String engine = grounds.pacing(on.orElseThrow()).map(pacing -> pacing.getClass().getSimpleName())
                .orElse("none");
        return "The one flown is on its feet on " + on.get().provider() + ", a " + on.get().world().name()
                + ", walked by " + engine + "; its last step: " + came + "; F turns its jets on, Space jumps"
                + (gathered > 0 ? String.format(Locale.ENGLISH, " (gathered %.0f%%)", leap.share(gathered) * 100)
                        : "")
                + System.lineSeparator() + String.format(Locale.ENGLISH, "The surface there is %.1f cm high and"
                        + " faces %.3f, %.3f, %.3f; ", footing.high(), footing.faces().across(),
                footing.faces().up(), footing.faces().along()) + near;
    }
}
