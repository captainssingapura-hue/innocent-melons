package melons.innocent.grounds.walk;

import java.util.Optional;

/**
 * How a land's peaks come by their names, and how high over the sea its height nothing is, centimetres: what a
 * sign over a peak says goes by both.
 */
public record Called(Naming naming, double datum) {

    /** A land of no place: nothing names its peaks, and its heights are its own. */
    public Called() {
        this(summit -> Optional.empty(), 0);
    }
}
