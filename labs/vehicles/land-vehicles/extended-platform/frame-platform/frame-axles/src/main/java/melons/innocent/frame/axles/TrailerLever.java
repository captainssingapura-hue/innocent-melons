package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The lever between a trailer's two axles that shares the load between them: rocking on its hanger's pivot, the first
 * axle's spring under the shoe at its front end and the second's under that at its back, so that one wheel over a bump
 * presses the other down. Two cheeks and what is across between them.
 *
 * @param points where all of it is
 */
record TrailerLever(TrailerPoints points) {

    static final String NAME = "spring lever";
    static final String PIVOT = "pivot";
    static final String AHEAD = "front shoe";
    static final String BEHIND = "back shoe";
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final int ROUND = 32;
    /** Its cheeks: where they begin each way of its middle, how thick they are. */
    private static final double IN = 4;
    private static final double THICK = 0.8;
    /** Its outline from its pivot: to its ends, up and down, and how far in it is shallow. */
    private static final double END = 21;
    private static final double OVER = 9.2;
    private static final double UNDER = -5.3;
    private static final double SHALLOW = 13;
    /** Round its pivot, and the bolt under a spring's end when it is lifted. */
    private static final double BOSS = 3.4;
    private static final double BORE = 1.95;
    private static final double REST = 1.2;
    private static final double REST_AT = 17.1;
    private static final double REST_UP = -3.2;

    Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(PIVOT, points.pivot());
        named.put(AHEAD, points.leverShoe(true));
        named.put(BEHIND, points.leverShoe(false));
        return new Making(new Made(Material.STEEL, false)).part(NAME, Group.SPRINGS, true, named, mesh())
                .as(new AxleParts.SpringLever());
    }

    private Mesh mesh() {
        final Vec3 pivot = points.pivot();
        final Shapes shapes = new Shapes(ROUND);
        final List<Spot> cheek = List.of(new Spot(-END, UNDER), new Spot(-SHALLOW, UNDER), new Spot(-6, UNDER + 0.7),
                new Spot(6, UNDER + 0.7), new Spot(SHALLOW, UNDER), new Spot(END, UNDER), new Spot(END, OVER),
                new Spot(-END, OVER));
        final List<Mesh> made = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            made.add(new Plate(cheek, List.of(new Outlines(ROUND).circle(new Spot(0, 0), BOSS)), pivot.plus(
                    ACROSS.times(side * (IN + THICK / 2))), new Vec3(0, 0, 1), new Vec3(0, 1, 0), THICK).mesh());
            made.add(across(shapes, points.leverShoe(side > 0), points.round()));
            made.add(across(shapes, pivot.plus(new Vec3(0, REST_UP, side * REST_AT)), REST));
        }
        made.add(new Sleeve(pivot, ACROSS, 2 * (IN + THICK), BOSS, BORE, ROUND).mesh());
        return shapes.joined(made);
    }

    private Mesh across(final Shapes shapes, final Vec3 at, final double round) {
        return shapes.drum(at.minus(ACROSS.times(IN)), at.plus(ACROSS.times(IN)), round);
    }
}
