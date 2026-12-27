package melons.innocent.rack.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.rack.existences.RackParts;
import melons.innocent.rack.spec.Bed;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The rack's bed: cast iron, hollow under its top, its slots wider below than above so a bolt's head is caught in them.
 *
 * @param bed   its figures
 * @param along where its middle is, along the vehicle
 */
record BedPart(Bed bed, double along) {

    static final String NAME = "rack bed";
    /** A slot: half as wide as it is at the top and lower down, and how deep each is. */
    static final double NECK = 1.15;
    static final double NECK_DEEP = 3;
    static final double WIDER = 2.1;
    static final double WIDER_DEEP = 2.2;
    /** How thick the iron is round the hollows. */
    private static final double WALL = 2;

    /** It, joined to what stands on it at {@code points}. */
    Part part(final Map<String, Vec3> points) {
        return new Making(new Made(Material.IRON, true)).root(NAME, Group.RACK, points, mesh())
                .as(new RackParts.Bed());
    }

    private Mesh mesh() {
        return new Plate(outline(), hollows(), new Vec3(0, 0, along), new Vec3(1, 0, 0), new Vec3(0, 1, 0),
                bed.length()).mesh();
    }

    /** Its section, seen from behind the vehicle: along its bottom, then back over its top, down into each slot. */
    private List<Spot> outline() {
        final double side = bed.wide() / 2;
        final double top = bed.high();
        final List<Spot> spots = new ArrayList<>(List.of(new Spot(-side, 0), new Spot(side, 0), new Spot(side, top)));
        for (final double x : slots().reversed()) {
            spots.add(new Spot(x + NECK, top));
            spots.add(new Spot(x + NECK, top - NECK_DEEP));
            spots.add(new Spot(x + WIDER, top - NECK_DEEP));
            spots.add(new Spot(x + WIDER, top - NECK_DEEP - WIDER_DEEP));
            spots.add(new Spot(x - WIDER, top - NECK_DEEP - WIDER_DEEP));
            spots.add(new Spot(x - WIDER, top - NECK_DEEP));
            spots.add(new Spot(x - NECK, top - NECK_DEEP));
            spots.add(new Spot(x - NECK, top));
        }
        spots.add(new Spot(-side, top));
        return spots;
    }

    /** One under each slot, a wall between it and the next. */
    private List<List<Spot>> hollows() {
        final double half = (bed.between() - WALL) / 2;
        final double top = bed.high() - NECK_DEEP - WIDER_DEEP - WALL;
        return slots().stream().map(x -> List.of(new Spot(x - half, WALL), new Spot(x + half, WALL),
                new Spot(x + half, top), new Spot(x - half, top))).toList();
    }

    /** Every slot, from the left. */
    private List<Double> slots() {
        final List<Double> all = new ArrayList<>(bed.slotsOut().reversed().stream().map(x -> -x).toList());
        all.addAll(bed.slotsOut());
        return all;
    }
}
