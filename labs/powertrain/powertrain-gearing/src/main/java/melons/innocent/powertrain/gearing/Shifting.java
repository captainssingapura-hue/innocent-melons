package melons.innocent.powertrain.gearing;

import melons.innocent.powertrain.running.Motor;

/**
 * When a gearbox changes, as it is set for the engine it is behind; all in turns a minute.
 *
 * @param easy   how fast it lets the engine turn before it changes up, the pedal hardly down
 * @param hard   the same, the pedal all the way down
 * @param lugs   under how fast it changes down, the pedal hardly down
 * @param sooner the same, the pedal all the way down
 * @param over   how many gears up it goes at once at most, the pedal down
 * @param bends  how each goes from the one to the other as the pedal goes down: one, evenly; more, later
 */
public record Shifting(double easy, double hard, double lugs, double sooner, int over, double bends) {

    public Shifting {
        if (!(lugs > 0 && easy > lugs && hard > sooner && hard >= easy && sooner >= lugs && over > 0 && bends > 0)) {
            throw new IllegalArgumentException("up at more than down: " + easy + ", " + hard + ", " + lugs + ", "
                    + sooner);
        }
    }

    /** As a car's or a pickup's is set for {@code motor}, on to nearly its limit; Claude's estimates. */
    public Shifting(final Motor motor) {
        this(motor.idle() + 1_000, 0.96 * motor.limit(), motor.idle() + 350, 0.5 * motor.limit(), 1, 1.5);
    }

    /** Over how fast it changes up, the {@code pedal} so far down. */
    double up(final double pedal) {
        return easy + (hard - easy) * Math.pow(pedal, bends);
    }

    /** Under how fast it changes down. */
    double down(final double pedal) {
        return lugs + (sooner - lugs) * Math.pow(pedal, bends);
    }
}
