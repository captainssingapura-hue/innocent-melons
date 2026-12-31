package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import melons.innocent.core.driving.Brought;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.driving.Told;
import melons.innocent.core.driving.balance.Balance;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.driving.balance.Leant;
import melons.innocent.core.tick.Tick;
import melons.innocent.driving.guidance.Finder;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.driving.guidance.Spot;
import melons.innocent.road.sections.MapWorks;

/**
 * The motorcycle as it is ridden: by the rider along the way that is to be gone, or from the keys anywhere on the roads
 * ({@link Loose}). Given to the rider it goes on along that way from where it is, or back to it. To be used on one
 * thread.
 *
 * <p>With {@code -Dride.line=true} it keeps to the line of its way from the keys as well, as every ride did at first: a
 * ride that was kept then is played again so.
 */
final class Rolling {

    /** How far off the line, in metres, and how far off its heading, in radians, the rider takes it as it is. */
    private static final double BESIDE = 4;
    private static final double TURNED = 0.8;
    private static final double LOOKED = 0.25;
    private static final double METRE = 100;

    private final Balance engine = new Balance();
    private final Finder finder;
    private final Loose loose;
    private final Onward onward;
    private final boolean line = Boolean.getBoolean("ride.line");
    private Riding riding;
    private Balanced now;
    private String section;
    private boolean self;
    /** The step of its way it had come as far as when that was last asked, and how far it has gone since, in cm. */
    private int gone;
    private double far;
    private final InItsWay way;
    private final Filled filled;

    /** {@code riding} from {@code first}, on its way, with nothing in it. */
    Rolling(final Riding riding, final Balanced first) {
        this(riding, first, new InItsWay());
    }

    /** {@code riding} from {@code first}, on its way, with what {@code way} says in it. */
    Rolling(final Riding riding, final Balanced first, final InItsWay way) {
        this.way = way;
        this.filled = riding.bike().filled();
        this.riding = riding;
        this.now = first;
        this.self = true;
        final MapWorks map = riding.road().map();
        this.finder = new Finder(map);
        this.loose = new Loose(new Surface(map, riding.road().datum()), engine);
        this.onward = new Onward(map, riding.road().course());
        this.section = riding.read().at(first.own().along()).section();
    }

    Balanced now() {
        return now;
    }

    /** Whether the rider rides it. */
    boolean self() {
        return self;
    }

    /** A step on, as {@code keys} have it. */
    Balanced stepped(final Keys keys, final boolean taken, final Tick tick) {
        far += Math.abs(now.speed()) * METRE * tick.seconds();
        if (line) {
            self = keys.self();
            now = keptTo(keys.recovers() ? cleared() : now, self ? Optional.empty() : Optional.of(keys.told()), tick);
            return now;
        }
        if (keys.self() && !self && taken) {
            takenOver();
        } else if (!keys.self() && self) {
            let();
        }
        if (keys.recovers()) {
            recovered();
        }
        if (self) {
            now = keptTo(now, Optional.empty(), tick);
        } else {
            final Loose.Stood alone = loose.stepped(new Loose.Stood(now, section), keys.told(), tick);
            final List<Brought> found = way.found(filled.body(), now, alone.now(), tick.seconds());
            final Loose.Stood stood = found.isEmpty() ? alone : loose.brought(alone, found.getLast());
            now = stood.now();
            section = stood.section();
        }
        return now;
    }

    /**
     * A step on from {@code from} along the line of its way, told by the rider unless something is {@code told}: its
     * engine's step as if nothing were in its way, put right by that for what the core finds is.
     */
    private Balanced keptTo(final Balanced from, final Optional<Told> told, final Tick tick) {
        final var alone = engine.simulated(from, tick, List.of(told.orElseGet(() -> riding.rider().told(from))));
        return engine.correctionS1(from, tick, alone, way.found(filled.body(), from, alone.state(), tick.seconds()))
                .state();
    }

    /** It on the middle of its line, where it is or as near back along it as there is room. */
    private Balanced cleared() {
        return now.recovered(way.room(filled.body(), now.course(), now.own().along()));
    }

    /** The room it fills. */
    Filled filled() {
        return filled;
    }

    /** Let go of the way, where it is. */
    private void let() {
        section = riding.read().at(now.own().along()).section();
        spot().ifPresent(this::come);
        final Loose.Stood stood = loose.loosed(now, section);
        now = stood.now();
        section = stood.section();
        self = false;
    }

    private void come(final Spot spot) {
        final int before = gone;
        gone = onward.come(spot, gone, far);
        far = gone == before ? far : 0;
    }

    /** Given to the rider, if there is a way on. */
    private void takenOver() {
        spot().ifPresent(spot -> {
            come(spot);
            onward.from(spot, gone).ifPresent(on -> {
                gone = on.gone();
                riding = riding.along(on.course());
                now = onTheLine(spot);
                self = true;
            });
        });
    }

    /** It where it is on the line it is to go along; or set on that, where it is far off it or heads another way. */
    private Balanced onTheLine(final Spot spot) {
        final Stated.Leg first = riding.read().legs().getFirst();
        final double x = now.going().at().across() / 100;
        final double z = now.going().at().along() / 100;
        double along = 0;
        double least = Double.POSITIVE_INFINITY;
        for (double s = first.from(); s <= first.to(); s += LOOKED) {
            final Lie lie = riding.read().sampled().at(s);
            final double off = Math.hypot(lie.x() - x, lie.z() - z);
            if (off < least) {
                least = off;
                along = s;
            }
        }
        // and to the very place beside it
        final Lie near = riding.read().sampled().at(along);
        along += (x - near.x()) * Math.sin(near.heading()) + (z - near.z()) * Math.cos(near.heading());
        along = Math.clamp(along, 0, riding.read().sampled().length());
        final Lie lie = riding.read().sampled().at(along);
        final double aside = (x - lie.x()) * Math.cos(lie.heading()) - (z - lie.z()) * Math.sin(lie.heading());
        final double off = Math.IEEEremainder(Math.toRadians(now.going().heading()) - lie.heading(), 2 * Math.PI);
        final boolean kept = Math.abs(aside) < BESIDE && Math.abs(off) < TURNED;
        final Leant own = kept ? new Leant(along, aside, off, now.own().lean(), now.own().leaning(), now.own().aimed(),
                now.own().yaw()) : new Leant(along, 0);
        return new Balanced(now.bike(), riding.read().sampled(), own.going(riding.read().sampled(), kept ? now.speed()
                : 0, now.going().rolled()), now.drive(), now.facts(), own);
    }

    /** Set in the middle of a lane where it is, facing along it, upright and still. */
    private void recovered() {
        if (self) {
            now = cleared();
            return;
        }
        spot().ifPresent(spot -> {
            final Riding there = riding.along(new MapWorks.Course(List.of(new MapWorks.Course.Step(spot.section(), spot
                    .way().comes(), spot.way().goes()))));
            final double along = spot.along() / spot.length() * there.read().sampled().length();
            final Loose.Stood stood = loose.loosed(new Balanced(now.bike(), there.read().sampled(), way.room(filled
                    .body(), there.read().sampled(), along), 0, now.drive(), now.facts()), spot.section());
            now = stood.now();
            section = stood.section();
        });
    }

    private Optional<Spot> spot() {
        return finder.spot(new Fix(now.going().at().across(), now.going().at().along(), now.going().at().up() + riding
                .road().datum(), now.going().heading()));
    }

    /** Where on the roads it is: the section, how far along it, and what carries it there. */
    String where() {
        if (self || line) {
            return riding.at(now);
        }
        return spot().map(spot -> String.format(Locale.ROOT, "%s, %.0f m along (%s)", section, spot.along() / 100,
                riding.road().works().under(section, spot.along() / 100))).orElse(section);
    }
}
