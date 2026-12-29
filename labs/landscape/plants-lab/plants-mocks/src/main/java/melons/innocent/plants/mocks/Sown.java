package melons.innocent.plants.mocks;

/**
 * A crop: it is on its field while it is in full leaf and at no other time, the field being bare soil then.
 *
 * @param by when it is
 */
record Sown(Leafing by) implements Yearly {

    @Override
    public PlantSheet dressed(final PlantSheet sheet, final InLeaf leaf) {
        return sheet;
    }
}
