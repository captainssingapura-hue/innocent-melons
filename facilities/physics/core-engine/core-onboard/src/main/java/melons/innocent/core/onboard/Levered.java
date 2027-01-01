package melons.innocent.core.onboard;

import java.util.OptionalDouble;

import melons.innocent.core.flying.Controls;

/**
 * What whoever flies an aeroplane has set by its levers that its system on board sees to otherwise: each is nothing
 * for as long as it is left to that. What is set stays so, but for what it could not bear, or would come to grief by.
 *
 * @param flaps  how far down its flaps are to be, of all the way
 * @param legs   and its legs
 * @param spoils how far open what spoils its lift is
 * @param slows  how quickly it is to lose its speed once it has come down, in metres a second each second: it brakes
 *               itself as hard as that takes, beside all else that holds it back
 */
public record Levered(OptionalDouble flaps, OptionalDouble legs, OptionalDouble spoils, OptionalDouble slows) {

    /** How many times as fast as it lands it may go with its flaps up, for them to be let down at all; and how much of
     * that less for them all down. */
    private static final double BEARS = 2.15;
    private static final double LESS = 0.78;
    /** How far what spoils its lift may be open in the air. */
    private static final double AIRBORNE = 0.6;
    /** With more of its power on than this it is to go off, and nothing on it is left open. */
    private static final double GOES = 0.5;

    /** All of it left to that. */
    public Levered() {
        this(OptionalDouble.empty(), OptionalDouble.empty(), OptionalDouble.empty(), OptionalDouble.empty());
    }

    /** What is to be known of it for that: with its flaps no further down it has to go faster. */
    Figures knows(final Figures of) {
        return flaps.isPresent() ? of.flapped(flaps.getAsDouble()) : of;
    }

    /** {@code does}, but for what is set, it going as {@code now} and flown by {@code was} till now. */
    Controls over(final Controls does, final Controls was, final Figures of, final Readings now) {
        final Controls flapped = flaps.isPresent() ? does.flapped(new Stages(of.speeds().stops()).borne(flaps
                .getAsDouble(), (BEARS - now.speed() / of.speeds().lands()) / LESS, was.flaps())) : does;
        final Controls legged = legs.isPresent() && !now.rolling() ? flapped.legged(legs.getAsDouble()) : flapped;
        return spoils.isPresent() ? legged.spoiled(!now.rolling() ? Math.min(AIRBORNE, spoils.getAsDouble()) : does
                .power() > GOES ? 0 : spoils.getAsDouble()) : legged;
    }
}
