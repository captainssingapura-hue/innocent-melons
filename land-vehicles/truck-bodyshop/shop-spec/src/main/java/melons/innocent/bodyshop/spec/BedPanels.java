package melons.innocent.bodyshop.spec;

/**
 * The panels that stand round a deck and lift out: posts in its pockets, slats along the inside of those, their edges
 * turned out against the posts. Three each side, two behind.
 *
 * @param bays  how many of the deck's bays one at the side is long
 * @param high  how high its posts reach over the floor
 * @param post  a post's section: how deep, and how wide along the panel
 * @param slats how many slats it has
 * @param first how high the lowest one's foot is over the floor
 * @param apart how far each is over the last
 * @param slat  how high a slat is
 * @param lip   how far its edges are turned out
 * @param spare how far a panel ends short of its place, each end
 */
public record BedPanels(int bays, double high, BoxSection post, int slats, double first, double apart, double slat,
                        double lip, double spare) {

    /** 42 inches high. */
    BedPanels() {
        this(8, 106.7, new BoxSection(3.5, 8.6), 5, 7.7, 21, 15, 1.1, 1);
    }
}
