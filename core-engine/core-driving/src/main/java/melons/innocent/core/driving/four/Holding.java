package melons.innocent.core.driving.four;

/**
 * What a car's tyres give for a tick of what they are asked, each axle within one circle of grip shared between
 * pulling across and pushing along: the pull across asked shared between the axles as a steady turn shares it, and
 * where either axle cannot hold its share with what it pushes along, both are given less, in proportion; so asked too
 * much it runs wide, or its braking lengthens. Its pull across is never more than would lift its inner wheels; and
 * where nothing presses it on the road its tyres give nothing.
 *
 * @param limits what its tyres and weight allow
 * @param slope  how the road slopes under it
 * @param own    what its engine keeps of it, a tick before
 * @param speed  how fast it goes, in metres a second
 */
record Holding(Limits limits, Slope slope, Held own, double speed) {

    /** What its tyres give of {@code turned} and {@code pushing}, its weight shared as it was a tick before. */
    Forces held(final Turned turned, final Pushing pushing) {
        final Car car = limits.car();
        final double pressed = limits.pressed(slope, speed, own.yaw());
        if (pressed <= 0) {
            return new Forces(0, own.yaw(), Bound.LIFTED);
        }
        final Loads loads = limits.loads(slope, speed, own.yaw(), own.pushed());
        final Tyres tyres = limits.tyres();
        // what the axles hold is reckoned of the turn asked, not of the turn it has come to: a share taken of a turn
        // that is itself still coming would be taken again each tick, and braking hard it would never turn at all
        final double asked = limits.across(slope, speed, turned.asked());
        final double front = share(tyres.front(loads), pushing.front(), asked * car.behind() / car.wheelbase());
        final double rear = share(tyres.rear(loads), pushing.rear(), asked * car.ahead() / car.wheelbase());
        final double kept = Math.min(front, rear);
        final double most = Math.abs(asked) * kept;
        final double across = limits.across(slope, speed, turned.yaw());
        final boolean wide = Math.abs(across) > most;
        double got = wide ? Math.copySign(most, across) : across;
        Bound bound = kept < 1 ? front <= rear ? Bound.FRONT : Bound.REAR : turned.locked() ? Bound.LOCK
                : Bound.NOTHING;
        final double over = pressed * car.overturns();
        if (Math.abs(got) >= over * (1 - 1e-6)) {
            got = Math.copySign(over, got);
            bound = Bound.OVERTURNING;
        }
        final double yaw = wide || bound == Bound.OVERTURNING ? limits.turning(slope, speed, got) : turned.yaw();
        return new Forces(pushing.front() * front + pushing.rear() * rear, yaw, bound);
    }

    /** How much of what an axle is asked, {@code along} and {@code across}, it gives, holding {@code holds}. */
    private double share(final double holds, final double along, final double across) {
        final double asked = Math.hypot(along, across);
        return asked <= holds ? 1 : holds / asked;
    }

    /**
     * What a car's tyres give for a tick.
     *
     * @param ahead how hard they push it along, in newtons
     * @param yaw   how fast it turns
     * @param bound what held it back, if anything
     */
    record Forces(double ahead, double yaw, Bound bound) {
    }

    /**
     * How fast a car's steering asks it to turn.
     *
     * @param yaw    how fast, a tick on, coming to what is asked with its lag
     * @param locked whether its front wheels are on their lock
     * @param asked  how fast it is asked to turn in the end
     */
    record Turned(double yaw, boolean locked, double asked) {
    }
}
