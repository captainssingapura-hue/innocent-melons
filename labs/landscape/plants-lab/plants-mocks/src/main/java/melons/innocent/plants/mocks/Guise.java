package melons.innocent.plants.mocks;

/**
 * A plant as it looks at a time of the year. Only trees look otherwise than their own sheet says, and only those that
 * drop their leaves are ever without.
 */
public record Guise(Growing plant, Look look) {

    /** Its sheet, as the plant looks so. */
    public PlantSheet sheet() {
        return plant.sheet() instanceof PlantSheet.Standing tree ? tree(tree) : plant.sheet();
    }

    private PlantSheet.Standing tree(final PlantSheet.Standing full) {
        final PlantSheet.Standing dressed = plant.shedding().map(one -> one.dressed(full, look.leaf())).orElse(full);
        return new PlantSheet.Standing(dressed.trunk(), dressed.crown(), look.snowed());
    }
}
