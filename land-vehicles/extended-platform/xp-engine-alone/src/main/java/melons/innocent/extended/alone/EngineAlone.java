package melons.innocent.extended.alone;

import melons.innocent.extended.running.Motor;
import melons.innocent.extended.running.Retarder;
import melons.innocent.extended.travel.Posture;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Part;
import melons.innocent.sound.core.Voice;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * An engine by itself, whatever it is and whatever it will be put in: its parts, how hard it pulls and what it sounds
 * like, all of the one engine. Whatever has an engine takes it as this, a bench or a vehicle, and has none of it over
 * again.
 *
 * @param <S> what its voice keeps between steps
 */
public interface EngineAlone<S> {

    /** What it is called, in a few words. */
    String title();

    /** Its parts, put together at rest, its crank on the floor. */
    Assembled built();

    /** How high its crank is to be put for all of it to be over the floor, in centimetres. */
    double raised();

    /** Whether {@code part} closes it in, so that what turns inside is seen only through it or without it. */
    boolean closing(Part part);

    /**
     * Where each part that moves has got to with its crank turned {@code degrees} on from rest, its own brake on in
     * {@code braking} of its cylinders.
     */
    Posture turned(double degrees, double braking);

    /** How hard it pulls, and how fast it may turn. */
    Motor motor();

    /** Its own brake, where it has one. */
    Optional<Retarder> brake();

    /** How much of all its boost there is as {@code facts} have it; none where nothing blows it. */
    OptionalDouble boost(EngineFacts facts);

    /** What its voice is made from. */
    PistonSpec spec();

    /** It heard, its chances drawn from {@code seed}. */
    Voice<EngineFacts, S> voice(long seed);
}
