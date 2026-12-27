package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * An engine's oil pan: a tray as wide and as long as its block's open bottom, bolted up under it, its floor level all
 * along or deeper at one end, where the oil lies. It may have a rim to be bolted by.
 *
 * @param across how wide it is
 * @param top    how high its top is
 * @param floor  how deep it is, from one end to the other: how far along, and how far under its top there
 * @param thick  how thick it is
 * @param rim    what it is bolted by, if that stands out of it
 * @param made   what it is made of
 */
public record OilTray(double across, double top, List<Spot> floor, double thick, Optional<Rim> rim, Made made) {

    private static final Vec3 ALONG = new Vec3(0, 0, 1);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final int HOLE_ROUND = 10;

    public OilTray {
        floor = List.copyOf(floor);
        if (floor.size() < 2 || floor.stream().anyMatch(f -> f.v() <= thick)) {
            throw new IllegalArgumentException("a floor from one end to the other, under its top: " + floor);
        }
        for (int i = 1; i < floor.size(); i++) {
            if (floor.get(i).u() <= floor.get(i - 1).u()) {
                throw new IllegalArgumentException("its floor goes on along it: " + floor);
            }
        }
    }

    /**
     * What stands out along either side of it, to bolt it by.
     *
     * @param out   how far
     * @param thick how thick it is
     * @param bolts how far along each of its bolts is
     * @param hole  how far round a bolt's hole is
     */
    public record Rim(double out, double thick, List<Double> bolts, double hole) {
        public Rim {
            bolts = List.copyOf(bolts);
        }
    }

    /** It, called {@code name}, with {@code points} on it. */
    public Part part(final String name, final List<Point> points) {
        final Shapes shapes = new Shapes(8);
        final double from = floor.getFirst().u();
        final double to = floor.getLast().u();
        final double first = floor.getFirst().v();
        final double last = floor.getLast().v();
        final List<Mesh> forms = new ArrayList<>(List.of(side((across - thick) / 2), side((thick - across) / 2)));
        for (int i = 1; i < floor.size(); i++) {
            forms.add(floored(floor.get(i - 1), floor.get(i)));
        }
        forms.add(shapes.box(new Vec3(0, top - first / 2, from + thick / 2), across, first, thick));
        forms.add(shapes.box(new Vec3(0, top - last / 2, to - thick / 2), across, last, thick));
        rim.ifPresent(stands -> {
            forms.add(rimmed(stands, 1));
            forms.add(rimmed(stands, -1));
        });
        return new Part(name, Group.ENGINE, false, points, shapes.joined(forms), made).as(new EngineParts.OilSump());
    }

    /** One of its sides, its middle {@code x} across. */
    private Mesh side(final double x) {
        final List<Spot> outline = new ArrayList<>(List.of(new Spot(floor.getFirst().u(), top)));
        floor.forEach(f -> outline.add(new Spot(f.u(), top - f.v())));
        outline.add(new Spot(floor.getLast().u(), top));
        return new Plate(outline, List.of(), new Vec3(x, 0, 0), ALONG, UP, thick).mesh();
    }

    /** Its floor from {@code a} to {@code b}: its underside there. */
    private Mesh floored(final Spot a, final Spot b) {
        final Vec3 way = new Vec3(0, (top - b.v()) - (top - a.v()), b.u() - a.u());
        final Vec3 up = new Vec3(0, way.z(), -way.y()).unit();
        return new Plate(List.of(new Spot(-across / 2, 0), new Spot(across / 2, 0), new Spot(across / 2, way.length()),
                new Spot(-across / 2, way.length())), List.of(),
                new Vec3(0, top - a.v(), a.u()).plus(up.times(thick / 2)), new Vec3(1, 0, 0), way.unit(), thick).mesh();
    }

    private Mesh rimmed(final Rim stands, final int side) {
        final double in = side * across / 2;
        final double out = in + side * stands.out();
        final double from = floor.getFirst().u();
        final double to = floor.getLast().u();
        final List<List<Spot>> holes = stands.bolts().stream().map(z -> new Outlines(HOLE_ROUND)
                .circle(new Spot((in + out) / 2, z), stands.hole())).toList();
        return new Plate(List.of(new Spot(in, from), new Spot(out, from), new Spot(out, to), new Spot(in, to)), holes,
                new Vec3(0, top - stands.thick() / 2, 0), new Vec3(1, 0, 0), ALONG, stands.thick()).mesh();
    }
}
