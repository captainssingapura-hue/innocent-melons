package melons.innocent.core.flying;

import melons.innocent.core.free.Bulk;
import melons.innocent.core.motion.Spot;

/**
 * Something that can be carried on a hook.
 *
 * @param mass    how heavy it is, in kilograms
 * @param turning how hard it is to turn about its middle
 * @param bulk    what of it comes to things, about its middle of mass
 * @param drag    its drag area, in square metres
 * @param ring    how far over its middle what it hangs by comes together, in metres
 * @param foot    how far under its middle its foot is
 */
public record Load(double mass, Spot turning, Bulk bulk, double drag, double ring, double foot) {

    /** How far round its middle anything of it reaches. */
    double reach() {
        return bulk.feelers().stream().mapToDouble(Spot::length).max().orElse(0);
    }
}
