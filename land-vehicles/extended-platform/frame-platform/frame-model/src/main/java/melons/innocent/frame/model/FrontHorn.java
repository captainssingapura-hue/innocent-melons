package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.Hole;
import melons.innocent.frame.spec.Horn;
import melons.innocent.frame.spec.Station;
import melons.innocent.frame.spec.TruckFrame;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Point;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.List;

/**
 * What carries a truck's rail on ahead of its end, said as the right one: a cast channel, its web against the rail's
 * outer side and bolted to it, sweeping out to the bumper's crossmember. Its own frame is the rail's. Its points: where
 * it is on the rail, where it is in the crossmember, and where the radiator stands on it.
 *
 * @param frame the frame it is of
 */
public record FrontHorn(TruckFrame frame) {

    /** Its points. */
    static final String RAIL = "rail";
    static final String BUMPER = "bumper crossmember";
    public static final String RADIATOR = "radiator";
    private static final int ROUND = 24;
    private static final double APART = 1.5;

    /** It. */
    public Part part() {
        return new Part(Horn.NAME, Group.FRAME, true, List.of(new Point(RAIL, new Vec3(frame.across().at(0).far(), 0,
                frame.front())), new Point(BUMPER, tip()), new Point(RADIATOR, rest())),
                new Shapes(ROUND).joined(meshes()), new Made(Material.STEEL, false)).as(new FrameParts.FrontHorn());
    }

    /** On its top, where the radiator stands. */
    public Vec3 rest() {
        final Horn horn = frame.horn();
        return new Vec3(horn.across().at(horn.radiator()).middle(), horn.upright().at(horn.radiator()).far(),
                horn.radiator());
    }

    /** The middle of its front end. */
    Vec3 tip() {
        final Horn horn = frame.horn();
        return new Vec3(horn.across().at(horn.front()).middle(), 0, horn.front());
    }

    /** It and its bolts' heads, each a closed form. */
    List<Mesh> meshes() {
        final Horn horn = frame.horn();
        final double thick = frame.thick().of(new FrameParts.FrontHorn());
        final List<Mesh> all = new ArrayList<>(List.of(new Channel(new Run(this::section, horn.front(), horn.back()),
                new Places(horn.back(), horn.front(), APART, List.of()).all().reversed(), false,
                along -> horn.across().at(along).wide(), thick, horn.bend(), List.of()).mesh()));
        for (final Hole bolt : horn.bolts()) {
            all.add(new BoltHead().on(new Vec3(horn.across().at(bolt.along()).near() + thick, bolt.up(),
                    bolt.along()), new Vec3(1, 0, 0)));
        }
        return all;
    }

    private Section section(final double along) {
        final Station across = frame.horn().across().at(along);
        final Station upright = frame.horn().upright().at(along);
        return new Section(across.near(), across.far(), upright.near(), upright.far());
    }
}
