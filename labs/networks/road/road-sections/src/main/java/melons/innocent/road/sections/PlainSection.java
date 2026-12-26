package melons.innocent.road.sections;

import melons.innocent.road.spec.Side;

import java.util.Objects;
import java.util.Optional;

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
 * @param both  how it is shared, where it is one road for both ways; nothing, where all of it goes one way
 */
public record PlainSection(String name, End from, Line line, Side along, Lanes lanes, Optional<BothWays> both)
        implements Section {

    /** How much wider a road may be than what goes either way on it: what is worked out is so near. */
    private static final double HAIR = 1e-6;

    public PlainSection {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("a section has a name");
        }
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(line, "line");
        Objects.requireNonNull(along, "along");
        Objects.requireNonNull(both, "both");
        if (lanes.count() != from.lanes().count()) {
            throw new IllegalArgumentException(name + " has " + from.lanes().count() + " lanes coming in and "
                    + lanes.count() + " going out: that is a fork's to do");
        }
        if (both.isPresent() && (off(both.get(), from.lanes()) || off(both.get(), lanes))) {
            throw new IllegalArgumentException(name + " is " + from.lanes().width() + " wide where it begins and "
                    + lanes.width() + " where it ends, and what goes either way on it " + both.get().width());
        }
    }

    private boolean off(final BothWays both, final Lanes lanes) {
        return Math.abs(both.width() - lanes.width()) > HAIR;
    }

    /** One that all goes one way. */
    public PlainSection(final String name, final End from, final Line line, final Side along, final Lanes lanes) {
        this(name, from, line, along, lanes, Optional.empty());
    }

    /** This, as one road for both ways. */
    public PlainSection shared(final BothWays ways) {
        return new PlainSection(name, from, line, along, lanes, Optional.of(ways));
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
