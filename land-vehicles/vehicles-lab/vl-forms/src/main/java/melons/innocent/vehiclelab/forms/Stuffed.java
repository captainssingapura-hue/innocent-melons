package melons.innocent.vehiclelab.forms;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Lofting;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Something stuffed, as a cushion is: from one end to the other as wide and as deep as it is said to be at places on
 * the way, its corners round.
 *
 * @param across  the way it is wide
 * @param through the way it is deep
 * @param places  those places, from one end to the other
 */
public record Stuffed(Vec3 across, Vec3 through, List<Stop> places) {

    private static final int SIDES = 40;
    /** How square it is: 2 is an oval. */
    private static final double SQUARE = 5;

    /**
     * How wide and how deep it is at a place.
     *
     * @param middle the place, in its middle
     * @param wide   how far off that its sides are
     * @param deep   and its faces
     */
    public record Stop(Vec3 middle, double wide, double deep) {
    }

    /** It. */
    public Mesh mesh() {
        final Forming forming = new Forming(places.get(places.size() / 2).middle());
        final Lofting lofting = new Lofting(forming);
        final List<List<Vec3>> rings = new ArrayList<>();
        places.forEach(p -> rings.add(lofting.ring(p.middle(), across, through, p.wide(), p.deep(), SQUARE, SIDES)));
        lofting.lofted(rings);
        return forming.formed();
    }
}
