package melons.innocent.demos.roads.ride;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import melons.innocent.core.flying.Controls;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Bent;
import melons.innocent.core.vehicles.Hung;
import melons.innocent.core.vehicles.Wing;

/**
 * An aircraft's wings as they are drawn at a moment, between two steps: what is hinged to them turned as it is flown,
 * and those that bend bent up as they bear it, with what is hinged to them there.
 *
 * @param before the one step
 * @param now    and the next
 * @param wings  its wings, tail and fins
 * @param on     how far between the two
 */
record WingsShown(Flight before, Flight now, List<Wing> wings, RoughShown.Blend on) {

    /** No wing is drawn bearing more times the aircraft's weight than this, nor that share of it the wrong way. */
    private static final double MOST = 2.5;
    private static final double LEAST = -0.5;

    List<RoughShown.Fanned> all() {
        final double bears = Math.clamp(on.on(before.bears(), now.bears()), LEAST, MOST);
        final List<RoughShown.Fanned> all = new ArrayList<>();
        for (final Wing wing : wings) {
            final List<Bent> lengths = wing.bent();
            final List<RoughShown.Fanned> bent = bent(wing, lengths, bears);
            all.addAll(bent);
            for (final Hung one : wing.hung()) {
                Optional<RoughShown.Fanned> with = Optional.empty();
                for (int k = 0; k < bent.size(); k++) {
                    if (lengths.get(k).side() == one.side() && lengths.get(k).length() == one.length()) {
                        with = Optional.of(bent.get(k));
                    }
                }
                all.add(new RoughShown.Fanned(on.vec(one.at()), one.about(), on.on(turned(one, before.controls()),
                        turned(one, now.controls())), 0, with));
            }
        }
        return all;
    }

    /** Each length turned up about where it is joined to the one before, and with that. */
    private List<RoughShown.Fanned> bent(final Wing wing, final List<Bent> lengths, final double bears) {
        final List<RoughShown.Fanned> all = new ArrayList<>();
        if (lengths.isEmpty()) {
            return all;
        }
        final List<Double> turns = wing.bends().orElseThrow().turns(wing.tip().across() - wing.root().across(), bears);
        for (final Bent one : lengths) {
            all.add(new RoughShown.Fanned(on.vec(one.at()), new Spot(0, 0, 1), one.side() * turns.get(one.length()), 0,
                    one.length() == 0 ? Optional.empty() : Optional.of(all.getLast())));
        }
        return all;
    }

    /** How far something is turned to lift more, its control as {@code controls} have it. */
    private double turned(final Hung one, final Controls controls) {
        return one.hinge().turned(switch (one.hinge().by()) {
            case FLAPS -> controls.flaps();
            case ROLL -> -one.side() * controls.roll();
            case PITCH -> -controls.pitch();
            case YAW -> -controls.yaw();
            case SPOILS -> -controls.spoils();
        });
    }
}
