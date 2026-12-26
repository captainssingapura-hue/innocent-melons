package melons.innocent.bodyshop.spec;

/**
 * How big each kind of a cell's bars is, outside, in centimetres; all chosen, for
 * what the cell has to bear on its roof and from its side. Wide is across for a bar that runs along
 * or up, and along for one that runs across.
 *
 * @param sill    the sill
 * @param hinge   the hinge post
 * @param pillar  the windscreen pillar, slim to see past
 * @param rail    the roof rail
 * @param lock    the lock post
 * @param back    the back post
 * @param beam    the cowl beam
 * @param header  the windscreen header
 * @param bow     a roof bow
 * @param floor   a floor rail, the engine's hoop, and the beam under the back windows
 * @param across  a floor crossmember, and a beam at the feet
 * @param strut   a strut over the hoop
 */
public record CellSections(BoxSection sill, BoxSection hinge, BoxSection pillar, BoxSection rail, BoxSection lock,
                           BoxSection back, BoxSection beam, BoxSection header, BoxSection bow, BoxSection floor,
                           BoxSection across, BoxSection strut) {

    /** The day cab's. */
    CellSections() {
        this(new BoxSection(8, 14), new BoxSection(8, 14), new BoxSection(8, 8), new BoxSection(8, 8),
                new BoxSection(8, 13), new BoxSection(8, 8), new BoxSection(8, 9), new BoxSection(7, 7),
                new BoxSection(8, 7), new BoxSection(7, 7), new BoxSection(8, 7), new BoxSection(4, 4));
    }
}
