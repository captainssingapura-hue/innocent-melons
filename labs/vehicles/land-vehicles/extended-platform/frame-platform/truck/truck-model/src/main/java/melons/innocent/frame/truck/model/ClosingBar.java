package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.model.Channel;
import melons.innocent.frame.model.EndPlate;
import melons.innocent.frame.model.Places;
import melons.innocent.frame.model.Run;
import melons.innocent.frame.model.Section;
import melons.innocent.frame.truck.spec.EndBar;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Shapes;

import java.util.ArrayList;
import java.util.List;

/**
 * The crossmember that closes a truck's frame as it is made: an open channel lying across, its web behind, its flanges
 * arched, a plate at each end bolted to the rail's web. Its own frame is down the frame's middle, halfway up it, at the
 * frame's very back. Its points: where it meets each rail.
 *
 * @param frame the frame it is of
 */
public record ClosingBar(TruckFrame frame) {

    private static final int ROUND = 24;
    private static final double APART = 3;
    /** How much longer its end plates are along the rail than its flanges are wide there, and how much higher. */
    private static final double LONGER = 0.6;
    private static final double HIGHER = 1.5;

    /** It. */
    public Part part() {
        final double out = frame.inside(frame.back());
        return new Part(EndBar.NAME, Group.FRAME, false, List.of(new Point(BeamBar.RAIL, new Vec3(out, 0, 0)),
                new Point("rail, left", new Vec3(-out, 0, 0))), new Shapes(ROUND).joined(meshes()),
                new Made(Material.STEEL, false)).as(new FrameParts.EndCrossmember());
    }

    /** It and its end plates, each a closed form. */
    List<Mesh> meshes() {
        final EndBar bar = frame.end();
        final double thick = frame.thick().of(new FrameParts.EndCrossmember());
        final double out = frame.inside(frame.back());
        final double reach = out - thick;
        final Section section = new Section(-bar.broad(), 0, -bar.high() / 2, bar.high() / 2);
        final Mesh channel = new Channel(new Run(along -> section, reach, -reach), new Places(-reach, reach, APART,
                List.of()).all().reversed(), true, along -> bar.flange(Math.abs(along), reach), thick, bar.bend(),
                List.of()).mesh();
        final List<Mesh> all = new ArrayList<>(List.of(new Across(channel, false).mesh()));
        final double plate = bar.broad() + LONGER;
        for (final int side : List.of(1, -1)) {
            new EndPlate(plate, bar.high() + HIGHER, thick, u -> out, side).meshes()
                    .forEach(m -> all.add(moved(m, plate / 2)));
        }
        return all;
    }

    /** {@code mesh}, {@code ahead} further ahead. */
    private Mesh moved(final Mesh mesh, final double ahead) {
        return new Mesh(mesh.points().stream().map(p -> new Vec3(p.x(), p.y(), p.z() + ahead)).toList(),
                mesh.facings(), mesh.corners());
    }
}
