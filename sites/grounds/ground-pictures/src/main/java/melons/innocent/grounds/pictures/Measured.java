package melons.innocent.grounds.pictures;

/**
 * What a picture says of one line: how much of it is on snow, and how wide the snow is across it where it is.
 *
 * @param name   the line's name
 * @param share  how much of it is on snow, of one
 * @param wide   how wide the snow is across it, the middle of all the places measured, in metres
 * @param narrow a quarter of the places are no wider than this
 * @param broad  and a quarter no narrower than this
 */
public record Measured(String name, double share, double wide, double narrow, double broad) {
}
