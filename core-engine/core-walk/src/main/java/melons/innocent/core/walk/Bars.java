package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Collision;

/**
 * Which of the things a walker met bar it, and what of its going each takes away. What a walker meets is an object
 * that has room; whether that object is ground to it, a wall or a ceiling is told by the way it pushes.
 *
 * <ul>
 * <li>Pushed the way a surface it could walk on faces, no steeper than it climbs, it has met a surface: that is
 *     its footing's to deal with, which stands it there or lands it, and nothing bars it.</li>
 * <li>What it stands on after its step does not bar it either, but from above: the surface said the step could
 *     be taken, and that comes first.</li>
 * <li>Pushed more along the ground than that, it has run into a side: its going into the side is taken away.</li>
 * <li>Pushed downward, it has come up under something: its going along the ground into it is taken away, however
 *     gently the underside slopes, and in the air it rises no further.</li>
 * </ul>
 *
 * @param walker the walker
 * @param next   how it stands and goes after its step, before any correction
 */
record Bars(Walker walker, Standing next) {

    /** How much of a push must be downward for what pushes to be over the walker, of one. */
    private static final double OVER = 0.05;
    /** How much of a push from over it must be along the ground for it to bar the walker's way there, of one. */
    private static final double ASLANT = 0.02;

    /** Whether what was met bars the walker at all. */
    boolean bars(final Collision collision) {
        final Spot pushes = collision.touch().pushes();
        if (over(collision)) {
            return true;
        }
        final boolean stoodOn = next.on().filter(collision.with()::equals).isPresent();
        return !stoodOn && new Level().of(pushes).length() > pushes.up() * walker.climbs();
    }

    /** Whether what was met is over the walker: a ceiling to it. */
    boolean over(final Collision collision) {
        return collision.touch().pushes().up() < -OVER;
    }

    /**
     * A {@code way} the walker goes, less what of it is into what was met, that going as {@code against} says:
     * along the ground, the part into it; and upward, in the air under a ceiling, all that is faster than it.
     */
    Spot freed(final Spot way, final Spot against, final Collision collision) {
        final Level level = new Level();
        final Spot aside = level.of(collision.touch().pushes());
        Spot kept = way;
        if (aside.length() > (over(collision) ? ASLANT : 0)) {
            final double into = way.minus(against).dot(aside.unit());
            kept = into < 0 ? kept.minus(aside.unit().times(into)) : kept;
        }
        return over(collision) && !next.afoot() && kept.up() > against.up() ? level.at(kept, against.up()) : kept;
    }
}
