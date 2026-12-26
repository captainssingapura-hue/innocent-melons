package melons.innocent.road.runs;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.Optional;

/**
 * Where a ski area's joints are put on a sheet to draw its design by, as a trail map draws it: to no scale, and
 * knowing nothing of any land. Across from the sheet's left and down from its top, each a share of the sheet.
 *
 * @param placed each joint's place
 */
public record Sketch(List<Placed> placed) implements Scalar {

    /**
     * A joint's place on the sheet.
     *
     * @param joint  the joint's name
     * @param across how far across, of one
     * @param down   how far down, of one
     */
    public record Placed(String joint, double across, double down) implements Scalar {

        public Placed {
            if (joint == null || !(across >= 0 && across <= 1 && down >= 0 && down <= 1)) {
                throw new IllegalArgumentException("a joint is somewhere on the sheet: " + joint);
            }
        }
    }

    public Sketch {
        placed = List.copyOf(placed);
    }

    /** Where the joint called {@code joint} is put. */
    public Optional<Placed> of(final String joint) {
        return placed.stream().filter(one -> one.joint().equals(joint)).findFirst();
    }

    /** The joints of {@code area} it puts nowhere, by name. */
    public List<String> missing(final SkiArea area) {
        return area.joints().stream().map(Joint::name).filter(name -> of(name).isEmpty()).toList();
    }
}
