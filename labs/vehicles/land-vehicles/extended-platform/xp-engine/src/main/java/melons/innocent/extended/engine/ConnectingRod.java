package melons.innocent.extended.engine;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Profiled;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * What joins a piston to its crankpin: a big end round the crankpin, an I beam up from it, and a small end round the
 * piston's pin; and, where its big end parts in two, its cap, bolted up under it, a part of its own.
 *
 * @param figures what it is made to
 * @param big     where its big end's middle is
 * @param small   where its small end's is
 * @param along   the way the crank lies
 */
public record ConnectingRod(RodFigures figures, Vec3 big, Vec3 small, Vec3 along) {

    /** It, called {@code name}. */
    public Part part(final String name) {
        final RodFigures.Beam beam = figures.beam();
        final List<Mesh> made = new ArrayList<>();
        made.add(new Profiled(new Course(List.of(big.plus(way().times(beam.foot())),
                small.minus(way().times(beam.head()))), beam.steps()), List.of(section(beam.deep()),
                section(beam.shallow())), along).mesh());
        switch (figures.big()) {
            case RodFigures.Whole w -> made.add(new Sleeve(big, along, w.wide(), w.outer(), w.inner(),
                    figures.round()).mesh());
            case RodFigures.Parted p -> made.add(flat(over(p), p.wide()));
        }
        made.add(new Sleeve(small, along, figures.eye().wide(), figures.eye().outer(), figures.eye().inner(),
                figures.round()).mesh());
        if (figures.big() instanceof RodFigures.Whole w) {
            made.addAll(bolts(w.bolts(), w.down(), w.up(), w.round()));
        }
        return made(name, List.of(new Point("big end", big), new Point("small end", small)), made,
                new EngineParts.ConnectingRod());
    }

    /** Its cap, called {@code name}, with its bolts' heads: none, where it is of one piece. */
    public Optional<Part> cap(final String name) {
        if (!(figures.big() instanceof RodFigures.Parted p)) {
            return Optional.empty();
        }
        final List<Mesh> made = new ArrayList<>(List.of(flat(under(p), p.wide())));
        made.addAll(bolts(p.bolts(), p.square() + p.high(), p.sunk() - p.square(), p.head()));
        return Optional.of(made(name, List.of(new Point("big end", big)), made, new EngineParts.RodCap()));
    }

    private List<Spot> over(final RodFigures.Parted p) {
        final List<Spot> all = new ArrayList<>(List.of(new Spot(p.half(), 0), new Spot(p.half(), p.square()),
                new Spot(p.neck(), figures.beam().foot()), new Spot(-p.neck(), figures.beam().foot()),
                new Spot(-p.half(), p.square()), new Spot(-p.half(), 0)));
        all.addAll(new HalfRound(p.inner()).over().reversed());
        return all;
    }

    private List<Spot> under(final RodFigures.Parted p) {
        final double foot = p.inner() + p.cap();
        final List<Spot> all = new ArrayList<>(new HalfRound(p.inner()).under());
        all.addAll(List.of(new Spot(p.half(), 0), new Spot(p.half(), -p.square()), new Spot(p.neck(), -foot),
                new Spot(-p.neck(), -foot), new Spot(-p.half(), -p.square()), new Spot(-p.half(), 0)));
        return all;
    }

    /** A drum either side of the crankpin, {@code out} from it, {@code down} under its middle to {@code up} over. */
    private List<Mesh> bolts(final double out, final double down, final double up, final double round) {
        final List<Mesh> made = new ArrayList<>();
        for (final int s : List.of(1, -1)) {
            final Vec3 bolt = big.plus(side().times(s * out));
            made.add(new Shapes(figures.round()).drum(bolt.minus(way().times(down)), bolt.plus(way().times(up)),
                    round));
        }
        return made;
    }

    /** The way it points, from its big end to its small. */
    private Vec3 way() {
        return small.minus(big).unit();
    }

    /** The way it swings, square to that. */
    private Vec3 side() {
        return along.cross(way()).unit();
    }

    private List<Spot> section(final double deep) {
        final RodFigures.Beam beam = figures.beam();
        return new Outlines(figures.round()).ibeam(beam.wide(), deep, beam.web(), beam.flange());
    }

    private Mesh flat(final List<Spot> outline, final double wide) {
        return new Plate(outline, List.of(), big, side(), way(), wide).mesh();
    }

    private Part made(final String name, final List<Point> points, final List<Mesh> forms, final Leaf<?> kind) {
        return new Part(name, Group.ENGINE, false, points, new Shapes(figures.round()).joined(forms), figures.made())
                .as(kind);
    }
}
