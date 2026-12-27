package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * What turns a push one way into a push the other: a hub on its pivot, an arm out to each of what pushes it and what
 * it pushes, and at the end of either a roller or a rounded nose, whatever meets it there.
 *
 * @param hub   what is round its pivot
 * @param arms  its arms
 * @param ends  what is on their ends
 * @param round how many flat sides it is round in
 * @param made  what it is made of
 */
public record RockerArm(Hub hub, List<Arm> arms, List<Roller> ends, int round, Made made) {

    private static final Vec3 ALONG = new Vec3(0, 0, 1);

    public RockerArm {
        arms = List.copyOf(arms);
        ends = List.copyOf(ends);
    }

    /**
     * What is round its pivot.
     *
     * @param at     where its pivot is
     * @param radius how far round it is
     * @param hole   how far round its hole is
     * @param wide   how wide it is, along the pivot
     */
    public record Hub(Spot at, double radius, double hole, double wide) {
    }

    /**
     * An arm, from as far round as the hub to its end: one plate, or a fork of two with room between them for what
     * goes round there.
     *
     * @param to     where its end's middle is
     * @param radius how far round its end is
     * @param thick  how thick a plate is
     * @param off    how far either side of the rocker's middle a fork's plates' middles are; nought for one plate
     */
    public record Arm(Spot to, double radius, double thick, double off) {
    }

    /**
     * What is on an end of it.
     *
     * @param at     where its middle is
     * @param radius how far round it is
     * @param half   half its width
     */
    public record Roller(Spot at, double radius, double half) {
    }

    /** It, called {@code name}, a spot of its drawing {@code at}, which runs {@code across} and {@code up}. */
    public Part part(final String name, final Function<Spot, Vec3> at, final Vec3 across, final Vec3 up) {
        final Shapes shapes = new Shapes(round);
        final Vec3 pivot = at.apply(hub.at());
        final List<Mesh> forms = new ArrayList<>();
        for (final Arm arm : arms) {
            final Outlines outlines = new Outlines(round);
            final List<Spot> spots = new ArrayList<>(outlines.circle(hub.at(), hub.radius()));
            spots.addAll(outlines.circle(arm.to(), arm.radius()));
            for (final double off : arm.off() > 0 ? List.of(arm.off(), -arm.off()) : List.of(0.0)) {
                forms.add(new Plate(new Hull(spots).outline(), List.of(outlines.circle(hub.at(), hub.hole())),
                        at.apply(new Spot(0, 0)).plus(ALONG.times(off)), across, up, arm.thick()).mesh());
            }
        }
        forms.add(new Sleeve(pivot, ALONG, hub.wide(), hub.radius(), hub.hole(), round).mesh());
        for (final Roller end : ends) {
            final Vec3 middle = at.apply(end.at());
            final Vec3 wide = new Vec3(0, 0, end.half());
            forms.add(shapes.drum(middle.minus(wide), middle.plus(wide), end.radius()));
        }
        return new Part(name, Group.ENGINE, false, List.of(new Point("pivot", pivot)), shapes.joined(forms), made)
                .as(new EngineParts.RockerArm());
    }
}
