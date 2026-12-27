package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.powertrain.parts.ConnectingRod;
import melons.innocent.powertrain.parts.Piston;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * A diesel's bottom end, put together: its block; its crank turning in it, held up by its caps; and in each cylinder a
 * liner, a piston with its rings sliding in that, and the rod that joins the piston to the crank. Made once and its
 * parts kept, so it can say where each has gone when the crank has turned.
 */
public final class BottomEnd {

    private static final Vec3 AXIS = new Vec3(0, 0, 1);

    private final DieselFigures figures;
    private final Throws at;
    private final Part block;
    private final Part crank;
    private final Map<Part, Integer> swinging = new IdentityHashMap<>();
    private final Map<Part, Integer> sliding = new IdentityHashMap<>();
    private final List<Connection> joined = new ArrayList<>();

    /** Its parts, made to {@code figures}. */
    public BottomEnd(final DieselFigures figures) {
        this.figures = figures;
        this.at = new Throws(figures);
        this.block = new DieselBlock(figures).part();
        this.crank = new DieselCrank(figures).part();
        for (int j = 0; j <= figures.cylinders().count(); j++) {
            final Vec3 at = new Vec3(0, 0, figures.main(j));
            final DieselFigures.Bearings in = figures.bearings();
            final String main = "main " + (j + 1);
            join(block, main, in.main().part(called("main bearing shells", j), at, AXIS), "bearing",
                    Joining.SEATED);
            join(block, main, in.cap().part(called("main bearing cap", j), at), "bearing", Joining.BOLTED);
            join(block, main, crank, main, Joining.HINGE);
        }
        for (int k = 0; k < figures.cylinders().count(); k++) {
            cylinder(k);
        }
    }

    /** It, its block the root. */
    public Platform platform() {
        return new Platform("the " + figures.name() + "'s bottom end", block, joined);
    }

    /**
     * How far {@code part} has gone from where it was made, the crank turned {@code turned} degrees on from rest: not
     * at all, for a part that does not move.
     */
    public Mat4 moved(final Part part, final double turned) {
        if (part == crank) {
            return new Turned(AXIS, turned).matrix();
        }
        final Integer swung = swinging.get(part);
        if (swung != null) {
            final double by = at.leaning(swung, turned) - at.leaning(swung, 0);
            return new Mat4(at.pin(swung, turned)).times(new Turned(AXIS, by).matrix())
                    .times(new Mat4(at.pin(swung, 0).times(-1)));
        }
        final Integer slid = sliding.get(part);
        return slid == null ? new Mat4() : new Mat4(at.small(slid, turned).minus(at.small(slid, 0)));
    }

    /** Its crank. */
    Part crank() {
        return crank;
    }

    /** Whether {@code part} moves when the crank turns. */
    public boolean moves(final Part part) {
        return part == crank || swinging.containsKey(part) || sliding.containsKey(part);
    }

    private void cylinder(final int k) {
        final String n = String.valueOf(k + 1);
        final Vec3 big = at.pin(k, 0);
        final Vec3 small = at.small(k, 0);
        final Vec3 top = new Vec3(0, figures.deck(), figures.along(k));
        final ConnectingRod made = new ConnectingRod(figures.rod(), big, small, AXIS);
        final Piston steel = new Piston(figures.piston(), small, new Vec3(0, 1, 0), AXIS);
        final Part liner = figures.liner().part(called("cylinder liner", k), top, new Vec3(0, -1, 0));
        final Part shells = figures.bearings().rod().part(called("rod bearing shells", k), big, AXIS);
        final Part rod = made.part(called("rod", k));
        final Part pin = figures.pin().part(called("gudgeon pin", k), small, AXIS);
        final Part piston = steel.part(called("piston", k), top);
        join(block, "seat " + n, liner, "seat", Joining.SEATED);
        join(crank, "pin " + n, shells, "bearing", Joining.HINGE);
        join(shells, "bearing", rod, "big end", Joining.SEATED);
        made.cap(called("rod cap", k)).ifPresent(cap -> {
            join(rod, "big end", cap, "big end", Joining.BOLTED);
            swinging.put(cap, k);
        });
        join(rod, "small end", pin, "middle", Joining.HINGE);
        join(pin, "middle", piston, "pin", Joining.SEATED);
        join(piston, "bore", liner, "bore", Joining.SLIDING);
        List.of(shells, rod).forEach(p -> swinging.put(p, k));
        List.of(pin, piston).forEach(p -> sliding.put(p, k));
        steel.rings(ring -> called(ring, k)).forEach((where, ring) -> {
            join(piston, where, ring, "middle", Joining.SEATED);
            sliding.put(ring, k);
        });
    }

    /** What its part {@code of} cylinder or bearing {@code n}, from nought, is called. */
    private String called(final String of, final int n) {
        return figures.name() + " " + of + " " + (n + 1);
    }

    private void join(final Part carrier, final String on, final Part carried, final String to, final Joining how) {
        joined.add(new Connection(carried.name() + " on " + carrier.name() + ", " + on, carrier, on, carried, to, how));
    }
}
