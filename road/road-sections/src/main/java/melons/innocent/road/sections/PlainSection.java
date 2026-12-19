package melons.innocent.road.sections;

import melons.innocent.road.spec.Side;

import java.util.Objects;

/**
 * A section with two ends, as specified: a road goes in by one and out by the other, with as many lanes.
 *
 * @param name  what it is called
 * @param from  the end it begins from
 * @param run   how it goes on, told along one of its edges
 * @param along which edge that is
 * @param lanes what lies across it where it goes out
 */
public record PlainSection(String name, End from, Run run, Side along, Lanes lanes) implements Section {

    public PlainSection {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("a section has a name");
        }
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(run, "run");
        Objects.requireNonNull(along, "along");
        if (lanes.count() != from.lanes().count()) {
            throw new IllegalArgumentException(name + " has " + from.lanes().count() + " lanes coming in and "
                    + lanes.count() + " going out: that is a fork's to do");
        }
    }

    /** Told along its left edge. */
    public PlainSection(final String name, final End from, final Run run, final Lanes lanes) {
        this(name, from, run, Side.LEFT, lanes);
    }

    @Override
    public Works works() {
        return new PlainWorks(this);
    }
}
