package melons.innocent.rack.spec;

/**
 * A test rack as figures: its bed, what every one of its posts is and what every one of its stands is. How many posts
 * and stands there are, and where, is what is stood on it says ({@link Stance}); so one rack takes any vehicle that is
 * not too long, too wide or too heavy for it.
 *
 * @param bed   its bed
 * @param post  its posts
 * @param stand its stands
 */
public record RackFigures(Bed bed, Post post, Stand stand) {

    public RackFigures {
        if (stand.riser() > stand.column(post.standing())) {
            throw new IllegalArgumentException("a riser goes down into its column: " + stand.riser() + " into "
                    + stand.column(post.standing()));
        }
    }

    /** How high the vehicle's own ground is over the floor: the pans' tops, every ram half way. */
    public double ground() {
        return bed.high() + post.standing();
    }
}
