package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Given;

import java.util.List;
import java.util.Objects;

/**
 * A junction, as specified: a section with any number of ends, where streets meet at an angle and traffic goes from
 * each to the others. Its ground is what lies between its mouths. How high that is follows from them: every mouth
 * counts, the nearer the more. A road may lead through it, or the two ways of one; it then keeps a shape of its own
 * from the one mouth to the other, and counts as one thing for all the ground beside it.
 *
 * @param name   what it is called
 * @param mouths its ends, going round with the clock
 * @param leads  the roads that lead through it, if any
 * @param ways   which lane goes to which; unless stated, every lane that comes in to every one that goes out, but back
 *               along its own street
 */
public record JunctionSection(String name, List<Mouth> mouths, List<Lead> leads, Given<List<Way>> ways)
        implements Section {

    /** How much a road that leads may turn from the one mouth to the other, in degrees. */
    private static final double ON = 30;

    /**
     * A road that leads: from the mouth it comes in by to the one it goes out by, about straight on.
     *
     * @param comes the one, by name
     * @param goes  the other
     */
    public record Lead(String comes, String goes) implements Scalar {
    }

    public JunctionSection {
        mouths = List.copyOf(mouths);
        leads = List.copyOf(leads);
        Objects.requireNonNull(ways, "ways");
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("a junction has a name");
        }
        if (mouths.size() < 3 || mouths.stream().map(Mouth::name).distinct().count() != mouths.size() || mouths.stream()
                .allMatch(Mouth::in) || mouths.stream().noneMatch(Mouth::in)) {
            throw new IllegalArgumentException(name + " has three mouths at least, each a name of its own, some in and"
                    + " some out: " + mouths.stream().map(Mouth::name).toList());
        }
        for (final Lead lead : leads) {
            final Mouth in = mouth(mouths, lead.comes());
            final Mouth out = mouth(mouths, lead.goes());
            if (!in.in() || out.in() || Math.abs(Math.IEEEremainder(out.end().at().heading() - in.end().at().heading(),
                    360)) > ON) {
                throw new IllegalArgumentException("a road that leads through " + name + " comes in and goes out about"
                        + " straight on, and not as from " + lead.comes() + " to " + lead.goes());
            }
        }
    }

    /** Nothing leading through it, and every lane to every other street. */
    public JunctionSection(final String name, final List<Mouth> mouths) {
        this(name, mouths, List.of(), new Given.Derived<>());
    }

    /** The mouth called {@code called}. */
    public Mouth mouth(final String called) {
        return mouth(mouths, called);
    }

    private Mouth mouth(final List<Mouth> of, final String called) {
        return of.stream().filter(mouth -> mouth.name().equals(called)).findFirst().orElseThrow(() ->
                new IllegalArgumentException("a junction has no mouth called " + called));
    }

    @Override
    public Works works() {
        return new JunctionWorks(this);
    }
}
