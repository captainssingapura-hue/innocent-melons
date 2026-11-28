package melons.innocent.core.subworld;

/**
 * Walking on an open, smoothly curved surface: the one engine for every surface declared {@link Smooth}, open
 * ground, a road and a kerb alike. It goes much as a figure on its jets does, asking before it moves whether there
 * is room and taking a step one way at a time, across and then along, so it stops against what bars it and slides
 * along it. What is otherwise:
 *
 * <ul>
 * <li>It follows its surface: wherever it steps, its feet are at the surface's height there. The surface being
 * smooth, it never looks for a step; only a slope steeper than it climbs bars it, as a wall does.</li>
 * <li>Whether there is room is asked for its body from a little over its feet, so a thing lower than that, a
 * stone, a kerb's edge, is walked over and bars nothing.</li>
 * <li>Where its surface is not, it does not go: it stays at the last spot it had of it and says it has left, with
 * where it was making for. What it is on next is the world's to say.</li>
 * </ul>
 *
 * <p>The room it is handed is what the world found within its reach for this tick; where nothing was, every
 * question of it is answered at once.
 *
 * @param eases  how quickly it comes to the speed it is asked on a surface that grips fully, a second
 * @param climbs how steep a slope it walks up or down, a rise for a run
 */
public record OnSmooth(double eases, double climbs) implements Pacing {

    /** A walker that comes to its speed in about a tenth of a second and climbs slopes of one in one. */
    public OnSmooth() {
        this(10, 1);
    }

    @Override
    public Paced paced(final Trod now, final Asked asked, final Figure figure, final Walkable on, final Room room,
                       final double seconds) {
        if (!(on instanceof Smooth)) {
            throw new IllegalArgumentException(on.provider() + " is not declared smooth, and this engine walks "
                    + "only what is");
        }
        return new Stepping(eases, climbs).paced(now, asked, figure, on, room, seconds);
    }
}
