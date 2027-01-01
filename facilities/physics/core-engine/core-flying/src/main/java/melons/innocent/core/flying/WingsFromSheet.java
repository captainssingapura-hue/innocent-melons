package melons.innocent.core.flying;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Hinge;
import melons.innocent.core.vehicles.Section;
import melons.innocent.core.vehicles.Wing;
import melons.innocent.core.wing.Foil;
import melons.innocent.core.wing.Hinged;
import melons.innocent.core.wing.Strip;
import melons.innocent.core.wing.Wings;

/**
 * An aeroplane's wings, tail and fins cut into strips, each with one thing hinged to it at the most.
 *
 * @param all        them, as its sheet has them
 * @param propellers what blows over them, from its middle of mass
 * @param middle     where that is
 */
record WingsFromSheet(List<Wing> all, List<Feathered> propellers, Spot middle) {

    /** How long a strip is at the most, as a share of the wing it is of. */
    private static final double LONGEST = 0.125;
    /** Of what a hinge would do in air that sticks to nothing, how much it does. */
    private static final double DOES = 0.8;
    /** How near a wing's lift comes to being spread so that its ends cost the least. */
    private static final double SPREAD = 0.8;

    Wings wings() {
        return new Wings(all.stream().flatMap(wing -> wing.both() ? Stream.concat(cut(wing, 1).stream(), cut(wing, -1)
                .stream()) : cut(wing, 1).stream()).toList());
    }

    /** One, or on side less one the one like it on the left. */
    private List<Strip> cut(final Wing wing, final int side) {
        final List<Double> ends = new ArrayList<>(Stream.concat(Stream.of(0.0, 1.0), Stream.concat(wing
                .hinges().stream().flatMap(hinge -> Stream.of(hinge.from(), hinge.to())), wing.spoils().stream()
                        .flatMap(one -> Stream.of(one.from(), one.to())))).distinct().sorted().toList());
        final List<Strip> strips = new ArrayList<>();
        for (int piece = 0; piece + 1 < ends.size(); piece++) {
            final double from = ends.get(piece);
            final double wide = ends.get(piece + 1) - from;
            final int many = (int) Math.ceil(wide / LONGEST - 1e-9);
            for (int k = 0; k < many; k++) {
                strips.add(strip(wing, side, from + wide * k / many, from + wide * (k + 1) / many));
            }
        }
        return strips;
    }

    private Strip strip(final Wing wing, final int side, final double from, final double to) {
        final double along = (from + to) / 2;
        final double deep = wing.deep(along);
        final Spot at = wing.sided(wing.at(along).minus(middle), side);
        final Section section = wing.section();
        return new Strip(at, wing.sided(wing.faces(), side), wing.ahead(), (to - from) * wing.span() * deep, deep, new
                Foil(section.slope() * wing.swept(), section.zero(), section.stall(), section.drag(), section.pitch(),
                        section.breaks() / wing.swept(), section.slats()), 1 / (Math.PI
                        * wing.slender() * SPREAD),
                wing.behind(), hinged(wing, along), washed(at), wing.turns(), wing.spoils()
                        .filter(one -> one.over(along)).isPresent());
    }

    private Hinged hinged(final Wing wing, final double along) {
        final Optional<Hinge> hinge = wing.hinges().stream().filter(one -> along > one.from() && along < one.to())
                .findFirst();
        return hinge.map(one -> new Hinged(switch (one.by()) {
            case FLAPS -> Hinged.By.FLAPS;
            case ROLL -> Hinged.By.ROLL;
            case PITCH -> Hinged.By.PITCH;
            case YAW -> Hinged.By.YAW;
            case SPOILS -> Hinged.By.NOTHING;
        }, steeper(one.deep()) * one.more(), steeper(one.deep()) * one.less())).orElseGet(Hinged::new);
    }

    /** How much steeper the air seems to come for each radian what is hinged, so much of the depth, is turned. */
    private double steeper(final double deep) {
        final double round = Math.acos(2 * deep - 1);
        return DOES * (1 - (round - Math.sin(round)) / Math.PI);
    }

    /** Which propeller blows over what is there; less than nothing, none. */
    private int washed(final Spot at) {
        for (int k = 0; k < propellers.size(); k++) {
            final Fan fan = propellers.get(k).fan();
            final Spot off = at.minus(fan.at());
            if (off.along() < 0 && Math.hypot(off.across(), off.up()) < fan.reach()) {
                return k;
            }
        }
        return -1;
    }
}
