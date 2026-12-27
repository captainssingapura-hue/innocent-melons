package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

/**
 * What the charge pushes down its bore: its {@link Crown}, its rings, its skirt and the bosses its pin goes through.
 *
 * @param figures what it is made to
 * @param pin     where its pin's middle is
 * @param up      the way up its bore
 * @param along   the way its pin lies
 */
public record Piston(PistonFigures figures, Vec3 pin, Vec3 up, Vec3 along) {

    /** It, called {@code name}, its bore's top at {@code bore}: with its rings on it, unless they are apart. */
    public Part part(final String name, final Vec3 bore) {
        final List<Mesh> forms = new ArrayList<>(figures.crown().forms(top(), up, figures.round(), figures.rings()));
        final List<Point> points = new ArrayList<>(List.of(new Point("pin", pin), new Point("bore", bore)));
        for (final PistonFigures.Ring ring : figures.rings()) {
            if (figures.apart()) {
                points.add(new Point(ring.called(), middle(ring)));
            } else {
                forms.add(form(ring));
            }
        }
        for (final int side : List.of(1, -1)) {
            forms.add(skirt(side));
        }
        for (final int side : List.of(1, -1)) {
            forms.add(boss(side));
        }
        return new Part(name, Group.ENGINE, false, points, new Shapes(figures.round()).joined(forms), figures.made())
                .as(new EngineParts.Piston());
    }

    /**
     * Its rings, where they are parts of their own, each by the piston's point it sits at and called what
     * {@code named} makes of that; none, where they are made on it.
     */
    public Map<String, Part> rings(final UnaryOperator<String> named) {
        final Map<String, Part> all = new LinkedHashMap<>();
        if (figures.apart()) {
            figures.rings().forEach(ring -> all.put(ring.called(), new Part(named.apply(ring.called()), Group.ENGINE,
                    false, List.of(new Point("middle", middle(ring))), form(ring), figures.ringed())
                    .as(new EngineParts.PistonRing())));
        }
        return all;
    }

    private Vec3 top() {
        return pin.plus(up.times(figures.pin()));
    }

    private Vec3 middle(final PistonFigures.Ring ring) {
        return top().minus(up.times(ring.down()));
    }

    private Mesh form(final PistonFigures.Ring ring) {
        return new Sleeve(middle(ring), up, ring.high(), ring.outer(), ring.inner(), figures.round()).mesh();
    }

    /** One side of its skirt, only as far round as it reaches along the crank. */
    private Mesh skirt(final int side) {
        final PistonFigures.Skirt skirt = figures.skirt();
        final Vec3 foot = top().minus(up.times(skirt.from() + skirt.high()));
        final double round = Math.asin(skirt.share());
        if (skirt.sharp()) {
            return sharp(side, foot, round);
        }
        final Vec3 thrust = up.cross(along).times(side);
        final List<List<Vec3>> rings = new ArrayList<>();
        for (int i = 0; i <= skirt.steps(); i++) {
            final double a = -round + 2 * round * i / skirt.steps();
            final Vec3 d = thrust.times(Math.cos(a)).plus(along.times(Math.sin(a)));
            final Vec3 top = foot.plus(up.times(skirt.high()));
            rings.add(List.of(foot.plus(d.times(skirt.inner())), foot.plus(d.times(skirt.outer())),
                    top.plus(d.times(skirt.outer())), top.plus(d.times(skirt.inner()))));
        }
        return new Shapes(figures.round()).lofted(rings, foot.plus(up.times(skirt.high() / 2)));
    }

    /** The same with its edges sharp, its foot at {@code foot}, {@code round} either way round, in radians. */
    private Mesh sharp(final int side, final Vec3 foot, final double round) {
        final PistonFigures.Skirt skirt = figures.skirt();
        final List<Spot> outer = new ArrayList<>();
        final List<Spot> inner = new ArrayList<>();
        for (int i = 0; i <= skirt.steps(); i++) {
            final double a = -round + 2 * round * i / skirt.steps();
            outer.add(new Spot(side * skirt.outer() * Math.cos(a), skirt.outer() * Math.sin(a)));
            inner.add(new Spot(side * skirt.inner() * Math.cos(a), skirt.inner() * Math.sin(a)));
        }
        outer.addAll(inner.reversed());
        return new Plate(outer, List.of(), foot.plus(up.times(skirt.high() / 2)), up.cross(along), along,
                skirt.high()).mesh();
    }

    private Mesh boss(final int side) {
        final PistonFigures.Bosses bosses = figures.bosses();
        final Vec3 at = pin.plus(along.times(side * bosses.out()));
        if (bosses.wall().isEmpty()) {
            return new Sleeve(at, along, bosses.thick(), bosses.outer(), bosses.inner(), figures.round()).mesh();
        }
        return new Plate(bosses.wall(), List.of(new Outlines(figures.round()).circle(new Spot(0, 0), bosses.inner())),
                at, up.cross(along), up, bosses.thick()).mesh();
    }
}
