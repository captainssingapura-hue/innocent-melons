package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Fin;

/**
 * What the air does to the fins of an aircraft as it goes.
 *
 * @param fins  them, from its middle of mass
 * @param steer how far the rudders on them are turned, in radians: as if the air came at them from so much further off
 * @param thick how heavy a cubic metre of the air is
 */
record Planes(List<Fin> fins, double steer, double thick) {

    /** How much more one is pushed for each radian the air comes at it off its edge, and how much at the most. */
    private static final double PUSHED = 3.4;
    private static final double MOST = 1.05;

    /** Those with nothing on them to steer by, or that not turned. */
    Planes(final List<Fin> fins, final double thick) {
        this(fins, 0, thick);
    }

    /** The same with their rudders put over so as to turn {@code body} so hard about its way up, as far as they go. */
    Planes steered(final Body body, final double turns, final double most) {
        double does = 0;
        for (final Fin fin : fins) {
            final double fast = body.goes(body.out(fin.at())).length();
            does -= 0.5 * thick * fast * fast * fin.area() * PUSHED * fin.at().cross(fin.faces()).up();
        }
        return Math.abs(does) < 1 ? this : new Planes(fins, Math.clamp(turns / does, -most, most), thick);
    }

    /** How hard one is pushed the way it faces, in newtons. */
    private double push(final Body body, final Fin fin) {
        final Spot goes = body.goes(body.out(fin.at()));
        final double fast = goes.length();
        if (fast < 0.1) {
            return 0;
        }
        final double off = Math.asin(Math.clamp(goes.dot(body.way(fin.faces())) / fast, -1, 1));
        return -0.5 * thick * fast * fast * fin.area() * Math.clamp(PUSHED * (off + steer), -MOST, MOST);
    }

    /** How hard all of them together, in the world. */
    Spot pushes(final Body body) {
        return fins.stream().map(fin -> body.way(fin.faces().times(push(body, fin)))).reduce(new Spot(0, 0, 0),
                Spot::plus);
    }

    /** How hard they turn it about its own ways, in newton metres. */
    Spot turns(final Body body) {
        return fins.stream().map(fin -> fin.at().cross(fin.faces().times(push(body, fin)))).reduce(new Spot(0, 0, 0),
                Spot::plus);
    }

    /** {@code body} pushed by them. */
    void push(final Body body) {
        fins.forEach(fin -> body.pushed(body.way(fin.faces().times(push(body, fin))), body.out(fin.at())));
    }
}
