package melons.innocent.grounds.pictures;

import java.util.List;

/**
 * Several pictures of neighbouring ground taken as one: a spot is looked up in whichever picture shows it furthest
 * from that picture's edges, so what lies along an edge, a strip nothing is drawn in or a line of credit, is never
 * what is read where another picture shows the same ground.
 *
 * @param views the pictures and where each lies
 * @param left  how many points along a picture's left edge show nothing of the ground
 * @param foot  how many along its foot
 */
public record Joined(List<Emptied.Lying> views, int left, int foot) implements Seen {

    @Override
    public int colour(final double east, final double north) {
        int best = -1;
        double furthest = 0;
        for (final Emptied.Lying view : views) {
            final double across = view.pin().across(east);
            final double down = view.pin().down(north);
            final double in = Math.min(Math.min(across - left, view.picture().wide() - 1 - across), Math.min(down,
                    view.picture().high() - 1 - foot - down));
            if (in > furthest) {
                furthest = in;
                best = view.colour(east, north);
            }
        }
        return best;
    }
}
