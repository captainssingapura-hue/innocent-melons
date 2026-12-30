package melons.innocent.demos.roads.ride;

import melons.innocent.core.vehicles.Sheet;

import java.util.List;
import java.util.Optional;

/**
 * How large a vehicle is to whoever takes a picture of it.
 *
 * @param sheet it
 * @param drawn what it draws, if it draws any
 * @param fans  its rotors, if it has any
 */
record Large(Sheet sheet, Optional<Sheet> drawn, List<RoughShown.Fanned> fans) {

    private static final double CM = 100;
    /** How many times as wide as high a picture is: what stands high fills one sooner than what is as long. */
    private static final double WIDER = 16.0 / 9;

    /** How far over its middle of mass the middle of it is, in centimetres. */
    double over() {
        return ((sheet.most().up() + sheet.least().up()) / 2 - sheet.weight().high()) * CM;
    }

    /** How many metres of a picture's width it takes: from end to end of all of it, or for how high it is. */
    double metres() {
        double back = sheet.least().along();
        double front = sheet.most().along();
        for (final RoughShown.Fanned fan : fans) {
            back = Math.min(back, (fan.hub().z() - fan.reach()) / CM);
            front = Math.max(front, (fan.hub().z() + fan.reach()) / CM);
        }
        final double behind = drawn.map(one -> one.most().along() - one.least().along()).orElse(0.0);
        return Math.max(front - back + behind, (sheet.most().up() - sheet.least().up()) * WIDER);
    }
}
