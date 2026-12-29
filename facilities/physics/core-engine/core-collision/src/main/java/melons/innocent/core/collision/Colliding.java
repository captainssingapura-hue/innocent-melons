package melons.innocent.core.collision;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Standing;

/**
 * The collision engine: a thing that would go some way over a tick, against all that stands still in its scene. What
 * is near is found first, by boxes ({@link Nearby}); each solid of that is then looked at closely all along the way
 * ({@link Along}), and the first the thing comes to is what it touches. There it is pushed ({@link Struck}), and what
 * is left of its way it goes along the solid and no further into it, which is a way of its own and is looked at again.
 * After a few such turns, in a corner that lets it go no way, it stays where it last was clear. So it never ends a tick
 * in what it did not begin it in.
 *
 * <p>It is the one place where it is decided what touches what, and where. It keeps nothing and knows no kind of thing:
 * the engines that drive, ride and walk propose, and put their own steps right by what is settled here. What bears a
 * thing, the road under its wheels, is no collision and is left to those.
 */
public final class Colliding {

    /** How often what is left of a tick's way is begun again along what was touched. */
    private static final int ROUNDS = 4;

    /** What comes of {@code mover}'s tick in {@code scene}, those solids being in its way that {@code nearby} says. */
    public Settled settled(final Scene scene, final Nearby nearby, final Mover mover) {
        final Body body = mover.body();
        Way way = mover.way();
        Struck goes = new Struck(way.goes().times(1 / mover.seconds()), way.turns().up() / mover.seconds());
        final List<Contact> met = new ArrayList<>();
        double gone = 0;
        for (int round = 0; round < ROUNDS; round++) {
            final Optional<Contact> first = first(scene, nearby, body, way);
            if (first.isEmpty()) {
                return new Settled(way.to(), goes.goes(), goes.turning(), met);
            }
            final Contact contact = first.get();
            final Frame at = way.at(contact.share());
            gone += (1 - gone) * contact.share();
            met.add(new Contact(contact.what(), gone, contact.spot(), contact.out()));
            goes = goes.by(contact, body, at.at());
            way = new Way(at, new Frame(at.at().plus(along(way.goes().times(1 - contact.share()), contact.out())), at
                    .turned()));
        }
        return new Settled(way.from(), goes.goes(), goes.turning(), met);
    }

    /** Whether {@code body} standing so has room in {@code scene}, and to go straight on to {@code to}. */
    public boolean clear(final Scene scene, final Nearby nearby, final Body body, final Way way) {
        return near(scene, nearby, body, way).stream().allMatch(solid -> new Between(solid).room(body, way.from(), 0)
                .far() > 0 && new Along(body, way).first(solid).isEmpty());
    }

    /**
     * Everywhere {@code body} would touch any of {@code solids} going {@code way}, whichever way it turns on it: for an
     * engine whose thing pitches, rolls over and comes to lie on what it met, and which works out itself what that does
     * to it. None, and it goes all its way.
     */
    public List<Touch> touches(final List<Standing> solids, final Body body, final Way way) {
        return new Sweep(body, way).touches(solids);
    }

    private Optional<Contact> first(final Scene scene, final Nearby nearby, final Body body, final Way way) {
        final Along along = new Along(body, way);
        return near(scene, nearby, body, way).stream().flatMap(solid -> along.first(solid).stream())
                .min(Comparator.comparingDouble(Contact::share));
    }

    private List<Standing> near(final Scene scene, final Nearby nearby, final Body body, final Way way) {
        final Bounds round = way.round(body, 1);
        return nearby.solids(scene, round);
    }

    /** {@code left} of a way with none of it into what {@code out} is the way out of: turned aside over the ground. */
    private Spot along(final Spot left, final Spot out) {
        final Spot flat = new Spot(out.across(), 0, out.along());
        final double into = Math.min(0, left.dot(flat.unit()));
        return left.minus(flat.unit().times(into));
    }
}
