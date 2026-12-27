package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What pumps an engine's oil: two gears turning in one close case, one driven and the other by it, the oil carried
 * round in their teeth. Its case is bolted by a flange to what holds it, and the driven gear's shaft goes on out
 * behind. It is made closed, as if filled by its gears, which are not drawn, nor the ways its oil comes and goes.
 *
 * @param round  how far round either gear's end of its case is
 * @param beside how far beside the driven one the other is, and which way: across, and up
 * @param flange how far past its case its flange goes, and how thick it is
 * @param shaft  how far round its shaft is
 * @param sides  how many flat sides it is round in
 * @param made   what it is made of
 */
public record GearPump(double round, Spot beside, Spot flange, double shaft, int sides, Made made) {

    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);

    /**
     * It, called {@code name}, on what is ahead of {@code at}, its case {@code deep} long behind that and its shaft
     * {@code reach}. Its points: its foot, and where the gear on its shaft begins, {@code gear} behind.
     */
    public Part part(final String name, final Vec3 at, final double deep, final double gear, final double reach) {
        final List<Mesh> forms = List.of(length(at, flange.v(), round + flange.u()),
                length(at.plus(new Vec3(0, 0, -flange.v())), deep - flange.v(), round),
                new Shapes(sides).drum(at.plus(new Vec3(0, 0, -deep)), at.plus(new Vec3(0, 0, -reach)), shaft));
        return new Part(name, Group.ENGINE, false, List.of(new Point("foot", at),
                new Point("gear", at.plus(new Vec3(0, 0, -gear)))), new Shapes(sides).joined(forms), made)
                .as(new EngineParts.OilPump());
    }

    /** A length of its case behind {@code at}, {@code radius} round each gear. */
    private Mesh length(final Vec3 at, final double deep, final double radius) {
        final Outlines drawn = new Outlines(sides);
        final List<Spot> both = new ArrayList<>(drawn.circle(new Spot(0, 0), radius));
        both.addAll(drawn.circle(beside, radius));
        return new Plate(new Hull(both).outline(), List.of(), at.plus(new Vec3(0, 0, -deep / 2)), ACROSS, UP, deep)
                .mesh();
    }
}
