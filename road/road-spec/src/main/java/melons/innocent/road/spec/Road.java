package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

/**
 * A road as it is asked to be, as whoever builds it would be told: from one end to the other, its sections one after
 * another; what it crosses; and what carries it, where that is stated. It knows nothing of the land under it.
 *
 * @param name      what it is called, its own on its network
 * @param asked     what class of road it is asked to be, its speed with it: what its standard answers
 * @param governed  whose standards it is built to and as of when; unless stated, its network's
 * @param headroom  how much room is kept clear over it, in centimetres; unless stated, its standard's
 * @param strips    its strips, left to right, and where its line runs among them
 * @param start     what its start is at
 * @param finish    what its far end is at
 * @param sections  its sections, in order
 * @param crossings what it crosses
 * @param carried   its stretches whose carrier is stated
 */
public record Road(String name, Requirement asked, Given<Governed> governed, Given<Double> headroom, Strips strips,
                   End start, End finish, List<Section> sections, List<Crossing> crossings, List<Stretch> carried)
        implements Scalar {

    /** How many lengths of each kind two fixed ends can settle: one bend's, and three straights'. */
    private static final int BENDS = 1;
    private static final int STRAIGHTS = 3;

    public Road {
        Measure.INSTANCE.named(name, "a road");
        Objects.requireNonNull(asked, "asked");
        Objects.requireNonNull(governed, "governed");
        Measure.INSTANCE.above(headroom, name + "'s headroom");
        Objects.requireNonNull(strips, "strips");
        sections = List.copyOf(sections);
        crossings = List.copyOf(crossings);
        carried = List.copyOf(carried);
        if (sections.isEmpty()) {
            throw new IllegalArgumentException(name + " has no section");
        }
        for (final Section section : sections) {
            if (section.laid().size() != strips.count()) {
                throw new IllegalArgumentException(name + " has " + strips.count() + " strips, and a section lays "
                        + section.laid().size());
            }
        }
        if (start instanceof End.Round || start instanceof End.Free && !fixed(finish)) {
            throw new IllegalArgumentException(name + " is somewhere: one end of it at a place or a gate");
        }
    }

    /** How long it is, in centimetres, if every section's length is stated. */
    public OptionalDouble length() {
        double length = 0;
        for (final Section section : sections) {
            length += section.length().or(0.0);
        }
        return open().isEmpty() ? OptionalDouble.of(length) : OptionalDouble.empty();
    }

    /** Its sections whose lengths are left to be derived. */
    public List<Section> open() {
        return sections.stream().filter(s -> s.length().stated().isEmpty()).toList();
    }

    /** The same road, each section that only carries on the one before it made one with it. */
    public Road merged() {
        final List<Section> merged = new ArrayList<>();
        for (final Section section : sections) {
            final Section last = merged.isEmpty() ? null : merged.getLast();
            if (last != null && last.carriesOn(section) && last.length().stated().isPresent()
                    && section.length().stated().isPresent()) {
                merged.set(merged.size() - 1, last.then(last.length().or(0.0) + section.length().or(0.0)));
            } else {
                merged.add(section);
            }
        }
        return laid(merged);
    }

    /** The same road, its sections {@code sections}. */
    public Road laid(final List<Section> sections) {
        return new Road(name, asked, governed, headroom, strips, start, finish, sections, crossings, carried);
    }

    /** The same road, its headroom stated. */
    public Road clear(final double headroom) {
        return new Road(name, asked, governed, new Given.Stated<>(headroom), strips, start, finish, sections, crossings,
                carried);
    }

    /** What is wrong with it by itself, each said; nothing if it is sound. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        final long bends = open().stream().filter(s -> s.bend() instanceof Bend.Curve).count();
        final long straights = open().size() - bends;
        if (!open().isEmpty() && !(fixed(start) && fixed(finish))) {
            problems.add(name + " leaves a length to be derived, and has an end nothing fixes");
        }
        if (bends > BENDS || straights > STRAIGHTS) {
            problems.add(name + " leaves " + bends + " bends' and " + straights + " straights' lengths to be derived: "
                    + "its ends settle one bend's and three straights' at most");
        }
        if (crossings.stream().map(Crossing::over).distinct().count() != crossings.size()) {
            problems.add(name + " crosses two ways of one name");
        }
        length().ifPresent(length -> {
            crossings.stream().filter(c -> c.at() > length)
                    .forEach(c -> problems.add(name + " crosses " + c.over() + " past its end"));
            carried.stream().filter(s -> s.to() > length)
                    .forEach(s -> problems.add(name + " has a stretch carried to " + s.to() + ", past its end"));
        });
        for (int i = 0; i < carried.size(); i++) {
            for (int j = i + 1; j < carried.size(); j++) {
                if (carried.get(i).over(carried.get(j))) {
                    problems.add(name + " has two carriers stated for one stretch, from "
                            + Math.max(carried.get(i).from(), carried.get(j).from()));
                }
            }
        }
        crossings.stream().filter(c -> c.bridge().stated().isPresent())
                .filter(c -> carried.stream().anyMatch(s -> s.from() <= c.at() && c.at() <= s.to()))
                .forEach(c -> problems.add(name + " has two carriers stated where it crosses " + c.over()));
        problems.addAll(new Profile(this).problems());
        return List.copyOf(problems);
    }

    private boolean fixed(final End end) {
        return !(end instanceof End.Free);
    }
}
