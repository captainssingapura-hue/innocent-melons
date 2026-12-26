package melons.innocent.sound.voices;

import java.util.List;
import java.util.Optional;

/**
 * A piston engine as its voice needs it, plainly: its cylinders, each with when it fires over the cycle and its own
 * pipe; the turbine its pipes meet at, where it has one; the silencer the pipes meet in and the tail after it, out to
 * the open air; its intake; how fast it idles and where it is limited; how long, in degrees of crank, the first gush
 * out of an opening exhaust valve lasts; how far after a cylinder fires its intake opens; and how what it is made of is
 * mixed. In degrees, turns a minute and the units of each part.
 *
 * @param name       what it is called
 * @param cycle      how many degrees of crank its cycle takes: 720 for four strokes
 * @param cylinders  its cylinders
 * @param silencer   the chamber its pipes meet in
 * @param tail       the pipe from the chamber out to the open air
 * @param intake     the tube it breathes in through
 * @param idle       how fast it idles
 * @param limit      where its limiter cuts in
 * @param blowdown   how long the exhaust's first gush lasts, in degrees of crank
 * @param intakeOpen how far after each cylinder fires its intake opens, in degrees of crank
 * @param turbine    the turbine its pipes meet at before the silencer: none fitted, of an engine breathing freely
 * @param voicing    how its exhaust, its thump and its intake are mixed
 * @param diesel     what it has that is a diesel's, if it is one
 */
public record PistonSpec(String name, double cycle, List<Cylinder> cylinders, Silencer silencer, Tube tail,
                         Tube intake, double idle, double limit, double blowdown, double intakeOpen,
                         Turbine turbine, Voicing voicing, Optional<Diesel> diesel) {

    public PistonSpec {
        cylinders = List.copyOf(cylinders);
        if (cylinders.isEmpty() || !(cycle > 0) || cylinders.stream().anyMatch(c -> c.fires() >= cycle)) {
            throw new IllegalArgumentException(name + ": some cylinders, each firing within its cycle");
        }
        if (!(idle > 0 && limit > idle && blowdown > 0 && blowdown < cycle && intakeOpen >= 0
                && intakeOpen < cycle)) {
            throw new IllegalArgumentException(name + ": revs up from its idle to its limit, its valves within the"
                    + " cycle");
        }
    }

    /** A petrol engine. */
    public PistonSpec(final String name, final double cycle, final List<Cylinder> cylinders, final Silencer silencer,
                      final Tube tail, final Tube intake, final double idle, final double limit,
                      final double blowdown, final double intakeOpen, final Turbine turbine, final Voicing voicing) {
        this(name, cycle, cylinders, silencer, tail, intake, idle, limit, blowdown, intakeOpen, turbine, voicing,
                Optional.empty());
    }

    /** An engine breathing freely, no turbine where its pipes meet, mixed as the twin first was. */
    public PistonSpec(final String name, final double cycle, final List<Cylinder> cylinders, final Silencer silencer,
                      final Tube tail, final Tube intake, final double idle, final double limit,
                      final double blowdown, final double intakeOpen) {
        this(name, cycle, cylinders, silencer, tail, intake, idle, limit, blowdown, intakeOpen, new Turbine(),
                new Voicing());
    }

    /** How many times a second its cylinders fire, all told, at {@code revs}. */
    public double firing(final double revs) {
        return revs / 60 * 360 / cycle * cylinders.size();
    }

    /** How many times a second its whole cycle comes round at {@code revs}. */
    public double cycles(final double revs) {
        return revs / 60 * 360 / cycle;
    }

    /** It with {@code others} for cylinders, everything else the same: an engine fired otherwise, to compare. */
    public PistonSpec with(final List<Cylinder> others) {
        return new PistonSpec(name, cycle, others, silencer, tail, intake, idle, limit, blowdown, intakeOpen, turbine,
                voicing, diesel);
    }

    /** It with {@code fitted} where its pipes meet, everything else the same. */
    public PistonSpec with(final Turbine fitted) {
        return new PistonSpec(name, cycle, cylinders, silencer, tail, intake, idle, limit, blowdown, intakeOpen,
                fitted, voicing, diesel);
    }

    /** It mixed as {@code mixed} says, everything else the same. */
    public PistonSpec with(final Voicing mixed) {
        return new PistonSpec(name, cycle, cylinders, silencer, tail, intake, idle, limit, blowdown, intakeOpen,
                turbine, mixed, diesel);
    }

    /** It with {@code others} for its silencer, everything else the same. */
    public PistonSpec with(final Silencer others) {
        return new PistonSpec(name, cycle, cylinders, others, tail, intake, idle, limit, blowdown, intakeOpen,
                turbine, voicing, diesel);
    }
}
