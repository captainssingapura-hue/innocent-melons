package melons.innocent.lifts.motion;

import java.util.OptionalInt;

/**
 * What a car is told at a tick.
 *
 * @param to      the landing it is to go to; nothing, where nobody wants it
 * @param opens   whether it is to open where it stands
 * @param load    how much is in it, in kilograms
 * @param held    whether something is in the car's way
 * @param blocked whether something is in the way of a door
 */
public record Wanted(OptionalInt to, boolean opens, double load, boolean held, boolean blocked) {
}
