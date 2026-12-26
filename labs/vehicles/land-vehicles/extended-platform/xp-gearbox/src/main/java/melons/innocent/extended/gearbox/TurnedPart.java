package melons.innocent.extended.gearbox;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What is turned about one line, in steps from ahead back, each as far round as it is and as hollow: a shaft, a sleeve
 * that slides on one, the tube one goes through. How far along is how far behind where the gearbox is bolted to its
 * engine.
 *
 * @param from  where it begins
 * @param steps its steps, the first first
 * @param round how many flat sides it is round in
 */
public record TurnedPart(double from, List<Step> steps, int round) {

    /** How far round the hole in the middle of what is solid is: next to nothing. */
    private static final double SOLID = 0.05;
    private static final Vec3 BEHIND = new Vec3(0, 0, -1);

    public TurnedPart {
        steps = List.copyOf(steps);
        double at = from;
        for (final Step step : steps) {
            if (step.to() <= at || step.in() >= step.out()) {
                throw new IllegalArgumentException("a step that is nothing, from " + at + ": " + step);
            }
            at = step.to();
        }
    }

    /**
     * One of its steps.
     *
     * @param to  where it ends
     * @param out how far round it is
     * @param in  how far round the hole in it is
     */
    public record Step(double to, double out, double in) {
        /** One that is solid. */
        public Step(final double to, final double out) {
            this(to, out, SOLID);
        }
    }

    /** Where it ends. */
    public double to() {
        return steps.getLast().to();
    }

    /** How far round it is {@code along} it. */
    public double out(final double along) {
        return steps.stream().filter(s -> along <= s.to()).findFirst().orElseThrow().out();
    }

    /** Its form, about the line through {@code axis}. */
    public Mesh form(final Spot axis) {
        final List<Spot> outline = new ArrayList<>();
        final List<Spot> inside = new ArrayList<>();
        double at = from;
        for (final Step step : steps) {
            outline.add(new Spot(at, step.out()));
            outline.add(new Spot(step.to(), step.out()));
            inside.add(new Spot(at, step.in()));
            inside.add(new Spot(step.to(), step.in()));
            at = step.to();
        }
        outline.addAll(inside.reversed());
        return new Lathed(new Vec3(axis.u(), axis.v(), 0), BEHIND, distinct(outline), round).mesh();
    }

    /** {@code outline} without any place said twice running. */
    private List<Spot> distinct(final List<Spot> outline) {
        final List<Spot> all = new ArrayList<>();
        for (final Spot spot : outline) {
            if (all.isEmpty() || all.getLast().distance(spot) > 1e-9) {
                all.add(spot);
            }
        }
        return all;
    }
}
