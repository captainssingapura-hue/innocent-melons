package melons.innocent.core.vehicles;

/**
 * What feeds the motors of something turned by them: a generator on an engine, and a battery beside it that gives what
 * comes and goes quicker than an engine can, and all of it once the engine fails. In joules, watts and kilograms.
 *
 * @param holds     how much the battery holds
 * @param gives     how much it gives for as long as there is any in it
 * @param bursts    and for a moment
 * @param takes     how much it takes at the most, being charged
 * @param generates how much of what the engine turns it with the generator gives, as a share
 * @param turns     how much of what they are fed the motors turn with, as a share
 * @param fuel      how much fuel there is
 */
public record Electric(double holds, double gives, double bursts, double takes, double generates, double turns,
                       double fuel) {

    public Electric {
        if (!(holds > 0 && gives > 0 && bursts >= gives && takes > 0 && fuel >= 0)) {
            throw new IllegalArgumentException("a battery holds some, gives it and takes it");
        }
        if (!(generates > 0 && generates <= 1 && turns > 0 && turns <= 1)) {
            throw new IllegalArgumentException("some is lost on the way, and none is won: " + generates + ", " + turns);
        }
    }
}
