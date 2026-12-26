package melons.innocent.bodyshop.spec;

/**
 * How a lamp is let into a panel from behind, in centimetres: its lens flush in the opening, on a rim that lies against
 * the panel's back, with a bowl behind that. All chosen.
 *
 * @param round how far from each of its opening's corners that begins to go round, or nought if it is round itself
 * @param gap  how far its lens is within the opening, all round
 * @param lap  how far its rim goes on round the opening, behind the panel
 * @param seat and how far in under the lens
 * @param wall how thick the rim and the bowl are
 * @param lens how thick the lens is
 * @param deep how far behind the hindmost place of its rim its bowl's back is
 */
public record LampCup(double round, double gap, double lap, double seat, double wall, double lens, double deep) {

    /** The opening whose corners are as {@code drawn}, or an outline so far {@code beyond} it, or within. */
    public Traced round(final Traced drawn, final double beyond) {
        final Traced grown = drawn.grown(beyond);
        return round == 0 ? grown : grown.rounded(round);
    }
}
