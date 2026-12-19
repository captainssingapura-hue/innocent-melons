package melons.innocent.road.sections;

import melons.innocent.road.spec.Side;

import java.util.Objects;

/**
 * A section with two ends, as specified: a road goes in by one and out by the other, with as many lanes. Its top is one
 * smooth surface, however often it bends and climbs on the way; another begins only where something else is asked of
 * the road.
 *
 * @param name  what it is called
 * @param from  the end it begins from
 * @param line  how it goes on, told along one of its edges
 * @param along which edge that is
 * @param lanes what lies across it where it goes out
 */
public record PlainSection(String name, End from, Line line, Side along, Lanes lanes) implements Section {

    public PlainSection {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("a section has a name");
        }
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(line, "line");
        Objects.requireNonNull(along, "along");
        if (lanes.count() != from.lanes().count()) {
            throw new IllegalArgumentException(name + " has " + from.lanes().count() + " lanes coming in and "
                    + lanes.count() + " going out: that is a fork's to do");
        }
    }

    /** One that changes the one way from end to end. */
    public PlainSection(final String name, final End from, final Run run, final Side along, final Lanes lanes) {
        this(name, from, new Line(run), along, lanes);
    }

    /** Told along its left edge. */
    public PlainSection(final String name, final End from, final Line line, final Lanes lanes) {
        this(name, from, line, Side.LEFT, lanes);
    }

    /** One that changes the one way from end to end, told along its left edge. */
    public PlainSection(final String name, final End from, final Run run, final Lanes lanes) {
        this(name, from, new Line(run), Side.LEFT, lanes);
    }

    @Override
    public Works works() {
        return new PlainWorks(this);
    }
}
