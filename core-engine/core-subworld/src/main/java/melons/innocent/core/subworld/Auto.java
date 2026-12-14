package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * Obstacles handled of themselves: what a walker does about what stands in the way it is asked to go, chosen for
 * it and not asked of whoever steers it. It is one way of control among those there may be, and is apart from the
 * maneuvers it chooses among, which know nothing of who chose them. It looks a little ahead of the walker, the way
 * it is asked to go, at what there is to stand on there; where that is higher than the walker steps onto and no
 * higher than it can climb, with room for it on top and room to rise to it, it begins a climb.
 *
 * <p>What a walker steps over or onto, and what it walks off, are settled already by the walk itself; this is for
 * what would otherwise stop it. More maneuvers are to be chosen among here as they are made.
 *
 * @param ahead  how far beyond the walker's own half width it looks, in centimetres
 * @param climbs how high it climbs, of its own height
 * @param begins how long any climb takes to begin with, in seconds
 * @param rises  how fast it gains height in a climb, in centimetres a second
 */
public record Auto(double ahead, double climbs, double begins, double rises) {

    /** Looking 30 cm ahead, climbing to a tenth over its own height, half a second and then 1.5 m a second. */
    public Auto() {
        this(30, 1.1, 0.5, 150);
    }

    /**
     * A climb begun, and what it is onto.
     *
     * @param climbing the climb
     * @param onto     the surface it ends on, with what that tells a walk there
     */
    public record Begun(Climbing climbing, Grounds.Landed onto) {
    }

    /**
     * The climb a walker {@code trod}, asked to go as {@code wanted} over the ground, begins of itself; nothing,
     * where it is asked nowhere or there is nothing ahead to climb.
     */
    public Optional<Begun> climb(final Trod trod, final Spot wanted, final Pacing.Figure figure,
                                 final Grounds grounds, final Room room) {
        final Spot level = new Spot(wanted.across(), 0, wanted.along());
        if (level.length() == 0) {
            return Optional.empty();
        }
        final Spot feet = trod.feet();
        final Spot there = feet.plus(level.unit().times(figure.wide() / 2 + ahead));
        final Optional<Grounds.Landed> onto = grounds.under(new Spot(there.across(), feet.up(), there.along()),
                figure.tall() * climbs, 0);
        if (onto.isEmpty() || onto.get().footing().high() - feet.up() <= figure.steps()) {
            return Optional.empty();
        }
        final double high = onto.get().footing().high();
        final Spot top = new Spot(there.across(), high, there.along());
        // room to stand on top, and room to rise to it from where it stands
        if (!figure.fits(room, top) || !figure.fits(room, new Spot(feet.across(), high, feet.along()))) {
            return Optional.empty();
        }
        return Optional.of(new Begun(new Climbing(feet, top, onto.get().on().provider(),
                begins + (high - feet.up()) / rises, 0), onto.get()));
    }
}
