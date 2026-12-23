package melons.innocent.demos.minimap;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.villages.Oblong;

import java.util.ArrayList;
import java.util.List;

/** A piece of ground as a test looks at it: spots all over it, its edges among them. */
record Oblongs(Oblong of) {

    List<Spot> spots(final double apart) {
        final List<Spot> all = new ArrayList<>();
        for (double x = -of.wide(); x <= of.wide(); x += apart) {
            for (double z = -of.deep(); z <= of.deep(); z += apart) {
                all.add(of.middle().plus(of.right().times(x)).plus(of.ahead().times(z)));
            }
        }
        return all;
    }
}
