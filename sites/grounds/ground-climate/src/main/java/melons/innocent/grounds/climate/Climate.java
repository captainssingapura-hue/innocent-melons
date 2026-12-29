package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How warm and how wet a place is over the year.
 *
 * @param warm  the mean of a month, in degrees Celsius
 * @param high  how high over the sea it is as warm as that, in metres
 * @param falls what falls in a month, as rain or as snow, in millimetres of water
 */
public record Climate(Months warm, double high, Months falls) implements Scalar {

    public Climate {
        if (falls.january() < 0 || falls.july() < 0) {
            throw new IllegalArgumentException("less than nothing cannot fall: " + falls);
        }
    }

    /** So many degrees warmer, and with so many times as much falling. */
    Climate moved(final double warmer, final double wetter) {
        return new Climate(warm.more(warmer), high, falls.times(wetter));
    }
}
