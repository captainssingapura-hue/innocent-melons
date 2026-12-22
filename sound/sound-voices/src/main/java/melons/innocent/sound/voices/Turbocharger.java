package melons.innocent.sound.voices;

/**
 * A turbocharger as its voice needs it, apart from the engine it blows: the note its compressor whistles at, spinning
 * flat out, and how much of that it still sings at with no boost; how quickly its shaft comes up to the speed the boost
 * asks of it and how slowly it coasts down, the wheel's own lag on top of the boost's; how loud its whistle and the
 * rush of air through it are at full boost; how loud the hiss is when its valve lets the boost go, and how long that
 * takes to die away, with how much of it flutters; and when the valve blows: the throttle shut past so much, on at
 * least so much boost. Its turbine, where the engine's pipes meet, is the engine's ({@link Turbine}).
 *
 * <p>Its figures, but the whistle's note and the hiss's loudness where they are said, are Claude's estimates, set by
 * the spectrum: a road car's turbocharger, heard from inside the car.
 *
 * @param whistle   the note its compressor whistles at, spinning flat out, in hertz
 * @param idling    the share of that note it whistles at with no boost
 * @param spinUp    how long its shaft takes to come most of the way up to speed, in seconds
 * @param spinDown  how long it takes to coast most of the way down, in seconds
 * @param sings     how loud its whistle is at full boost
 * @param rushes    how loud the rush of air through it is at full boost
 * @param dump      how loud its valve's hiss is, letting full boost go
 * @param hiss      how long the hiss takes to die most of the way away, in seconds
 * @param flutter   how much of the hiss flutters, nought for a clean blow-off
 * @param shut      the throttle its valve blows at, shut past it
 * @param blows     the least boost its valve blows on
 */
public record Turbocharger(double whistle, double idling, double spinUp, double spinDown, double sings,
                           double rushes, double dump, double hiss, double flutter, double shut, double blows) {

    public Turbocharger {
        if (!(whistle > 0 && idling >= 0 && idling < 1 && spinUp > 0 && spinDown > 0 && sings >= 0 && rushes >= 0
                && dump >= 0 && hiss > 0 && flutter >= 0 && flutter <= 1 && shut > 0 && shut < 1 && blows >= 0
                && blows < 1)) {
            throw new IllegalArgumentException("a turbocharger whistling at some note, its valve blowing within"
                    + " reach: " + whistle + " Hz, " + shut + ", " + blows);
        }
    }

    /** One whistling at {@code whistle} hertz flat out, its valve's hiss as loud as {@code dump}; the rest usual. */
    public Turbocharger(final double whistle, final double dump) {
        this(whistle, 0.15, 0.12, 0.5, 0.035, 0.05, 0.6 * dump, 0.25, 0.3, 0.25, 0.3);
    }

    /** A road car's: whistling at 5,200 Hz flat out, its valve's hiss at the usual loudness. */
    public Turbocharger() {
        this(5_200, 1);
    }

    /** The note it whistles at with its shaft {@code shaft} of the way up to full speed, in hertz. */
    public double note(final double shaft) {
        return whistle * (idling + (1 - idling) * shaft);
    }
}
