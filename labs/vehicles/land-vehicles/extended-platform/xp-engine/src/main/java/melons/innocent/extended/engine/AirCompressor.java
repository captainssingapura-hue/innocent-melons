package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * What presses the air a vehicle's brakes work by: a small engine's case the other way about, one cylinder on it, its
 * crank turned by a gear on its end. Its case is hollow, its crank a plain shaft through it; its piston and its valves
 * are not drawn.
 *
 * @param bore   how far across its cylinder is
 * @param stroke how far its piston goes
 * @param wall   how thick its case is, and its cylinder with the water round it
 * @param round  how far round its case is
 * @param length how long that is
 * @param flange how far past its case the flange it is bolted by goes, and how thick it is
 * @param rod    how far its piston's top is from its crank, over half its stroke
 * @param head   how far past its cylinder its head goes, and how tall it is
 * @param pipe   how far round the pipe its air comes in by is, and how long
 * @param shaft  how far round its shaft is
 * @param sides  how many flat sides it is round in
 * @param made   what it is made of
 */
public record AirCompressor(double bore, double stroke, Spot wall, double round, double length, Spot flange, double rod,
                            Spot head, Spot pipe, double shaft, int sides, Made made) {

    /** What its piston sweeps, in cubic centimetres. */
    public double swept() {
        return Math.PI * bore * bore / 4 * stroke;
    }

    /**
     * It, called {@code name}, on what is behind {@code at}, its case going {@code ahead} from that, its cylinder
     * leaning {@code leaning}; its shaft {@code reach} out behind. Its points: its foot; where the gear on its shaft
     * begins, {@code gear} behind; and where its air comes in.
     */
    public Part part(final String name, final Vec3 at, final Vec3 ahead, final Vec3 leaning, final double gear,
                     final double reach) {
        final Vec3 way = ahead.unit();
        final Vec3 out = leaning.unit();
        final Vec3 middle = at.plus(way.times(length / 2));
        final double top = stroke / 2 + rod;
        final double outer = bore / 2 + wall.v();
        final Vec3 capped = middle.plus(out.times(top));
        final Vec3 inlet = capped.plus(out.times(head.v() / 2)).plus(way.times(outer + head.u()));
        final Shapes shapes = new Shapes(sides);
        final List<Mesh> forms = List.of(cased(at, way),
                shapes.drum(at.minus(way.times(reach)), at.plus(way.times(length)), shaft),
                new Sleeve(middle.plus(out.times((round + top) / 2)), out, top - round, outer, bore / 2, sides).mesh(),
                shapes.drum(capped, capped.plus(out.times(head.v())), outer + head.u()),
                shapes.drum(inlet.minus(way.times(head.u())), inlet.plus(way.times(pipe.v())), pipe.u()));
        return new Part(name, Group.ENGINE, false, List.of(new Point("foot", at),
                new Point("gear", at.minus(way.times(gear))), new Point("air", inlet.plus(way.times(pipe.v())))),
                shapes.joined(forms), made).as(new EngineParts.AirCompressor());
    }

    /** Its case and its flange, round its shaft. */
    private Mesh cased(final Vec3 at, final Vec3 way) {
        final double wide = round + flange.u();
        return new Lathed(at, way, List.of(new Spot(0, shaft), new Spot(0, wide), new Spot(flange.v(), wide),
                new Spot(flange.v(), round), new Spot(length, round), new Spot(length, shaft),
                new Spot(length - wall.u(), shaft), new Spot(length - wall.u(), round - wall.u()),
                new Spot(wall.u(), round - wall.u()), new Spot(wall.u(), shaft)), sides).mesh();
    }
}
