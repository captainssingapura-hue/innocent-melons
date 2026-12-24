package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * Where an exhaust manifold and a turbocharger are bolted together, the same on both: a plate with an opening for each
 * half of the engine's cylinders, side by side and not always as wide, so the one half's gas is kept from the other's
 * right to the wheel.
 *
 * @param wides  how wide each opening is, the way they are side by side, in turn
 * @param high   how high they are
 * @param apart  how thick what is between two is
 * @param past   how far past them the plate goes
 * @param thick  how thick it is
 * @param square how square they are: 2 round, more toward a box
 */
public record SplitFlange(List<Double> wides, double high, double apart, double past, double thick, double square) {

    private static final int ROUND = 24;

    public SplitFlange {
        wides = List.copyOf(wides);
    }

    /** From one side of its openings to the other. */
    public double across() {
        return wides.stream().mapToDouble(w -> w).sum() + apart * (wides.size() - 1);
    }

    /** How far on from its middle the middle of opening {@code k} is. */
    public double middle(final int k) {
        double at = -across() / 2;
        for (int i = 0; i < k; i++) {
            at += wides.get(i) + apart;
        }
        return at + wides.get(k) / 2;
    }

    /** Opening {@code k}: how wide, and how high. */
    public Section opening(final int k) {
        return new Section(wides.get(k), high, square);
    }

    /** Its plate, its middle at {@code at}, its openings side by side {@code along}. */
    public Mesh plate(final Vec3 at, final Vec3 along, final Vec3 up) {
        final double wide = across() / 2 + past;
        final double tall = high / 2 + past;
        final List<List<Spot>> holes = new ArrayList<>();
        for (int k = 0; k < wides.size(); k++) {
            holes.add(outline(opening(k), new Spot(middle(k), 0)));
        }
        return new Plate(List.of(new Spot(-wide, -tall), new Spot(wide, -tall), new Spot(wide, tall),
                new Spot(-wide, tall)), holes, at, along, up, thick).mesh();
    }

    private List<Spot> outline(final Section section, final Spot at) {
        final List<Spot> all = new ArrayList<>();
        for (int i = 0; i < ROUND; i++) {
            final double[] on = section.at(2 * Math.PI * i / ROUND);
            all.add(new Spot(at.u() + on[0], at.v() + on[1]));
        }
        return all;
    }
}
