package melons.innocent.core.flying;

import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Flown;

/**
 * What keeps an aircraft upright in the air, as whoever flies one could not by themselves: from how it is to go, which
 * way it is to lean and how hard it is to be lifted; and from how it leans, how it is to be turned. It knows neither
 * who asks nor what moves the aircraft, and keeps nothing: handed the same, it wants the same.
 *
 * @param helped what is made of what is asked
 * @param by     what moves it
 * @param supply what that has its power from
 */
record Computer(Helped helped, Lifting by, Supply supply) {

    /**
     * What it wants of what moves the aircraft.
     *
     * @param lifts how hard it is to lift
     * @param turns how hard it is to turn it, about each of its own ways
     * @param tilts how far its rotors are to be tilted ahead beside that, in radians, for it to roll on its wheels
     */
    record Wants(double lifts, Spot turns, double tilts) {

        /** In the air. */
        Wants(final double lifts, final Spot turns) {
            this(lifts, turns, 0);
        }

        /** {@code tilt}, tilted ahead so far more. */
        Spot tilted(final Spot tilt) {
            return tilt.plus(new Spot(tilts, 0, 0));
        }
    }

    /** What it wants of {@code body}, as it is {@code now} and told {@code asked}. */
    Wants wants(final Body body, final Moment now, final Asked asked) {
        final Craft craft = now.craft();
        final double most = by.most(body, supply) / craft.mass();
        final Spot over = body.way(by.balanced(body));
        // what the air holds it back with is made up for, and what pushes it beside its lift
        final Spot goes = body.goes();
        final Spot held = goes.times(0.5 * by.thick() * craft.drag() * goes.length() /
                craft.mass()).minus(by.aside(body) .times(1 / craft.mass()));
        final Spot made = helped.ground().goesOn() ? held : held.minus(now.ahead().times(held.dot(now.ahead())));
        final Spot hurries = hurried(now, asked).plus(made).plus(now.borne().hurries(asked.climbs() > 0));
        // what there is goes to holding it up first, and what is left of that to going anywhere; with no power it sinks
        // whatever it does, and leans all the same
        final double up = Math.clamp(hurries.up() + now.pull(), 0, supply.steady() > 0 ? most * now.borne().leaves()
                : most * Math.cos(craft
                .flown().leans()));
        final Spot level = level(now, hurries, up, Math.sqrt(most * most - up * up));
        final Spot to = level.plus(new Spot(0, Math.max(1e-3, up), 0));
        return new Wants(craft.mass() * Math.max(0, to.dot(over)), turned(craft, body, over, to.unit(), helped.round()
                .turns(now, asked)));
    }

    /** How it is to go faster or slower every way, for what is {@code asked}. */
    Spot hurried(final Moment now, final Asked asked) {
        return helped.ground().hurries(now, asked).plus(new Spot(0, helped.up().hurries(now, asked), 0));
    }

    /** How it is to be hurried over the ground, no harder than {@code most}, nor than it may lean, so held up. */
    private Spot level(final Moment now, final Spot hurries, final double up, final double most) {
        final Flown flown = now.craft().flown();
        final double leans = up * Math.tan(flown.leans());
        final Spot level = now.ahead().times(Math.clamp(hurries.dot(now.ahead()), -by.leans(supply).back() * leans,
                by.leans(supply) .ahead() * leans)).plus(now.right().times(hurries.dot(now.right())));
        final double banks = Math.min(up * Math.tan(flown.banks()), most);
        return level.length() > banks ? level.times(banks / level.length()) : level;
    }

    /**
     * What turns it so that what lifts it comes to face {@code to}, and it goes round as fast as {@code round}
     * says.
     */
    private Spot turned(final Craft craft, final Body body, final Spot over, final Spot to, final double round) {
        final double quick = craft.nimble().leans();
        final Spot axis = over.cross(to);
        final double off = Math.atan2(axis.length(), over.dot(to));
        final Spot about = axis.length() < 1e-9 ? new Spot(0, 0, 0) : axis.unit().times(off);
        final Spot spins = body.spins();
        final double turns = spins.dot(over);
        final Spot tips = spins.minus(over.times(turns));
        final Spot gathers = about.times(quick * quick).minus(tips.times(2 * quick)).plus(over.times(craft.nimble()
                .turns() * (round - turns)));
        final Spot own = new Spot(gathers.dot(body.way(new Spot(1, 0, 0))), gathers.dot(body.way(new Spot(0, 1, 0))),
                gathers.dot(body.way(new Spot(0, 0, 1))));
        return new Spot(own.across() * craft.turning().across(), own.up() * craft.turning().up(), own.along() * craft
                .turning().along());
    }
}
