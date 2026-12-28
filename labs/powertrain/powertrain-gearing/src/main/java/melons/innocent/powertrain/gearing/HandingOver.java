package melons.innocent.powertrain.gearing;

import melons.innocent.powertrain.running.Fuelling;
import melons.innocent.powertrain.running.Stood;

/**
 * An engine hauling through a gearbox that never lets go of it, being taken through a step: a copy of how it was,
 * changed as the step goes on and given back at the end. Made afresh for each step and never shared.
 *
 * <p>To change, what it turns the wheels by goes over smoothly from the one gear's to the other's; the engine, which
 * has to slow or gather speed for it, gives its swing to the wheels or takes it from them. Changing up, its fuel is
 * held back meanwhile.
 */
final class HandingOver {

    private static final double MINUTE = 60 / (2 * Math.PI);
    private static final double DEGREES = 6;
    /** How fast a clutch closes at most, a share a second. */
    private static final double AT_ONCE = 2;

    /** What joins the engine to the gearbox while they do not turn alike. */
    sealed interface Joint {

        /** How hard what is joined to the gearbox's side is to speed up. */
        double heavy();

        /** How much of the engine's fuel is left changing up; and how far the pedal is put down changing down. */
        double eased();

        double blips();
    }

    /** A dry or a wet clutch, slipping only to move off and to stop. */
    record ByClutch(Clutch clutch) implements Joint {

        @Override
        public double heavy() {
            return clutch.heavy();
        }

        @Override
        public double eased() {
            return 0.15;
        }

        @Override
        public double blips() {
            return 0.3;
        }
    }

    /** Oil, and a clutch in it that locks once it turns fast enough. */
    record ByOil(Converter converter) implements Joint {

        /** The clutch closes this far over idle and opens this far; closed, once it slips less than this. */
        private static final double CLOSES = 450;
        private static final double OPENS = 200;
        private static final double SLIPS = 25;

        @Override
        public double heavy() {
            return converter.heavy();
        }

        @Override
        public double eased() {
            return 0.45;
        }

        @Override
        public double blips() {
            return 0;
        }
    }

    private final HaulStand stand;
    private final Joint joint;
    private final double crosses;
    private final Fuelling fuelling;
    private final int gear;
    private Hauled.Box box;
    private double revs;
    private double speed;
    private double pushes;
    private double braking;
    private double makes;
    private double taken;
    private double given;
    private double turned;

    /** From how it {@code was}, to be in {@code gear}. */
    HandingOver(final HaulStand stand, final Joint joint, final double crosses, final Hauled was, final int gear) {
        this.stand = stand;
        this.joint = joint;
        this.crosses = crosses;
        this.gear = gear;
        this.fuelling = new Fuelling(stand.motor(), was.stood().engine());
        this.revs = was.stood().engine().revs();
        this.turned = was.stood().turned();
        this.speed = was.speed();
        this.pushes = was.pushes();
        this.box = was.box();
    }

    /** {@code seconds} on. */
    void on(final HaulAsked asked, final double seconds) {
        final double before = stand.load().by(ratio());
        staged(seconds);
        final boolean up = box.changing() && box.next() > box.gear();
        final boolean down = box.changing() && box.next() < box.gear();
        fuelling.followed(down ? Math.max(asked.throttle(), joint.blips()) : asked.throttle(), seconds);
        braking = fuelling.fires() && fuelling.shut() && box.locked() && asked.throttle() <= 0
                && stand.brake().filter(b -> revs >= b.from()).isPresent() ? asked.braking() : 0;
        final double at = revs;
        final double share = braking;
        makes = fuelling.pull(asked.on(), !box.locked(), revs, stand.load().lets(speed), up ? joint.eased() : 1)
                - stand.brake().map(b -> b.held(share, at)).orElse(0.0);
        final double by = stand.load().by(ratio());
        double moves = stand.load().heavy() + joint.heavy() * by * by;
        if (box.locked()) {
            moves += stand.motor().heavy() * by * by;
            given = makes - (stand.motor().heavy() + joint.heavy()) * speed * (by - before) / seconds;
        } else {
            passed(asked, seconds);
            revs = Math.max(0, revs + (makes - taken) / stand.motor().heavy() * MINUTE * seconds);
        }
        final double turns = stand.load().pushes(given, ratio());
        pushes = stand.load().gripped(turns);
        speed = stand.load().moved(speed, turns, moves, seconds);
        joined(at, seconds);
        turned += (at + revs) / 2 * DEGREES * seconds;
    }

    /** What the gearbox does next. */
    private void staged(final double seconds) {
        final double since = box.since() + seconds;
        if (box.changing()) {
            box = since < crosses ? box.on(seconds) : box.to(Hauled.Stage.IN, box.next(), box.next());
        } else if (gear != box.gear()) {
            box = box.to(speed > 0 ? Hauled.Stage.CROSSING : Hauled.Stage.IN, speed > 0 ? box.gear() : gear, gear);
        } else {
            box = box.on(seconds);
        }
    }

    /** What it turns by just now: on its way from one gear's to the next's while it changes. */
    private double ratio() {
        final Ladder ladder = stand.gears().ladder();
        final double from = ladder.ratio(box.gear());
        final double done = box.changing() ? Math.min(1, box.since() / crosses) : 0;
        return from + (ladder.ratio(box.next()) - from) * done * done * (3 - 2 * done);
    }

    /** What passes from the engine to the gearbox, the one slipping past the other. */
    private void passed(final HaulAsked asked, final double seconds) {
        final double idle = stand.motor().idle();
        final double slips = Math.signum(revs - box.turned());
        final double most = box.closed() + AT_ONCE * seconds;
        switch (joint) {
            case final ByClutch by -> {
                final double wants = fuelling.fires() ? by.clutch().slipping(revs, box.turned(), idle,
                        asked.throttle()) : 0;
                box = box.closed(Math.clamp(wants, 0, Math.min(1, most)));
                taken = slips * box.closed() * by.clutch().grips();
                given = taken;
            }
            case final ByOil by -> {
                final boolean closes = fuelling.fires() && box.turned() > idle + ByOil.CLOSES;
                box = box.closed(closes ? Math.min(1, most) : 0);
                final Converter.Passed oil = by.converter().passed(revs, box.turned());
                final double held = slips * box.closed() * by.converter().grip();
                taken = oil.taken() + held;
                given = oil.given() + held;
            }
        }
    }

    /** Joined, once both turn alike; let go again before the engine is stalled. {@code was} how fast it turned. */
    private void joined(final double was, final double seconds) {
        final double shaft = stand.load().turned(speed, ratio());
        final double idle = stand.motor().idle();
        final boolean locked = switch (joint) {
            case final ByClutch by -> shaft >= idle - 30 && box.closed() > 0
                    && (box.locked() || (was - box.turned()) * (revs - shaft) <= 0);
            case final ByOil by -> fuelling.fires() && shaft > idle + ByOil.OPENS && box.closed() > 0
                    && (box.locked() || Math.abs(revs - shaft) < ByOil.SLIPS);
        };
        if (locked) {
            revs = shaft;
            taken = makes - stand.motor().heavy() * (revs - was) / MINUTE / seconds;
        }
        box = box.joined(locked, shaft);
    }

    /** As it is now. */
    Hauled now() {
        return new Hauled(new Stood(fuelling.now(revs, Math.clamp(taken / stand.motor().pulling().pull(revs), 0, 1)),
                braking, makes, taken, turned), box, speed, pushes);
    }
}
