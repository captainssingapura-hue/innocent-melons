package melons.innocent.extended.stores;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A lead battery, its longer side across the vehicle: a closed plastic case with two studs on it, and its plates
 * inside, in six cells side by side. Its acid is counted as lead, so that it weighs what it should.
 *
 * @param name what it is called
 * @param foot the middle of its underside
 * @param size how big it is
 */
public record Battery(String name, Vec3 foot, Size size) {

    /** Where its plates stand in it. */
    public static final String FOOT = "foot";
    public static final String PLATES = "plates";
    private static final int CELLS = 6;
    /** How far its plates are from its walls, and how much of its height is over them. */
    private static final double CLEAR = 0.5;
    private static final double OVER = 3.5;
    private static final double STUD = 0.48;
    private static final double SEAT = 1.1;
    private static final int ROUND = 16;

    /**
     * How big a battery is, in centimetres.
     *
     * @param across how long its longer side is
     * @param along  how long its shorter is
     * @param high   how high it is, its studs too
     * @param studs  how high those are
     * @param wall   how thick its case is
     * @param plates how many plates a cell has
     * @param thick  how thick one is
     */
    public record Size(double across, double along, double high, double studs, double wall, int plates,
                       double thick) {

        /** The size most trucks have, 13 in by 6.75 by 9.5, of some 30 kg. */
        public Size() {
            this(33, 17.1, 24.1, 1.7, 0.3, 5, 0.298);
        }
    }

    /** Its case and its studs, each a closed form. */
    List<Mesh> meshes() {
        final Shapes shapes = new Shapes(ROUND);
        final double high = size.high() - size.studs();
        final List<Mesh> all = new ArrayList<>(new Walls(foot, size.across(), high, size.along(), size.wall(), true)
                .meshes());
        for (final int side : List.of(1, -1)) {
            final Vec3 at = foot.plus(new Vec3(side * (size.across() / 2 - 3), high, size.along() / 2 - 3));
            all.add(shapes.drum(at, at.plus(new Vec3(0, size.studs() / 3, 0)), SEAT));
            all.add(shapes.drum(at, at.plus(new Vec3(0, size.studs(), 0)), STUD));
        }
        return all;
    }

    /** Its plates, each a closed form. */
    List<Mesh> plates() {
        final Shapes shapes = new Shapes(ROUND);
        final double cell = (size.across() - 2 * size.wall()) / CELLS;
        final double high = size.high() - size.studs() - 2 * size.wall() - OVER;
        final double deep = size.along() - 2 * (size.wall() + CLEAR);
        final List<Mesh> all = new ArrayList<>();
        for (int c = 0; c < CELLS; c++) {
            for (int p = 0; p < size.plates(); p++) {
                final double x = -size.across() / 2 + size.wall() + cell * (c + (p + 0.5) / size.plates());
                all.add(shapes.box(foot.plus(new Vec3(x, size.wall() + high / 2, 0)), size.thick(), high,
                        deep));
            }
        }
        return all;
    }

    /** It but for its plates. */
    public Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(FOOT, foot);
        named.put(PLATES, stood());
        return new Making(new Made(Material.PLASTIC, true)).part(name, Group.ENGINE, false, named,
                new Shapes(ROUND).joined(meshes())).as(new ServiceParts.BatteryCase());
    }

    /** Its plates. */
    public Part inside() {
        return new Making(new Made(Material.LEAD, true)).part(name + "'s plates", Group.ENGINE, false,
                Collections.singletonMap(FOOT, stood()), new Shapes(ROUND).joined(plates()))
                .as(new ServiceParts.BatteryPlates());
    }

    private Vec3 stood() {
        return foot.plus(new Vec3(0, size.wall(), 0));
    }
}
