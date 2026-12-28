package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.belts.ToothedPulley;
import melons.innocent.powertrain.existences.Transmission;

import java.util.ArrayList;
import java.util.List;

/**
 * What a twin's gearbox gives its turning out by: a toothed belt's pulley, steel, on the countershaft's end out of the
 * crankcase, on the bike's right, at the crankcase's back end; of 34 teeth for a belt 24 mm wide, after the reference
 * bike's, at 11 mm pitch, an estimate. Its points: where the countershaft comes out, and the middle of its belt.
 *
 * @param figures the engine's figures
 */
public record OutputPulley(EngineFigures figures) {

    /** How many teeth it has, how far one of its belt's teeth is from the next, and how wide the belt is. */
    public static final int TEETH = 34;
    public static final double PITCH = 1.1;
    public static final double WIDE = 2.4;
    private static final Vec3 ALONG = new Vec3(0, 0, 1);
    private static final int ROUND = 24;
    /** How far out its plane is past the crankcase's back end. */
    private static final double OUT = 2;

    /** Where its belt's plane is, along the crank. */
    public double plane() {
        return figures.length() + OUT;
    }

    /** How far round it is to its belt's line. */
    public double round() {
        return pulley().round();
    }

    /** Where the countershaft it is on is, across the crank. */
    public Spot countershaft() {
        return new GearboxFigures(figures).countershaft();
    }

    /** It. */
    Part part() {
        final Spot shaft = countershaft();
        final Vec3 at = new Vec3(shaft.u(), shaft.v(), plane());
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> made = new ArrayList<>(pulley().forms(at));
        made.add(shapes.drum(new Vec3(shaft.u(), shaft.v(), figures.length()), at.plus(ALONG.times(1.6)), 1.6));
        return new Part(figures.name() + " output pulley", Group.ENGINE, false, List.of(new Point("countershaft",
                new Vec3(shaft.u(), shaft.v(), figures.length())), new Point("belt", at)), shapes.joined(made),
                new Made(Material.STEEL, true)).as(new Transmission.OutputPulley());
    }

    private ToothedPulley pulley() {
        return new ToothedPulley(TEETH, PITCH, WIDE);
    }
}
