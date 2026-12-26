package melons.innocent.signs.lettering;

/**
 * The box a line of lettering is fitted to, in centimetres, and how it lies in it: as high as the box, its ink from
 * the top of its tallest letter to the bottom of its lowest, unless that would make it wider than the box, when it is
 * squeezed across to fit and keeps its height, as sign makers squeeze a long name; in the middle across, or from the
 * box's left.
 *
 * @param wide    how wide the box is
 * @param high    how high
 * @param centred whether the line is in the middle across, else from the left
 */
public record Fit(double wide, double high, boolean centred) {
}
