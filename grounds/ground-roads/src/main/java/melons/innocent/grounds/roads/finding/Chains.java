package melons.innocent.grounds.roads.finding;

import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.Joint;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.Way;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * A network of roads followed from section to section: every one that goes along one way is in one chain, and each
 * chain goes on for as long as it is alike across. A fork, which is wider at one end, is one by itself.
 *
 * @param map the roads
 */
public record Chains(MapWorks map) {

    public List<Chain> all() {
        final List<Chain> all = new ArrayList<>();
        final List<PlainSection> plain = new ArrayList<>();
        for (final Owned one : map.spec().sections()) {
            switch (one.section()) {
                case PlainSection some -> plain.add(some);
                case ForkSection fork -> all.add(new Chain(List.of(fork)));
                // it goes along nothing
                case JunctionSection junction -> { }
            }
        }
        final Set<String> gone = new HashSet<>();
        // first from where one begins; what is left then goes round, and begins anywhere
        plain.stream().filter(one -> before(one).isEmpty()).forEach(one -> all.add(chain(one, gone)));
        for (final PlainSection one : plain) {
            if (!gone.contains(one.name())) {
                all.add(chain(one, gone));
            }
        }
        return all;
    }

    private Chain chain(final PlainSection first, final Set<String> gone) {
        final List<Section> chain = new ArrayList<>();
        Optional<PlainSection> at = Optional.of(first);
        while (at.isPresent() && gone.add(at.get().name())) {
            chain.add(at.get());
            at = after(at.get());
        }
        return new Chain(chain);
    }

    private Optional<PlainSection> after(final PlainSection one) {
        return alike(one, map.next(new Joint(one.name(), Way.MAIN, map.works().get(one.name()).out(Way.MAIN))));
    }

    private Optional<PlainSection> before(final PlainSection one) {
        return alike(one, map.before(new Joint(one.name(), Way.MAIN, map.works().get(one.name()).in(Way.MAIN))));
    }

    /** The section there, if it is as {@code one} is all across, and either is a road for one way. */
    private Optional<PlainSection> alike(final PlainSection one, final Optional<Joint> there) {
        return there.map(joint -> map.owned(joint.section()).section()).filter(PlainSection.class::isInstance).map(
                PlainSection.class::cast).filter(other -> one.both().isEmpty() && other.both().isEmpty() && other
                        .lanes().equals(one.lanes()));
    }
}
