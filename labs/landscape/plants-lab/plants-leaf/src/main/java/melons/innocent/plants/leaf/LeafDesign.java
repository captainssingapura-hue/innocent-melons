package melons.innocent.plants.leaf;

/**
 * A leaf as it is designed: its sheet, how its edge runs, and how it is bent out of the flat.
 *
 * @param sheet   its sheet
 * @param outline how its edge runs
 * @param curl    how it is bent
 */
public record LeafDesign(LeafSheet sheet, Outline outline, Curl curl) {
}
