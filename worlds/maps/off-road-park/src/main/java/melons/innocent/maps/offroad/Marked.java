package melons.innocent.maps.offroad;

/**
 * A place on the field that is only marked: nothing is raised there, built or dug.
 *
 * @param called what it is called
 * @param plot   where it is
 */
record Marked(String called, Plot plot) implements Piece {

    @Override
    public double high(final double x, final double z) {
        return 0;
    }
}
