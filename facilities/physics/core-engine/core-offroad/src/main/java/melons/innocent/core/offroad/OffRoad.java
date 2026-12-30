package melons.innocent.core.offroad;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.free.Body;
import melons.innocent.core.free.Met;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Round;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.step.Engine;
import melons.innocent.core.step.Event;
import melons.innocent.core.step.Explained;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;

import java.util.ArrayList;
import java.util.List;

/**
 * The off-road driving engine. A tick is worked out in small steps, and each of them the same way: each wheel asks what
 * is under it, is pushed up by it and holds on it; springs push the vehicle up; what drives and brakes it turns its
 * wheels; and it goes on as all that has it. Nothing in it says whether the vehicle drives, flies, lands or rolls over.
 *
 * <p>What its bodywork meets is not for it to find. It works its tick out as if nothing were in the way, and the core
 * looks along the way that would be gone and at how the vehicle turns on it; where that comes to anything, the tick is
 * worked out again kept out of that, and looked at again, till nothing more is met.
 *
 * <p>What a vehicle draws is worked out with it, as a vehicle of its own that nothing drives, told what the one ahead
 * is told, which brakes it; the two are joined where the one draws the other ({@link Coupled}), and nothing else says
 * how it follows.
 *
 * @param explaining whether it says what it worked out
 * @param helped     what helps whoever drives
 */
public record OffRoad(Explaining explaining, Helped helped) implements Engine<Machine, Rough, Why> {

    /** How long a small step is at most, in seconds. */
    private static final double SMALL = 1.0 / 480;
    /** How long it stands still till it is let rest, in seconds. */
    private static final double RESTS = 0.5;
    /** How often a tick is worked out again at the most, having met more. */
    private static final int AGAIN = 4;
    /** How much further than a wheel can come what is round it is gathered, in metres. */
    private static final double MORE = 0.1;

    /** With all that helps, explaining nothing. */
    public OffRoad() {
        this(new Explaining(), new Helped());
    }

    @Override
    public Explained<Machine, Rough, Why> simulated(final Rough before, final Tick tick,
                                                     final List<? extends Event<Machine>> events) {
        final Asked asked = events.stream().filter(Asked.class::isInstance).map(Asked.class::cast).findFirst()
                .orElseGet(Asked::new);
        final int resting = (int) (RESTS * tick.rate());
        if (before.still() > resting && asked.equals(before.asked())) {
            return new Explained<>(before, explaining.on() ? new Why.Worked(standing(before), 0, 0, true)
                    : Why.Unsaid.UNSAID);
        }
        // it, and all it draws
        final List<Rough> all = before.all();
        final List<List<Under>> under = all.stream().map(one -> under(one, tick.seconds())).toList();
        final List<List<Met>> met = all.stream().map(one -> (List<Met>) new ArrayList<Met>()).toList();
        Together working = worked(all, asked, tick.seconds(), under, met);
        for (int again = 0; again < AGAIN && more(all, working, met); again++) {
            working = worked(all, asked, tick.seconds(), under, met);
        }
        final Rough now = working.done(before.still());
        return new Explained<>(now, explaining.on() ? new Why.Worked(standing(now), working.met(), working.hardest(),
                false) : Why.Unsaid.UNSAID);
    }

    private int standing(final Rough now) {
        return now.all().stream().mapToInt(Rough::standing).sum();
    }

    /** Whether any of them, gone the way worked out, would come to more than it had {@code met}, which is added. */
    private boolean more(final List<Rough> all, final Together working, final List<List<Met>> met) {
        boolean any = false;
        for (int k = 0; k < all.size(); k++) {
            final List<Met> its = met.get(k);
            final Rough before = all.get(k);
            final List<Met> more = before.round().met(before.build().bulk(), before.moves(),
                    working.one(k).body().moves()).stream().filter(one -> its.stream().noneMatch(one::same)).toList();
            its.addAll(more);
            any |= !more.isEmpty();
        }
        return any;
    }

    /** What each wheel may come to, and how it holds: asked once a tick, for it is dear, and changes little. */
    private List<Under> under(final Rough before, final double seconds) {
        final Body body = new Body(before.build().mass(), before.build().turning(), before.moves());
        final Moves moves = before.moves();
        final double goes = (moves.goes().length() + moves.spins().length() * before.build().reach()) * seconds + MORE;
        final List<Under> under = new ArrayList<>();
        for (int k = 0; k < before.wheels().size(); k++) {
            final Corner corner = before.build().corners().get(k);
            final Spot at = corner.at().plus(new Spot(0, before.wheels().get(k).up(), 0));
            final Round about = before.round().about(body.out(at), corner.round() + goes);
            under.add(new Under(about, about.tyre(body.out(at.minus(new Spot(0, corner.radius(), 0))))));
        }
        return under;
    }

    /** The whole tick, the bodywork of each kept out of all it has {@code met}. */
    private Together worked(final List<Rough> all, final Asked asked, final double seconds,
                            final List<List<Under>> under, final List<List<Met>> met) {
        final int steps = (int) Math.ceil(seconds / SMALL - 1e-9);
        final List<Working> each = new ArrayList<>();
        for (int k = 0; k < all.size(); k++) {
            each.add(new Working(all.get(k), asked, helped, seconds, steps, under.get(k), met.get(k)));
        }
        final Together working = new Together(each, all.stream().flatMap(one -> one.behind().stream()).map(Behind::by)
                .toList());
        final List<Double> masses = all.stream().map(one -> one.build().mass()).toList();
        for (int step = 0; step < steps; step++) {
            working.step(seconds / steps, masses);
        }
        return working;
    }
}
