package melons.innocent.frame.truck.spec;

/**
 * A bracket on a truck's rail, outside or inside, that something is bolted down to, said as the right one: a plate on
 * the web, a ledge out from its top with a hole for the bolt, and a rib at either side. In centimetres.
 *
 * @param name  what it is called
 * @param along where its middle is along the frame
 * @param wide  how wide it is along that
 * @param low   how high its foot is over the ground
 * @param top   and its ledge
 * @param reach how far from the web that goes, out or in
 * @param bolt  how far from it the hole is
 * @param round how far round it is
 * @param in    whether it is inside the rail
 */
public record LedgeBracket(String name, double along, double wide, double low, double top, double reach, double bolt,
                           double round, boolean in) {

    /** One outside. */
    public LedgeBracket(final String name, final double along, final double wide, final double low, final double top,
                        final double reach, final double bolt, final double round) {
        this(name, along, wide, low, top, reach, bolt, round, false);
    }

    /** Which way it goes from the web of the right rail: one is out. */
    public int way() {
        return in ? -1 : 1;
    }
}
