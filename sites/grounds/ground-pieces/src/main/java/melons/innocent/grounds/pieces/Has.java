package melons.innocent.grounds.pieces;

/** What a piece of land may have on it besides its ground, each as the land has it, or none of it. */
public enum Has {

    TREES("Trees"),
    LOW("Grass, shrubs and crops"),
    WATER("Water"),
    HOUSES("Houses");

    private final String said;

    Has(final String said) {
        this.said = said;
    }

    /** What it is called where it is chosen. */
    public String said() {
        return said;
    }
}
