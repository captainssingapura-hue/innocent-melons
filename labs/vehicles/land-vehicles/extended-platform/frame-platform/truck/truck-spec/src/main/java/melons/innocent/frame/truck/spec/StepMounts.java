package melons.innocent.frame.truck.spec;

import melons.innocent.frame.spec.Mount;

import java.util.List;

/**
 * Where on a truck's rails what it is climbed into by is held, the same on both: under the cab's door, one place
 * between the cab's front bracket and that of the front spring's shackle, and one behind what carries the exhaust
 * fluid's tank on the left, ahead of the exhaust box's rear arm on the right. Along ahead of the front axle, in
 * centimetres; chosen.
 *
 * @param all the places, the front one first
 */
public record StepMounts(List<Mount> all) {

    /**
     * A place.
     *
     * @param name  what is held there
     * @param along where it is
     */
    public record Mount(String name, double along) {
    }

    public StepMounts {
        all = List.copyOf(all);
    }

    /** Every truck's. */
    public StepMounts() {
        this(List.of(new Mount("front step hanger", -62), new Mount("rear step hanger", -154.5)));
    }
}
