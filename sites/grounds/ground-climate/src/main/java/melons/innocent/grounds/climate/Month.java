package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.Scalar;

/** A month of the year, by its number: 1 is January. */
public record Month(int number) implements Scalar {

    /** How many there are. */
    public static final int ALL = 12;

    public Month {
        if (number < 1 || number > ALL) {
            throw new IllegalArgumentException("a year has no month " + number);
        }
    }
}
