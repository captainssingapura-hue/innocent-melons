package melons.innocent.earth.regions.text;

import java.util.ArrayList;
import java.util.List;

/** The sides of an outline, put together edge by edge. */
final class Sides {

    private final List<Side> done = new ArrayList<>();
    private final List<Step> steps = new ArrayList<>();
    private Way way;
    private int far;
    private int beside;

    /** One edge more, that way, with that beside it. */
    void add(final Way on, final int next) {
        if (far > 0 && next != beside) {
            side();
        } else if (far > 0 && on != way) {
            step();
        }
        way = on;
        beside = next;
        far++;
    }

    /** All of them, now that there is no edge more. */
    List<Side> all() {
        side();
        return done;
    }

    private void step() {
        steps.add(new Step(way, far));
        far = 0;
    }

    private void side() {
        step();
        done.add(new Side(beside, steps));
        steps.clear();
    }
}
