package melons.innocent.plants.mocks;

/** What a plant that is not the same all year is like when it is not in full leaf. */
sealed interface Yearly permits Shedding, Fading, Sown {

    /** When it comes out and goes. */
    Leafing by();

    /** Its {@code sheet}, which has it in full leaf, as it is when {@code leaf} says how its leaves are. */
    PlantSheet dressed(PlantSheet sheet, InLeaf leaf);
}
