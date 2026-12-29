package melons.innocent.plants.mocks;

/**
 * A plant as it looks at a time of the year: in full leaf as its own sheet says, and otherwise at other times, if it is
 * of those that change. Snow lies on trees alone; what grows low is under it.
 */
public record Guise(Growing plant, Look look) {

    /** Its sheet, as the plant looks so. */
    public PlantSheet sheet() {
        final PlantSheet dressed = plant.yearly().map(one -> one.dressed(plant.sheet(), look.leaf())).orElse(plant
                .sheet());
        return dressed instanceof PlantSheet.Standing tree ? new PlantSheet.Standing(tree.trunk(), tree.crown(), look
                .snowed()) : dressed;
    }
}
