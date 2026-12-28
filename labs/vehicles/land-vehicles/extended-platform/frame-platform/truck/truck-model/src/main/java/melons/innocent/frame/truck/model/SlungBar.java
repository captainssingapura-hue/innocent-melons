package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.truck.spec.RadiatorSling;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a truck's radiator stands in, as it is made ({@link RadiatorSling}): a square tube, and a plate welded on each
 * end of it. Its own frame is down the frame's middle, as high as the rails' middle. Its points: where each plate is on
 * its horn, and where the radiator stands on it on either side.
 *
 * @param frame the frame it is of
 */
public record SlungBar(TruckFrame frame) {

    /** The points it is held by and carries by. */
    static final String HORN = "horn, right";
    public static final String RADIATOR = "radiator, right";
    private static final int ROUND = 24;
    private static final double GAP = 0.02;
    /** How far its bolts are from its plates' edges. */
    private static final double EDGE = 2.2;
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final Vec3 UP = new Vec3(0, 1, 0);

    /** It. */
    public Part part() {
        final RadiatorSling is = frame.sling();
        final double top = is.top() - frame.middle();
        return new Part(TruckFrame.RADIATOR, Group.FRAME, false, List.of(new Point(HORN, new Vec3(is.out(), 0, 0)),
                new Point("horn, left", new Vec3(-is.out(), 0, 0)),
                new Point(RADIATOR, new Vec3(is.rests(), top, 0)),
                new Point("radiator, left", new Vec3(-is.rests(), top, 0))),
                new Shapes(ROUND).joined(meshes()), new Made(Material.STEEL, false))
                .as(new FrameParts.RadiatorCrossmember());
    }

    /** Its tube, its plates and its bolts' heads, each a closed form. */
    List<Mesh> meshes() {
        final RadiatorSling is = frame.sling();
        final double thick = frame.thick().of(new FrameParts.RadiatorCrossmember());
        final double top = is.top() - frame.middle();
        final double low = top - is.high();
        final double high = is.plates() - frame.middle();
        final double in = is.out() - GAP - thick;
        final List<Mesh> all = new ArrayList<>(List.of(new Plate(square(is.wide() / 2, is.high() / 2), List.of(square(
                is.wide() / 2 - thick, is.high() / 2 - thick)), new Vec3(0, (top + low) / 2, 0), AHEAD, UP, 2 * in)
                .mesh()));
        for (final int side : List.of(1, -1)) {
            all.add(new Shapes(ROUND).box(new Vec3(side * (in + thick / 2), (low + high) / 2, 0), thick, high - low,
                    is.wide()));
            for (final int ahead : List.of(1, -1)) {
                for (final double up : new double[] {high - EDGE, high - 3 * EDGE}) {
                    all.add(new BoltHead().on(new Vec3(side * in, up, ahead * (is.wide() / 2 - EDGE)),
                            new Vec3(-side, 0, 0)));
                }
            }
        }
        return all;
    }

    private List<Spot> square(final double wide, final double high) {
        return List.of(new Spot(-wide, -high), new Spot(wide, -high), new Spot(wide, high), new Spot(-wide, high));
    }
}
