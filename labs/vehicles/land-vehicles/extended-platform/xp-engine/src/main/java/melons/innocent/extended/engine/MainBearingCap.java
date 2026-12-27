package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What holds a crank up in its block at a main bearing: a cap cut out in a half round over its middle, let in between
 * two sides of the block and bolted up to it by two bolts, their heads under its two ears; between them it goes deeper.
 *
 * @param bore  how far round the hole it and its block make is
 * @param half  how far it reaches either side
 * @param wide  how wide it is, along the crank
 * @param ears  how far under the crank its ears go
 * @param deep  how far its middle does
 * @param slope how much narrower its middle is at its foot, either side
 * @param heads its bolts' heads
 * @param made  what it is made of
 */
public record MainBearingCap(double bore, double half, double wide, double ears, double deep, double slope,
                             Heads heads, Made made) {

    /**
     * Its bolts' heads.
     *
     * @param round how far round each is
     * @param high  how high
     * @param clear how far its middle keeps from them
     */
    public record Heads(double round, double high, double clear) {
    }

    public MainBearingCap {
        if (half <= bore + 2 * heads.round() || ears <= bore / 2 || deep < ears) {
            throw new IllegalArgumentException("a cap with room for a bolt either side of its bearing");
        }
    }

    /** How far either side its bolts are. */
    public double bolts() {
        return (half + bore) / 2;
    }

    /** It, called {@code name}, under a crank that lies ahead, at {@code at}. */
    public Part part(final String name, final Vec3 at) {
        final double in = bolts() - heads.round() - heads.clear();
        final List<Spot> outline = new ArrayList<>(List.of(new Spot(half, 0)));
        outline.addAll(new HalfRound(bore).under().reversed());
        outline.addAll(List.of(new Spot(-half, 0), new Spot(-half, -ears), new Spot(-in, -ears),
                new Spot(-in + slope, -deep), new Spot(in - slope, -deep), new Spot(in, -ears), new Spot(half, -ears)));
        final List<Mesh> forms = new ArrayList<>(List.of(new Plate(outline, List.of(), at, new Vec3(1, 0, 0),
                new Vec3(0, 1, 0), wide).mesh()));
        for (final int side : List.of(1, -1)) {
            forms.add(new Shapes(6).drum(at.plus(new Vec3(side * bolts(), -ears - heads.high(), 0)),
                    at.plus(new Vec3(side * bolts(), -ears, 0)), heads.round()));
        }
        return new Part(name, Group.ENGINE, false, List.of(new Point("bearing", at)), new Shapes(6).joined(forms),
                made).as(new EngineParts.MainBearingCap());
    }
}
