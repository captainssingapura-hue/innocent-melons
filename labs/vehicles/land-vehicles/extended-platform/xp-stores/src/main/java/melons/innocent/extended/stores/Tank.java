package melons.innocent.extended.stores;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Weighing;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Vessel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A tank lying along a vehicle, the same across all along, hollow, its ends flat but for their round edges: of fuel, of
 * air or of whatever fluid.
 *
 * @param name   what it is called
 * @param middle where its middle is
 * @param length how long it is
 * @param across how it is cut across: as wide, as high and as square as that says
 * @param edge   how round its ends' edges are
 * @param wall   how thick its wall is
 * @param made   what it is made of
 * @param necks  its openings
 */
public record Tank(String name, Vec3 middle, double length, Section across, double edge, double wall, Made made,
                   List<Neck> necks) {

    private static final int ROUND = 64;
    /** How far round the edge the places its end is drawn between are, in degrees. */
    private static final List<Double> TURNS = List.of(0.0, 36.0, 55.0, 72.0, 90.0);
    private static final double LITRE = 1000;

    public Tank {
        necks = List.copyOf(necks);
        if (wall <= 0 || wall > edge / 8 || length < 4 * edge) {
            throw new IllegalArgumentException(name + ": its wall thin beside its ends' edges, and those beside it");
        }
    }

    /** Its shell: its outside and its wall. */
    public Vessel vessel() {
        final List<Vec3> through = new ArrayList<>();
        final List<Section> cuts = new ArrayList<>();
        for (final int end : List.of(-1, 1)) {
            for (final double turn : end < 0 ? TURNS : TURNS.reversed()) {
                final double in = edge * (1 - Math.cos(Math.toRadians(turn)));
                final double less = 2 * edge * (1 - Math.sin(Math.toRadians(turn)));
                through.add(middle.plus(new Vec3(0, 0, end * (length / 2 - in))));
                cuts.add(new Section(across.wide() - less, across.high() - less, across.round()));
            }
        }
        return new Vessel(new Course(through, 1), cuts, wall, ROUND);
    }

    /** How much there is room for in it, in litres. */
    public double litres() {
        return new Weighing().volume(vessel().inside()) / LITRE;
    }

    /** It and its openings, each a closed form. */
    List<Mesh> meshes() {
        final List<Mesh> all = new ArrayList<>(List.of(vessel().mesh()));
        necks.forEach(n -> all.addAll(n.meshes()));
        return all;
    }

    /** It as a part of {@code kind}, one of a pair or not, its points {@code held} where it is held. */
    public Part part(final Leaf<?> kind, final boolean paired, final Map<String, Vec3> held) {
        return new Making(made).part(name, Group.FUEL, paired, held, new Shapes(ROUND).joined(meshes())).as(kind);
    }
}
