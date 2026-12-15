package melons.innocent.core.moves;

/**
 * The plain move for the way asked: across a gap, off an edge, and up onto what is in the way unless the figure is
 * only brushing past it.
 */
public record Automatic() implements Controller {

    @Override
    public boolean takes(final Move move, final boolean aside) {
        return !(move instanceof Move.Climb) || !aside;
    }
}
