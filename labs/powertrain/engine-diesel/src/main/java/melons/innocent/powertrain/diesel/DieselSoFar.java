package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Mat4;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;

import java.util.ArrayList;
import java.util.List;

/**
 * As much of a truck's diesel as is made, put together: its bottom end, its head on that, and behind both the gears
 * from its crank to its camshafts, and what those drive, its flywheel and what closes it in; what its air, its gas and
 * its fuel go through; and ahead of both what it turns by belts. All of it moves as one as its crank turns but its
 * turbocharger's wheels, which no gear does.
 *
 * @param bottom  its block and what turns and slides in it
 * @param top     its head and what works its valves
 * @param gears   its gears and what holds them
 * @param outside what is outside it
 * @param breathing what it breathes and burns through
 * @param cooling what cools some of its burnt gas to be breathed again
 * @param belts   what its crank turns by belts
 */
public record DieselSoFar(BottomEnd bottom, TopEnd top, GearTrain gears, OutsideParts outside, Breathing breathing,
                          GasCooling cooling, FrontBelts belts) {

    /** It, made to {@code build}. */
    public DieselSoFar(final DieselBuild build) {
        this(build, new BottomEnd(build.bottom()), new TopEnd(build.bottom(), build.top()),
                new GearLayout(new HeadPlan(build.bottom(), build.top()), build.gears()));
    }

    private DieselSoFar(final DieselBuild build, final BottomEnd bottom, final TopEnd top, final GearLayout layout) {
        this(build, bottom, top, layout, new GearTrain(layout, bottom, top));
    }

    private DieselSoFar(final DieselBuild build, final BottomEnd bottom, final TopEnd top, final GearLayout layout,
                        final GearTrain gears) {
        this(build, bottom, top, gears, layout, new OutsideParts(build.outside(), layout, bottom, top, gears));
    }

    private DieselSoFar(final DieselBuild build, final BottomEnd bottom, final TopEnd top, final GearTrain gears,
                        final GearLayout layout, final OutsideParts outside) {
        this(build, bottom, top, gears, outside, new Breathing(build.breathing(), layout.plan(), top, outside.fuel()));
    }

    private DieselSoFar(final DieselBuild build, final BottomEnd bottom, final TopEnd top, final GearTrain gears,
                        final OutsideParts outside, final Breathing breathing) {
        this(bottom, top, gears, outside, breathing, new GasCooling(build.cooling(), build.bottom(), top.head(),
                breathing.manifold(), breathing.inlet()), new FrontBelts(build.belts(),
                build.bottom().name(), bottom.platform().root(), bottom.crank()));
    }

    /** It, its block the root. */
    public Platform platform() {
        final Platform under = bottom.platform();
        final Platform over = top.platform();
        final List<Connection> all = new ArrayList<>(under.connections());
        all.add(new Connection(over.root().name() + " on " + under.root().name(), under.root(), "top", over.root(),
                "foot", Joining.SEATED));
        all.addAll(over.connections());
        all.addAll(gears.joined());
        all.addAll(outside.joined());
        all.addAll(breathing.joined());
        all.addAll(cooling.joined());
        all.addAll(belts.joined());
        return new Platform("the diesel, so far", under.root(), all);
    }

    /**
     * How far {@code part} has gone from where it was made, the crank turned {@code turned} degrees on from rest, its
     * brakes off.
     */
    public Mat4 moved(final Part part, final double turned) {
        return moved(part, turned, new Braking(false, false));
    }

    /** The same, with its brakes on or off as {@code braking} says. */
    public Mat4 moved(final Part part, final double turned, final Braking braking) {
        if (gears.moves(part)) {
            return gears.moved(part, turned);
        }
        if (outside.moves(part)) {
            return bottom.moved(bottom.crank(), turned);
        }
        if (belts.moves(part)) {
            return belts.moved(part, turned);
        }
        return bottom.moves(part) ? bottom.moved(part, turned) : top.moved(part, turned, braking);
    }

    /** Whether {@code part} moves when the crank turns. */
    public boolean moves(final Part part) {
        return bottom.moves(part) || top.moves(part) || gears.moves(part) || outside.moves(part)
                || belts.moves(part);
    }
}
