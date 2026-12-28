package melons.innocent.frame.trailer.spec;

import com.example.fxsuite.taxonomy.Leaf;

import java.util.List;

/**
 * A flat plate lying level that ties a crossmember, or what is at a frame's end, to a beam; one each side, said as the
 * right one. In centimetres.
 *
 * @param name    what it is called
 * @param kind    what kind of part it is
 * @param to      what else than the beam it is welded to
 * @param corners it seen from above, round
 * @param level   how high the side of it that is laid against something is over the ground
 * @param over    whether it lies on that; else it is under it
 */
public record LevelPlate(String name, Leaf<?> kind, String to, List<PlateCorner> corners, double level,
                         boolean over) {

    public LevelPlate {
        corners = List.copyOf(corners);
        if (corners.size() < 3) {
            throw new IllegalArgumentException(name + ": a plate of three corners at least");
        }
    }
}
