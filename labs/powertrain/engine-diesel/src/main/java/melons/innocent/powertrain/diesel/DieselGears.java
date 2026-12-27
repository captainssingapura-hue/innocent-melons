package melons.innocent.powertrain.diesel;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Toothed;
import melons.innocent.powertrain.existences.EngineParts;
import melons.innocent.powertrain.parts.GearWheel;
import melons.innocent.powertrain.parts.OnCrank;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * What a diesel's {@link GearWheel}s are made to, each in its place ({@link GearLayout}): the crank's, a collar bolted
 * through to the crank's flange; the idlers, webbed and lightened; the camshafts', webbed; and the small ones on its
 * pumps' and its compressor's shafts, solid.
 *
 * @param layout where they are
 */
record DieselGears(GearLayout layout) {

    private GearFigures.Wheels wheels() {
        return layout.gears().wheels();
    }

    private GearFigures.Levels levels() {
        return layout.gears().levels();
    }

    /** The crank's. Its points: its front, on the crank's flange, and its rear. */
    Part crank() {
        final OnCrank.Bolted flange = layout.plan().figures().crank().flange();
        final GearFigures.Level level = levels().outer();
        final Toothed teeth = layout.crank().toothed(wheels().slack(), wheels().thin(), wheels().round());
        final Optional<GearWheel.Holes> bolts = Optional.of(new GearWheel.Holes(flange.bolts(), flange.out(),
                flange.hole()));
        return part("crankshaft gear", layout.crank(), List.of(new GearWheel.Row(teeth, level.from(),
                level.to(), layout.crank().phase())), List.of(
                new GearWheel.Disc(level.from(), level.to(), teeth.bore(), wheels().crank(), bolts),
                new GearWheel.Disc(level.to(), flange.from(), wheels().collar(), wheels().crank(), bolts)),
                level.from(), flange.from(), new EngineParts.TimingGear());
    }

    /** The first idler, as wide as the crank's and the second's together. */
    Part first() {
        final GearFigures.Level both = new GearFigures.Level(levels().outer().from(), levels().middle().to());
        return idler("first idler gear", layout.first(), both);
    }

    /** The second. */
    Part second() {
        return idler("second idler gear", layout.second(), levels().middle());
    }

    /** The third, its smaller row ahead of its larger, solid between them. */
    Part third() {
        final GearFigures.Level big = levels().middle();
        final GearFigures.Level small = levels().inner();
        final double solid = toothed(layout.small()).bore();
        final List<GearWheel.Disc> discs = new ArrayList<>(webbed(layout.third(), big, wheels().bore()));
        discs.add(new GearWheel.Disc(big.to(), small.to(), solid, wheels().bore(), Optional.empty()));
        return part("third idler gear", layout.third(), List.of(row(layout.third(), big), row(layout.small(), small)),
                discs, big.from(), small.to(), new EngineParts.IdlerGear());
    }

    /** The fifth. */
    Part fifth() {
        return idler("fifth idler gear", layout.fifth(), levels().inner());
    }

    /** The inlets' camshaft's, or the exhausts'. */
    Part camshaft(final boolean in) {
        return part((in ? "inlet" : "exhaust") + " camshaft gear", layout.camshaft(in),
                List.of(row(layout.camshaft(in), levels().inner())), webbed(layout.camshaft(in), levels().inner(),
                wheels().narrow()), levels().inner().from(), levels().inner().to(), new EngineParts.TimingGear());
    }

    /** The oil pump's. */
    Part oil() {
        return small("oil pump gear", layout.oil(), levels().outer());
    }

    /** The compressor's. */
    Part compressor() {
        return small("compressor gear", layout.compressor(), levels().middle());
    }

    /** The fuel pump's. */
    Part fuel() {
        return small("fuel pump gear", layout.fuel(), levels().middle());
    }

    private Part idler(final String called, final Gearing at, final GearFigures.Level level) {
        return part(called, at, List.of(row(at, level)), webbed(at, level, wheels().bore()), level.from(), level.to(),
                new EngineParts.IdlerGear());
    }

    private Part small(final String called, final Gearing at, final GearFigures.Level level) {
        return part(called, at, List.of(row(at, level)), List.of(new GearWheel.Disc(level.from(), level.to(),
                toothed(at).bore(), wheels().narrow(), Optional.empty())), level.from(), level.to(),
                new EngineParts.AccessoryGear());
    }

    private Part part(final String called, final Gearing at, final List<GearWheel.Row> rows,
                      final List<GearWheel.Disc> discs, final double rear, final double front,
                      final Leaf<EngineParts.TimingGears> kind) {
        return new GearWheel(rows, discs, wheels().round(), layout.gears().made()).part(
                layout.plan().figures().name() + " " + called, at.at(), List.of(
                new Point("front", new Vec3(at.at().u(), at.at().v(), front)),
                new Point("rear", new Vec3(at.at().u(), at.at().v(), rear))), kind);
    }

    private GearWheel.Row row(final Gearing at, final GearFigures.Level level) {
        return new GearWheel.Row(toothed(at), level.from(), level.to(), at.phase());
    }

    private Toothed toothed(final Gearing at) {
        return at.toothed(wheels().slack(), wheels().rim(), wheels().round());
    }

    /** A hub as wide as its teeth, and a holed web from it to them, in their middle. */
    private List<GearWheel.Disc> webbed(final Gearing at, final GearFigures.Level level, final double bore) {
        final double out = toothed(at).bore();
        final double half = level.wide() * wheels().web() / 2;
        return List.of(new GearWheel.Disc(level.from(), level.to(), wheels().hub(), bore, Optional.empty()),
                new GearWheel.Disc(level.middle() - half, level.middle() + half, out, wheels().hub(),
                        Optional.of(new GearWheel.Holes(wheels().holes(), (out + wheels().hub()) / 2,
                                (out - wheels().hub()) / 4))));
    }
}
