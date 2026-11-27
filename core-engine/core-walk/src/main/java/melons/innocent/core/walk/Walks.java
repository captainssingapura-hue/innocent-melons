package melons.innocent.core.walk;

import com.example.fxsuite.taxonomy.Taxonomy;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Upright;
import melons.innocent.core.rest.Collision;
import melons.innocent.core.rest.Landing;
import melons.innocent.core.step.Correcting;
import melons.innocent.core.step.Engine;
import melons.innocent.core.step.Event;
import melons.innocent.core.step.Explained;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.step.Said;
import melons.innocent.core.tick.Tick;
import melons.innocent.physics.existences.Defaults;
import melons.innocent.physics.existences.Movements;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The walking engine, in the one shape of an engine. It keeps nothing: it is handed a walker as it is described,
 * how it stands and goes, what is under it and how hard its world pulls; the tick; and what it is asked. It gives
 * how the walker stands and goes a tick on, with why ({@link Stride}) and, where the walker came down on
 * something, that it landed.
 *
 * <p>A walker its jets carry is handed to the jets' own engine ({@link Jets}): they are turned on and off by
 * what it is asked, and are off again when it comes down.
 *
 * <p>It does little itself and hands the walker on to an engine under it, picked by what it finds: {@link OnFoot}
 * where the walker stood on something and a surface is still within a step under its feet, {@link InAir} where
 * there is none. Of several things asked at one tick, the last stands.
 *
 * <p>What stands in a walker's path is not its to find: the core finds that after the stepping, as for every
 * thing in motion, and hands it the collisions. Standing on a surface and landing on one come first and are the
 * footing's: a collision that pushes as a surface faces is the surface met, and bars nothing. Its first correction
 * takes away the going into what it met from the side or from below, as that is going, and keeps the rest of its
 * path, so it slides along a wall and is pushed along by what comes at it.
 *
 * @param explaining whether it explains what it works out: the run's switch, said once
 * @param movements  where what is bound to a kind of movement is looked for: made once, since it is asked at
 *                   every tick
 */
public record Walks(Explaining explaining, Defaults movements)
        implements Engine<Walker, Walking, Stride>, Correcting<Walker, Walking, Stride, Collision> {

    /** The hips' height a march's pace is said for. */
    private static final double HIPS = 95;

    /** A walking engine that explains or not as {@code explaining} says. */
    public Walks(final Explaining explaining) {
        this(explaining, new Defaults(new Taxonomy("movements", new Movements.Movement(),
                new Movements().leaves(), Map.of())));
    }

    /** A walking engine that explains nothing. */
    public Walks() {
        this(new Explaining());
    }

    /**
     * How much of all its legs can give a jump would have, of one, were a walker standing so to let it go now:
     * nothing, where it is gathering none. For whoever shows a jump being gathered; the jump's own engine says it.
     */
    public double gathered(final Standing standing) {
        return standing.gathered() > 0 ? new Leap(new Saying(explaining)).share(standing.gathered()) : 0;
    }

    @Override
    public Explained<Walker, Walking, Stride> simulated(final Walking before, final Tick tick,
                                                        final List<? extends Event<Walker>> events) {
        Wish wish = new Wish();
        for (final Event<Walker> event : events) {
            wish = event instanceof Wish asked ? asked : wish;
        }
        final Standing now = before.standing();
        final Optional<Drill> drill = new Drills(movements).of(before.walker().gait());
        final Saying saying = new Saying(explaining);
        // its jets carry it where they were on and are not turned off, or were off and are turned on
        final Out out = now.flying() != wish.fly()
                ? new Jets(saying).stepped(before.stood(now.flown(true, now.gear())), wish, tick.seconds())
                : walked(paced(before, drill).stood(now.flown(false, now.gear())), wish, saying,
                        tick.seconds());
        // what its body is doing, come to stand and go so: the posture's own engine says it
        return new Explained<>(before.stood(held(before, out.next(), tick, drill)), out.why(),
                out.landed().map(landed -> List.<Said>of(new Landing(landed))).orElse(List.of()));
    }

    /** A walker its jets do not carry: on its feet, or in the air; its jets' gear kept as it was. */
    private Out walked(final Walking before, final Wish wish, final Saying saying, final double seconds) {
        final Standing now = before.standing();
        final double steps = before.walker().steps();
        // on its feet it is handed the surface of what it stands on, and of nothing else while that is under it
        final Spot over = new Level().at(now.feet(), now.feet().up() + steps);
        final Optional<Stood> on = now.on().flatMap(provider -> before.under().on(provider, over, 2 * steps)
                .or(() -> before.under().under(over, 2 * steps)));
        final Out out = on.isPresent() ? new OnFoot(saying).stepped(before, wish, on.get(), seconds)
                : new InAir(saying).stepped(before, wish, seconds);
        return new Out(out.next().flown(false, now.gear()), out.why(), out.landed());
    }

    /**
     * The first correction. What it met is an object that has room, and the way each pushes it tells what that
     * is to a walker ({@link Bars}): pushed as a surface it could walk on faces, it has met a surface, which is
     * its footing's to deal with and does not bar it, and neither does what it stands on after its step; pushed
     * from the side it is barred along the ground; pushed from above it is barred along the ground and, in the
     * air, rises no further. The going into each thing that bars it is taken away, against how that thing is
     * going; the walker is put where it first met any of them, and goes on from there by what of its path is not
     * into them. Where nothing bars it, or it only touches or is leaving what does, there is nothing to put right.
     */
    @Override
    public Explained<Walker, Walking, Stride> correctionS1(final Walking before, final Tick tick,
                                                           final Explained<Walker, Walking, Stride> stepped,
                                                           final List<Collision> collisions) {
        final Standing next = stepped.state().standing();
        if (!next.flying()) {
            // whether it has come onto something else, down from the air or up from what it stood on, is told by
            // what it met and by nothing else: the footing looks only at what it stands on
            final Optional<Out> landed = new Landed(new Saying(explaining)).of(before, next, collisions.stream()
                    .filter(collision -> next.on().filter(collision.with()::equals).isEmpty()).toList());
            if (landed.isPresent()) {
                return new Explained<>(before.stood(held(before, landed.get().next(), tick,
                        new Drills(movements).of(before.walker().gait()))), landed.get().why(),
                        landed.get().landed().map(on -> List.<Said>of(new Landing(on))).orElse(List.of()));
            }
        }
        final Bars bars = new Bars(before.walker(), next);
        final boolean aloft = !next.flying();
        final Landed landing = new Landed(new Saying(explaining));
        final List<Collision> barring = collisions.stream().filter(bars::bars)
                .filter(collision -> !aloft || !landing.clipped(before, next, collision)).toList();
        Spot going = next.going();
        Optional<Collision> nearest = Optional.empty();
        for (final Collision collision : barring) {
            going = bars.freed(going, collision.touch().going(), collision);
            nearest = nearest.isEmpty() || collision.share() < nearest.get().share() ? Optional.of(collision)
                    : nearest;
        }
        if (barring.isEmpty() || going.equals(next.going()) && (next.afoot() || next.flying())) {
            return stepped;
        }
        final Collision first = nearest.get();
        final Spot from = before.standing().feet();
        final Spot path = next.feet().minus(from);
        Spot rest = path.times(1 - first.share());
        for (final Collision collision : barring) {
            rest = bars.freed(rest, new Spot(0, 0, 0), collision);
        }
        final Spot out = first.share() == 0 ? new Level().of(first.touch().pushes())
                .times(Math.max(0, first.touch().deep())) : new Spot(0, 0, 0);
        final Spot lost = next.going().minus(going);
        // put right, it stands elsewhere: its posture is worked out again for where it has come to
        final Standing moved = next.moved(from.plus(path.times(first.share())).plus(rest).plus(out), going);
        return new Explained<>(before.stood(held(before, moved, tick,
                        new Drills(movements).of(before.walker().gait()))),
                new Saying(explaining).of(() -> new Stride.Barred(
                        stepped.why(), barring.stream().map(Collision::with).distinct().toList(), lost)),
                stepped.said());
    }

    /** {@code standing}, with what its body and its arms are doing said: the posture's own engines say them. */
    private Standing held(final Walking before, final Standing standing, final Tick tick,
                          final Optional<Drill> drill) {
        final Upright posture = new Posing().of(before, standing, tick.seconds(), drill);
        return standing.posed(posture).handed(new Holds().of(before.walker(), movements));
    }

    /**
     * {@code before}, its walker going at the pace its gait has: a march goes at its own, whatever it is asked,
     * and a walk as fast as its walker walks and runs.
     */
    private Walking paced(final Walking before, final Optional<Drill> drill) {
        final Walker walker = before.walker();
        return drill
                .map(march -> new Walking(walker.pacing(march.speed() * walker.sizes().hips() / HIPS),
                        before.standing(), before.under(), before.gravity()))
                .orElse(before);
    }
}
