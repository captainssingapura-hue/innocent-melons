package melons.innocent.core.driving.balance;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import melons.innocent.core.driving.Open;
import melons.innocent.core.driving.Pushed;
import melons.innocent.core.driving.Told;

/**
 * The user's paper's figures of its section 9, as the engine comes to them at so many ticks a second, each beside
 * what the paper says and the places it gives it to.
 *
 * @param rate how many ticks to a second
 */
record Figures(int rate) {

    /**
     * A figure: what it is, what the paper says, to how many places it says it, and what the engine comes to.
     *
     * @param paper  what the paper says
     * @param places to how many places after the point
     * @param ours   what the engine comes to
     */
    record Figure(double paper, int places, double ours) {

        /** Within a hundredth of it, or within the paper's own rounding where that is wider. */
        boolean held() {
            return Math.abs(ours - paper) <= Math.max(0.01 * Math.abs(paper), 0.5 * Math.pow(10, -places) + 1e-9);
        }
    }

    /** Every figure, by its name. */
    Map<String, Figure> all() {
        final Map<String, Figure> all = new LinkedHashMap<>();
        half(all, 10, -0.242, 0.25, 0.10, 12.7, 21.4, 23.0, 0.44);
        half(all, 25, -0.049, 0.30, 0.06, 7.3, 16.6, 144.0, 0.44);
        throttled(all);
        full(all, 1, 2.9, 2.0);
        full(all, 3, 24.6, 2.0);
        full(all, 6, 47.7, 3.3);
        final Balanced last = last(20, 1);
        all.put("full lean at 20 m/s, degrees", new Figure(47.7, 1, Math.toDegrees(last.own().lean())));
        all.put("full lean at 20 m/s, lateral g", new Figure(1.10, 2, last.speed() * last.own().yaw() / 9.81));
        return all;
    }

    private void half(final Map<String, Figure> all, final double speed, final double peak, final double lasts,
                      final double drift, final double half, final double whole, final double radius, final double g) {
        final Trial trial = new Trial(rate);
        final List<Balanced> states = trial.ridden(speed, new Told(0, 0, 0.5), 30);
        double least = 0;
        double leftmost = 0;
        int first = -1;
        int latest = -1;
        for (int k = 0; k < states.size(); k++) {
            final Leant own = states.get(k).own();
            least = Math.min(least, own.yaw());
            leftmost = Math.min(leftmost, own.aside());
            if (own.yaw() < 0) {
                first = first < 0 ? k : first;
                latest = k;
            }
        }
        final Balanced end = states.getLast();
        final String at = " at " + (int) speed + " m/s";
        all.put("peak wrong-way yaw" + at + ", rad/s", new Figure(peak, 3, least));
        all.put("wrong-way duration" + at + ", s", new Figure(lasts, 2, (latest - first) / (double) rate));
        all.put("drift the wrong way" + at + ", m", new Figure(drift, 2, -leftmost));
        all.put("lean at 0.5 s" + at + ", degrees", new Figure(half, 1, deg(trial.at(states, 0.5))));
        all.put("lean at 1.0 s" + at + ", degrees", new Figure(whole, 1, deg(trial.at(states, 1.0))));
        all.put("steady radius" + at + ", m", new Figure(radius, 1, end.speed() / end.own().yaw()));
        all.put("lateral g" + at, new Figure(g, 2, end.speed() * end.own().yaw() / 9.81));
    }

    private void throttled(final Map<String, Figure> all) {
        final Trial trial = new Trial(rate);
        final List<Balanced> states = trial.ridden(new Open(), 15, new Told(0, 0, 0.5), 8, new Pushed(4, 2, 0));
        final Balanced before = trial.at(states, 4);
        final Balanced after = states.getLast();
        all.put("radius at 15 m/s before the throttle, m", new Figure(51.8, 1, before.speed() / before.own().yaw()));
        all.put("speed 4 s after the throttle, m/s", new Figure(23, 0, after.speed()));
        all.put("radius at 23 m/s after the throttle, m", new Figure(121.8, 1, after.speed() / after.own().yaw()));
    }

    private void full(final Map<String, Figure> all, final double speed, final double lean, final double radius) {
        final Balanced last = last(speed, 1);
        all.put("full lean at " + (int) speed + " m/s, degrees", new Figure(lean, 1, deg(last)));
        all.put("full lean at " + (int) speed + " m/s, radius, m", new Figure(radius, 1, last.speed()
                / last.own().yaw()));
    }

    private Balanced last(final double speed, final double steer) {
        return new Trial(rate).ridden(speed, new Told(0, 0, steer), 20).getLast();
    }

    private double deg(final Balanced state) {
        return Math.toDegrees(state.own().lean());
    }
}
