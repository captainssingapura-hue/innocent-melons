package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Fin;

/**
 * What the air does to the fins of an aircraft as it goes.
 *
 * @param fins them, from its middle of mass
 */
record Planes(List<Fin> fins) {

    /** How much more one is pushed for each radian the air comes at it off its edge, and how much at the most. */
    private static final double PUSHED = 3.4;
    private static final double MOST = 1.05;

    /** How hard one is pushed the way it faces, in newtons. */
    private double push(final Body body, final Fin fin) {
        final Spot goes = body.goes(body.out(fin.at()));
        final double fast = goes.length();
        if (fast < 0.1) {
            return 0;
        }
        final double off = Math.asin(Math.clamp(goes.dot(body.way(fin.faces())) / fast, -1, 1));
        return -0.5 * Craft.AIR * fast * fast * fin.area() * Math.clamp(PUSHED * off, -MOST, MOST);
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
