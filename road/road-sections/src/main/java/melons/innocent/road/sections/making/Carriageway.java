package melons.innocent.road.sections.making;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Run;
import melons.innocent.road.sections.Way;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * One way of a road, straight, laid out section after section from where it begins: each goes on from where the one
 * before it ends. What is plain is the road's; its forks are the intersection's. Part of making a specification.
 */
final class Carriageway {

    private final Owned.Owner road;
    private final Owned.Owner crossing;
    private final String name;
    private final Crossfall fall;
    private final List<Owned> sections = new ArrayList<>();
    private End at;

    /** {@code name}, of {@code road}, beginning from {@code at}; its forks of {@code crossing}. */
    Carriageway(final String name, final Owned.Owner road, final Owned.Owner crossing, final End at) {
        this.name = name;
        this.road = road;
        this.crossing = crossing;
        this.at = at;
        this.fall = at.fall();
    }

    List<Owned> sections() {
        return List.copyOf(sections);
    }

    /** On for {@code length}, coming to {@code slope} percent; {@code where} is what is said of it in its name. */
    void on(final String where, final double length, final double slope) {
        final PlainSection section = new PlainSection(name + ", " + where, at, run(length, slope), at.lanes());
        sections.add(new Owned(section, road));
        at = section.works().out(Way.Road.MAIN);
    }

    /** A branch {@code branch} wide off it, leaving {@code lanes} across it: the branch's end. */
    End off(final String where, final double length, final double slope, final Lanes lanes, final Lanes branch,
            final double banked, final double nose) {
        return forked(where, ForkSection.Kind.PARTING, length, slope, lanes, branch, banked, nose);
    }

    /** A branch on to it, making {@code lanes} across it: the end the branch is to come in by. */
    End joined(final String where, final double length, final double slope, final Lanes lanes, final Lanes branch,
               final double banked, final double nose) {
        return forked(where, ForkSection.Kind.JOINING, length, slope, lanes, branch, banked, nose);
    }

    private End forked(final String where, final ForkSection.Kind kind, final double length, final double slope,
                       final Lanes lanes, final Lanes branch, final double banked, final double nose) {
        final ForkSection fork = new ForkSection(name + ", " + where, kind, at, run(length, slope), lanes, Side.RIGHT,
                branch, new Crossfall(banked), nose);
        sections.add(new Owned(fork, crossing));
        at = fork.works().out(Way.Road.MAIN);
        return kind == ForkSection.Kind.PARTING ? fork.works().out(Way.Road.BRANCH) : fork.works().in(Way.Road.BRANCH);
    }

    private Run run(final double length, final double slope) {
        return new Run(length, new Curvature(0), new Grade(slope), fall);
    }
}
