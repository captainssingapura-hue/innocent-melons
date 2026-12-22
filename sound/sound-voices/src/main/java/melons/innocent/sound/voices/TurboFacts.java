package melons.innocent.sound.voices;

/**
 * What a turbocharger's voice is told of a moment, by whatever drives the engine: how fast the engine turns, how far
 * its throttle is open as its cylinders get it, and how much boost the charger makes, from nought, none, to one, all
 * it can. The boost is the drivetrain's own, so what makes the engine pull harder is what is heard.
 *
 * @param revs     how fast the engine turns, in turns a minute
 * @param throttle how far its throttle is open, nought to one
 * @param boost    how much boost the charger makes, nought to one
 */
public record TurboFacts(double revs, double throttle, double boost) {

    public TurboFacts {
        if (!(revs >= 0 && revs < 50_000 && throttle >= 0 && throttle <= 1 && boost >= 0 && boost <= 1)) {
            throw new IllegalArgumentException("an engine turning, its throttle and its boost within reach: " + revs
                    + ", " + throttle + ", " + boost);
        }
    }
}
