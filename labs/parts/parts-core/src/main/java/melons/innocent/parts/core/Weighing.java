package melons.innocent.parts.core;

import com.example.fxsuite.vulkan.form.Mesh;

import java.util.function.UnaryOperator;

/**
 * What parts weigh, by how much their forms hold and how heavy what they are made of is. Right for a part whose form is
 * closed bodies that touch and do not run into one another, as a pressing's sheet is; where two bodies share the same
 * room, it is counted twice.
 *
 * @param madeOf what a part is made of, where it is designed in some material: another metal, or as designed
 */
public record Weighing(UnaryOperator<Material> madeOf) {

    /** Cubic centimetres to the cubic metre. */
    private static final double TO_THE_METRE = 1e6;

    /** Each made as it is designed. */
    public Weighing() {
        this(UnaryOperator.identity());
    }

    /** What {@code part} weighs, one of it, in kilograms. */
    public double kilograms(final Part part) {
        return volume(part.form()) * madeOf.apply(part.made().material()).density() / TO_THE_METRE;
    }

    /** What all of {@code built} weighs, in kilograms: a part on each side twice. */
    public double kilograms(final Assembled built) {
        return built.placed().keySet().stream().mapToDouble(p -> kilograms(p.part())).sum();
    }

    /** How much {@code form} holds, in cubic centimetres. */
    public double volume(final Mesh form) {
        double six = 0;
        for (int t = 0; t < form.triangles(); t++) {
            six += form.corner(t, 0).dot(form.corner(t, 1).cross(form.corner(t, 2)));
        }
        return six / 6;
    }
}
