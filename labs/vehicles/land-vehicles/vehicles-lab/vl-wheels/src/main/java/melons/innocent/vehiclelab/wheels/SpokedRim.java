package melons.innocent.vehiclelab.wheels;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;

import java.util.ArrayList;
import java.util.List;

/**
 * The spoked rim, as the GLM platform's large cars wear: its barrel; its centre, a drum from the hub's face out to
 * its face; and ten round spokes, cast with it, out from its centre on its face to the barrel.
 *
 * @param shapes what it is shaped with
 * @param cap    how far round its centre is
 * @param bore   how far round the hole through that is; nought, and none is drawn
 * @param face   how far out of the wheel's middle its spokes are, where it is wide enough
 */
public record SpokedRim(Shapes shapes, double cap, double bore, double face) implements Rim {

    /** How many spokes; how far out a car's are from the wheel's middle; how thick they are. */
    private static final int SPOKES = 10;
    private static final double FACE = 5;
    private static final double SPOKE = 1.4;

    /** One with a car's centre. */
    public SpokedRim(final Shapes shapes) {
        this(shapes, 8);
    }

    /** One with no hole drawn through its centre. */
    public SpokedRim(final Shapes shapes, final double cap) {
        this(shapes, cap, 0, FACE);
    }

    @Override
    public Mesh mesh(final WheelSize size, final double mount) {
        final double reach = inside(size);
        final Vec3 middle = new Vec3(Math.max(mount + 1, Math.min(face, barrel(size) / 2 - 2)), 0, 0);
        final List<Mesh> forms = new ArrayList<>();
        forms.add(shapes.band(new Vec3(0, 0, 0), reach, thick(), barrel(size), 0, 360));
        final Vec3 back = new Vec3(mount, 0, 0);
        final Vec3 front = middle.plus(new Vec3(1, 0, 0));
        forms.add(bore == 0 ? shapes.drum(back, front, cap) : new Sleeve(back.plus(front).times(0.5),
                front.minus(back), front.minus(back).length(), cap, bore, shapes.round()).mesh());
        for (int k = 0; k < SPOKES; k++) {
            final double turn = 2 * Math.PI * k / SPOKES;
            final Vec3 out = new Vec3(0, Math.sin(turn), Math.cos(turn));
            forms.add(shapes.capsule(middle.plus(out.times(cap - 1)), middle.plus(out.times(reach)), SPOKE));
        }
        return shapes.joined(forms);
    }
}
