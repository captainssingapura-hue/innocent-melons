package melons.innocent.grounds.core;

/**
 * The sorts of thing that grow on a land as stand-ins: trees one by one, and a patch of ground of whatever grows low,
 * five metres each way of what grows wild and ten of a crop. They say what grows where, plainly, and nothing of how it
 * grows.
 */
public enum Growing {
    BROADLEAF(0), PALE_BROADLEAF(0), CONIFER(0),
    /** Bushes; grass; grass with flowers in it; and what stands under trees: ferns, small bushes, young trees. */
    SHRUBS(250), GRASS(250), FLOWERS(250), UNDERGROWTH(250),
    CABBAGE(500), LETTUCE(500), CAULIFLOWER(500), TOMATO(500), MAIZE(500), POTATO(500);

    private final double aside;

    Growing(final double aside) {
        this.aside = aside;
    }

    /** Whether it is one tree; else a patch of ground. */
    public boolean tree() {
        return aside == 0;
    }

    /** How far a patch of it reaches from its middle each way, in centimetres: nothing, for a tree. */
    public double aside() {
        return aside;
    }
}
