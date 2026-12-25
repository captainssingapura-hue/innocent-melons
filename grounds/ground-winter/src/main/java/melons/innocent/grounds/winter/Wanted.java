package melons.innocent.grounds.winter;

/**
 * How a land's bare woods are asked to be drawn: options, all {@code -Dland.winter.}.
 *
 * @param near   {@code near=} within how many metres of the eye a cell is its trees one by one, 200 unless it says
 * @param trunks {@code trunks=} within how many a cell drawn as a mass has its trunks in it, 2,000
 * @param pines  {@code pines=} within how many a cell drawn as a mass has its pines in it whole, 2,000
 * @param shade  {@code shade=} what shades the ground of the mass: {@code rule}, as the mass itself reckons; {@code
 *               hull}, its slab standing for rays, lower than it is drawn; or {@code none}
 * @param lower  {@code lower=} how many metres lower, 7
 * @param cards  {@code cards=} within how many a tree further off than {@code near} is a card with its picture on it,
 *               and not of the mass; nothing, 0, unless it says: then no such pictures are taken
 * @param every  {@code every=true}: every twig of every tree, however far off; for a small land, to hold the rest to
 */
record Wanted(double near, double trunks, double pines, String shade, double lower, double cards, boolean every) {

    /** As a run asks. */
    Wanted() {
        this(Double.parseDouble(System.getProperty("land.winter.near", "200")), Double.parseDouble(System.getProperty(
                "land.winter.trunks", "2000")), Double.parseDouble(System.getProperty("land.winter.pines", "2000")),
                        System.getProperty("land.winter.shade", "rule"), Double.parseDouble(System.getProperty(
                                "land.winter.lower", "7")), Double.parseDouble(System.getProperty(
                                        "land.winter.cards", "0")), Boolean.getBoolean("land.winter.every"));
    }

    boolean hull() {
        return shade.equals("hull");
    }

    boolean ruled() {
        return shade.equals("rule");
    }
}
