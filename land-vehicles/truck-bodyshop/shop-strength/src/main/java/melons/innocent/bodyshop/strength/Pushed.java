package melons.innocent.bodyshop.strength;

import java.util.List;

/**
 * What came of pushing a cell: how hard it had to be pushed to move so far, step by step, each step an end of a bar
 * giving.
 *
 * @param steps how hard and how far, from nought on
 */
public record Pushed(List<Step> steps) {

    /**
     * One step.
     *
     * @param moved   how far what is pushed has moved the way it is pushed, in centimetres
     * @param newtons how hard it is pushed by then
     * @param gave    the bar whose end gives there; nothing at the first and the last
     */
    public record Step(double moved, double newtons, String gave) {
    }

    public Pushed {
        steps = List.copyOf(steps);
    }

    /** How hard it is pushed when the first end of a bar gives. */
    public double first() {
        return steps.stream().filter(s -> !s.gave().isEmpty()).findFirst().orElse(steps.getLast()).newtons();
    }

    /** How hard it is pushed by the time it has moved {@code far}. */
    public double newtons(final double far) {
        for (int k = 1; k < steps.size(); k++) {
            final Step a = steps.get(k - 1);
            final Step b = steps.get(k);
            if (far <= b.moved() && b.moved() > a.moved()) {
                return a.newtons() + (b.newtons() - a.newtons()) * (far - a.moved()) / (b.moved() - a.moved());
            }
        }
        throw new IllegalArgumentException("it was not pushed as far as " + far);
    }

    /**
     * How far it has moved by the time it has taken up so many {@code joules}; without end, if it was not pushed far
     * enough to.
     */
    public double moved(final double joules) {
        double taken = 0;
        for (int k = 1; k < steps.size(); k++) {
            final Step a = steps.get(k - 1);
            final Step b = steps.get(k);
            final double far = (b.moved() - a.moved()) / 100;
            final double more = (a.newtons() + b.newtons()) / 2 * far;
            if (taken + more >= joules) {
                return a.moved() + 100 * within(a.newtons(), (b.newtons() - a.newtons()) / far, joules - taken);
            }
            taken += more;
        }
        return Double.POSITIVE_INFINITY;
    }

    /** How far, in metres, a push of {@code newtons} that grows by {@code more} a metre goes to do so much work. */
    private double within(final double newtons, final double more, final double joules) {
        return 2 * joules / (newtons + Math.sqrt(newtons * newtons + 2 * more * joules));
    }
}
