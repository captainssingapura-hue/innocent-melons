package melons.innocent.extended.engine;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Toothed;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A gear on an engine or in a gearbox, or a wheel with no teeth: one row of teeth, or two on one piece, and what fills
 * them, each a disc about the same line: its hub, its web, a collar, holed if it is bolted on or lightened. Its line
 * runs along the engine.
 *
 * @param rows  its rows of teeth
 * @param discs what is in them and between them
 * @param round how many flat sides what is round on it is round in
 * @param made  what it is made of
 */
public record GearWheel(List<Row> rows, List<Disc> discs, int round, Made made) {

    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final int HOLE_ROUND = 14;

    public GearWheel {
        rows = List.copyOf(rows);
        discs = List.copyOf(discs);
    }

    /**
     * A row of teeth.
     *
     * @param teeth  its teeth
     * @param from   from how far along the engine
     * @param to     to how far
     * @param turned how far round from across toward up a tooth's middle is, where the engine is at nought
     */
    public record Row(Toothed teeth, double from, double to, double turned) {
    }

    /**
     * What is round in it.
     *
     * @param from  from how far along the engine
     * @param to    to how far
     * @param outer how far round it is
     * @param bore  how far round the hole in its middle is
     * @param holes the holes round that, if it has some
     */
    public record Disc(double from, double to, double outer, double bore, Optional<Holes> holes) {
    }

    /**
     * Holes in a ring.
     *
     * @param count  how many
     * @param out    how far from its middle they are
     * @param radius how far round each is
     */
    public record Holes(int count, double out, double radius) {
    }

    /** It, called {@code name}, its middle line through {@code axis}, with {@code points} on it, of {@code kind}. */
    public Part part(final String name, final Spot axis, final List<Point> points,
                     final Leaf<?> kind) {
        return new Part(name, Group.ENGINE, false, points, form(axis), made).as(kind);
    }

    /** Its form, its middle line through {@code axis}. */
    public Mesh form(final Spot axis) {
        final List<Mesh> forms = new ArrayList<>();
        for (final Row row : rows) {
            forms.add(row.teeth().mesh(new Vec3(axis.u(), axis.v(), 0), ACROSS, UP, row.from(), row.to(),
                    row.turned()));
        }
        discs.forEach(disc -> forms.add(disced(disc, axis)));
        return new Shapes(round).joined(forms);
    }

    private Mesh disced(final Disc disc, final Spot axis) {
        final Spot middle = new Spot(0, 0);
        final List<List<Spot>> holes = new ArrayList<>(List.of(new Outlines(round).circle(middle, disc.bore())));
        disc.holes().ifPresent(ring -> {
            for (int i = 0; i < ring.count(); i++) {
                final double t = 2 * Math.PI * i / ring.count();
                holes.add(new Outlines(HOLE_ROUND).circle(new Spot(ring.out() * Math.cos(t),
                        ring.out() * Math.sin(t)), ring.radius()));
            }
        });
        return new Plate(new Outlines(round).circle(middle, disc.outer()), holes,
                new Vec3(axis.u(), axis.v(), (disc.from() + disc.to()) / 2), ACROSS, UP, disc.to() - disc.from())
                .mesh();
    }
}
