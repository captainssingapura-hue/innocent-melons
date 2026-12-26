package melons.innocent.bodyshop.spec;

/**
 * Where a bar is cut off, flat: against what it is joined to.
 *
 * @param on  a place on the cut
 * @param way square to it
 */
public record Cut(Place on, Place way) {

    public Cut {
        way = way.unit();
    }
}
