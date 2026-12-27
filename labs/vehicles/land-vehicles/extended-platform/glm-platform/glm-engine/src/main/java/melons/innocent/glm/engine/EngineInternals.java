package melons.innocent.glm.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * What turns and runs inside an engine's block, joined as it moves, and the heads over it, each bolted to its bank's
 * deck ({@link CylinderHead}, a pushrod engine's {@link WedgeHead}), with what opens and shuts their valves
 * ({@link ValveGear}) and the chains that turn
 * their cams from the crank ({@link TimingDrive}); a twin's barrels bolted on its crankcase, its heads on them
 * ({@link Barrel}): the crankshaft turning in the block's main bearings; each connecting rod's big end turning on its
 * crankpin and its small end on its gudgeon pin; each gudgeon pin seated in its piston; each piston sliding in its
 * bore. Made once, its parts kept, so it can say how far each has moved from where it was made when the crank has
 * turned so far: the crank turned about its axis, each rod carried with its crankpin and swung about it, each piston
 * and its pin slid up or down its bore.
 */
public final class EngineInternals {

    private static final Vec3 AXIS = new Vec3(0, 0, 1);

    private final EngineFigures figures;
    private final Part crank;
    private final Map<Part, Cylinder> rods = new IdentityHashMap<>();
    private final Map<Part, Cylinder> sliding = new IdentityHashMap<>();
    private final List<Connection> inside = new ArrayList<>();
    private final Map<Part, String> pistons = new LinkedHashMap<>();
    private final List<Part> heads = new ArrayList<>();
    private final List<Part> barrels = new ArrayList<>();
    private final List<Part> pan = new ArrayList<>();
    private final ValveGear valvetrain;
    private final Drives drives;
    private final Covers covers;

    /** Its parts, made to {@code figures}. */
    public EngineInternals(final EngineFigures figures) {
        this.figures = figures;
        this.crank = new EngineCrank(figures).part();
        final Optional<PushrodHead> pushrod = figures.pushrod().map(p -> new PushrodHead(figures, p));
        this.valvetrain = pushrod.isPresent() ? new PushrodGear(pushrod.get()) : new Valvetrain(figures);
        this.drives = new Drives(figures);
        this.covers = new Covers(figures);
        if (figures.twin()) {
            pan.add(new OilPan(figures).part());
        }
        for (int b = 0; b < figures.banks(); b++) {
            heads.add(pushrod.isPresent() ? new WedgeHead(pushrod.get(), b).part()
                    : new CylinderHead(figures, b).part());
            if (figures.twin()) {
                barrels.add(new Barrel(figures, b).part());
            }
            for (int k = 0; k < figures.perBank(); k++) {
                final Cylinder cylinder = new Cylinder(figures, b, k);
                final Part rod = cylinder.rod();
                final Part pin = cylinder.gudgeon();
                final Part piston = cylinder.piston();
                rods.put(rod, cylinder);
                sliding.put(pin, cylinder);
                sliding.put(piston, cylinder);
                final String at = (b + 1) + "." + (k + 1);
                inside.add(new Connection(cylinder.called() + " big end", crank, "pin " + at, rod, "big end",
                        Joining.HINGE));
                inside.add(new Connection(cylinder.called() + " small end", rod, "small end", pin, "middle",
                        Joining.HINGE));
                inside.add(new Connection(cylinder.called() + " gudgeon pin", pin, "middle", piston, "pin",
                        Joining.SEATED));
                pistons.put(piston, at);
            }
        }
    }

    /** The engine alone, its block the root and all of it inside, its heads open. */
    public Platform platform() {
        return platform(false);
    }

    /** The same, closed in by its covers if {@code covered} ({@link Covers}). */
    public Platform platform(final boolean covered) {
        final Part block = new CastBlock(figures).part();
        return new Platform("the " + figures.name() + " engine" + (covered ? ", covered" : ""), block,
                joined(block, covered));
    }

    /** How what turns and runs is joined to {@code block}, in the order they are walked, its heads open. */
    public List<Connection> joined(final Part block) {
        return joined(block, false);
    }

    /** The same, closed in by its covers if {@code covered}. */
    public List<Connection> joined(final Part block, final boolean covered) {
        final List<Connection> joined = new ArrayList<>();
        final int mains = new BlockForm(figures).bulkheads().size();
        for (int j = 1; j <= mains; j++) {
            joined.add(new Connection(figures.name() + " main bearing " + j, block, "main bearing " + j, crank,
                    "main " + j, Joining.HINGE));
        }
        pan.forEach(part -> joined.add(new Connection(part.name() + " under the crankcase", block, "sump", part, "rim",
                Joining.BOLTED)));
        for (int b = 0; b < barrels.size(); b++) {
            joined.add(new Connection(barrels.get(b).name() + " on the crankcase", block, "barrel, bank " + (b + 1),
                    barrels.get(b), "foot", Joining.BOLTED));
        }
        for (int b = 0; b < heads.size(); b++) {
            joined.add(new Connection(heads.get(b).name() + " on its deck", bored(block, b), "deck, bank " + (b + 1),
                    heads.get(b), "deck", Joining.BOLTED));
        }
        joined.addAll(valvetrain.joined(block, heads));
        joined.addAll(drives.joined(block, crank));
        joined.addAll(inside);
        pistons.forEach((piston, at) -> joined.add(new Connection(figures.name() + " " + at + " in its bore", piston,
                "bore", bored(block, sliding.get(piston).bank()), "cylinder " + at, Joining.SLIDING)));
        if (covered) {
            joined.addAll(covers.joined(block, heads));
        }
        return joined;
    }

    /** What bank {@code bank}'s cylinders are bored in: {@code block}, or a twin's barrel. */
    private Part bored(final Part block, final int bank) {
        return barrels.isEmpty() ? block : barrels.get(bank);
    }

    /** Whether {@code part} is one of what closes it in: a head's cover, its coils, the timing cover, the trim. */
    public boolean cover(final Part part) {
        return covers.has(part);
    }

    /**
     * How far {@code part} has moved from where it was made, in the block's frame, when the crank has turned
     * {@code turned} degrees on from rest: nothing, for a part that does not move.
     */
    public Mat4 moved(final Part part, final double turned) {
        if (part == crank) {
            return new Turned(AXIS, -turned).matrix();
        }
        final Cylinder rod = rods.get(part);
        if (rod != null) {
            final Vec3 p0 = rod.bigEnd();
            final Vec3 q0 = rod.smallEnd();
            final Vec3 p = rod.bigEnd(turned);
            final Vec3 q = rod.smallEnd(turned);
            final double swung = Math.toDegrees(Math.atan2(q.y() - p.y(), q.x() - p.x())
                    - Math.atan2(q0.y() - p0.y(), q0.x() - p0.x()));
            return new Mat4(p).times(new Turned(AXIS, swung).matrix()).times(new Mat4(p0.times(-1)));
        }
        final Cylinder slid = sliding.get(part);
        if (slid != null) {
            return new Mat4(slid.smallEnd(turned).minus(slid.smallEnd()));
        }
        final Mat4 worked = valvetrain.moved(part, turned);
        return worked != null ? worked : new Mat4();
    }

    /**
     * The same, the bike having rolled {@code rolled} forward too: a twin's belt's pulleys turned as far as that rolls
     * them ({@link Drives}).
     */
    public Mat4 moved(final Part part, final double turned, final double rolled) {
        return drives.rolling(part) ? drives.rolled(part, rolled) : moved(part, turned);
    }

    /** What it drives round wheels: its timing chains, and a twin's belt, each drawn as its links where they run. */
    public Drives drives() {
        return drives;
    }

    /** Whether {@code part} is one of its cylinder heads, cast as its block is. */
    public boolean head(final Part part) {
        return heads.contains(part);
    }

    /** Whether {@code part} is cast as its block is, apart from it: one of its heads, or a twin's barrels or oil pan. */
    public boolean cast(final Part part) {
        return heads.contains(part) || barrels.contains(part) || pan.contains(part);
    }

    /** A cylinder's combustion chamber whole, in its own frame, as the charge burning in it fills it. */
    public Mesh flame() {
        final Roofed roof = figures.pushrod().<Roofed>map(p -> new PushrodHead(figures, p))
                .orElseGet(() -> new HeadFigures(figures));
        return new Chamber(roof).filled();
    }

    /** What carries bank {@code bank}'s cylinder {@code k}'s own frame, its nought at its bore's top, to the block's. */
    public Mat4 frame(final int bank, final int k) {
        return new HeadFigures(figures).frame(bank, k);
    }

    /**
     * Where bank {@code bank}'s cylinder {@code k} burns in its bore, the crank turned {@code turned} degrees on from
     * rest, in the block's frame: from its piston's crown up its bore to the deck, over which its head's chamber is
     * ({@link #flame}); as what carries a drum a unit round and a unit high, from nought straight up, there.
     */
    public Mat4 chamber(final int bank, final int k, final double turned) {
        final Cylinder cylinder = new Cylinder(figures, bank, k);
        final Vec3 up = cylinder.up();
        final Vec3 side = up.cross(AXIS);
        final Vec3 crown = cylinder.smallEnd(turned).plus(up.times(figures.crown()));
        final double high = cylinder.deck().minus(crown).dot(up);
        final double round = figures.bore() / 2 - 0.05;
        return new Mat4(new double[] {side.x() * round, up.x() * high, 0, crown.x(),
            side.y() * round, up.y() * high, 0, crown.y(), side.z() * round, up.z() * high, round, crown.z(),
            0, 0, 0, 1});
    }
}
