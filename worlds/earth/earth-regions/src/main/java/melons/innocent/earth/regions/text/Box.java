package melons.innocent.earth.regions.text;

/**
 * The rows and columns a region lies in, and how large it is.
 *
 * @param top    its first row
 * @param left   its first column
 * @param bottom the row after its last
 * @param right  the column after its last
 * @param cells  how many cells the region has
 * @param km2    how many square kilometres
 */
record Box(int top, int left, int bottom, int right, int cells, double km2) {
}
