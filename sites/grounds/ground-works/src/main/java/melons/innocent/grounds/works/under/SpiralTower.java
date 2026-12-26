package melons.innocent.grounds.works.under;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * A spiral tower, as specified: for roads that wind round and round one middle over themselves. It is built as any
 * tower is, with columns from the ground to its top, a beam from column to column under every floor, and floors; but
 * each of its floors is one road's all the way up, a spiral, and has its surface from that. The columns stand in rings
 * round the middle, on either side of each road; one between two roads is for both. In metres, the heights over the
 * sea.
 *
 * @param name     what it is called
 * @param supports what lies on it, one after another the way it goes; another floor begins where one does not go on
 * @param middle   where its middle is
 * @param rings    how far round the middle each ring of columns is, the least first
 * @param column   how wide a column is
 * @param beam     how wide a beam is, and how deep
 * @param floor    how deep its floors are
 * @param columns  its columns
 */
public record SpiralTower(String name, List<Part> supports, Middle middle, List<Double> rings, Section column,
                          Section beam, Floor floor, List<Column> columns) implements Supporting {

    /** Where something is on the map, east and north of its middle. */
    public record Middle(double x, double z) implements Scalar {
    }

    /** Something cut across: of a column, away from the middle and round it; of a beam, how wide and how deep. */
    public record Section(double one, double other) implements Scalar {

        public Section {
            if (!(one > 0 && other > 0)) {
                throw new IllegalArgumentException("some way wide either way: " + one + ", " + other);
            }
        }
    }

    /** A slab so thick, and a girder under its middle so wide and deep. */
    public record Floor(double slab, double wide, double deep) implements Scalar {

        public Floor {
            if (!(slab > 0 && wide > 0 && deep > 0)) {
                throw new IllegalArgumentException("a floor is some way thick: " + slab + ", " + wide + ", " + deep);
            }
        }

        /** How deep the two are. */
        public double all() {
            return slab + deep;
        }
    }

    /**
     * A column.
     *
     * @param ring which ring it stands in, the innermost first
     * @param way  which way it is from the middle, in degrees from north
     * @param foot how high it begins, in the land
     * @param top  and how high it ends
     */
    public record Column(int ring, double way, double foot, double top) implements Scalar {

        public Column {
            if (!(ring >= 0 && top > foot)) {
                throw new IllegalArgumentException("a column is in a ring, and goes up: " + ring + ", " + foot + ", "
                        + top);
            }
        }
    }

    public SpiralTower {
        supports = List.copyOf(supports);
        rings = List.copyOf(rings);
        columns = List.copyOf(columns);
        for (int k = 1; k < rings.size(); k++) {
            if (!(rings.get(k) > rings.get(k - 1))) {
                throw new IllegalArgumentException("the rings of " + name + " are told from within: " + rings);
            }
        }
        final int many = rings.size();
        if (supports.isEmpty() || many < 2 || columns.stream().anyMatch(one -> one.ring() >= many)) {
            throw new IllegalArgumentException(name + " supports something, between rings that its columns stand in");
        }
    }

    /** Each way from the middle that it has columns in. */
    List<Double> ways() {
        return columns.stream().map(Column::way).distinct().sorted().toList();
    }
}
