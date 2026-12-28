package melons.innocent.frame.model;

/**
 * A rail cut across at one place: where its four sides are, in the rail's own frame; or how steeply each runs there, so
 * much for each centimetre ahead.
 *
 * @param inner  its inner side, across
 * @param outer  its outer side
 * @param bottom its bottom, up
 * @param top    its top
 */
public record Section(double inner, double outer, double bottom, double top) {

    /** How wide it is. */
    public double wide() {
        return outer - inner;
    }

    /** Halfway up it. */
    public double middle() {
        return (bottom + top) / 2;
    }

    /** This less {@code other}, over {@code length}. */
    Section less(final Section other, final double length) {
        return new Section((inner - other.inner) / length, (outer - other.outer) / length,
                (bottom - other.bottom) / length, (top - other.top) / length);
    }
}
