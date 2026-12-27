package melons.innocent.extended.cooling;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A fan that an engine turns: on a pulley at its front a clutch, ribbed to cool it, that lets the fan slip until the
 * water is hot; and the fan bolted on its front.
 *
 * @param ahead what carries it from the engine's frame to where the engine is
 * @param on    the line it turns about, in the engine's frame
 * @param size  how big it is
 */
public record EngineFan(Carrying ahead, Spot on, FanSize size) {

    public static final String CLUTCH = "fan clutch";
    public static final String FAN = "cooling fan";
    private static final double GAP = 0.03;
    private static final double THIN = 0.35;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    private Vec3 at(final double along) {
        return new Vec3(on.u(), on.v(), along);
    }

    /** The middle of its blades, where the engine is. */
    public Vec3 middle() {
        return ahead.at(at(size.middle()));
    }

    public Part clutch() {
        final FanSize.Clutch clutch = size.clutch();
        final Shapes shapes = new Shapes(48);
        final List<Mesh> made = new ArrayList<>(List.of(
                shapes.drum(at(clutch.from()), at(clutch.body()), clutch.neck()),
                shapes.drum(at(clutch.body()), at(clutch.face()), clutch.round())));
        final double pitch = (clutch.face() - clutch.body()) / clutch.ribbed();
        for (int k = 0; k < clutch.ribbed(); k++) {
            final double low = clutch.body() + (k + 0.25) * pitch;
            made.add(shapes.drum(at(low), at(low + pitch / 2), clutch.ribs()));
        }
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("pulley", at(clutch.on()));
        named.put("fan", at(clutch.face()));
        return part(CLUTCH, Material.ALUMINIUM, named, shapes.joined(made)).as(new ServiceParts.FanClutch());
    }

    public Part fan() {
        final Shapes shapes = new Shapes(48);
        final double face = size.clutch().face();
        final double back = size.clutch().body() + 0.6;
        final double deep = face + GAP - back;
        final double hub = size.hub();
        final double wall = size.wall();
        final List<Mesh> made = new ArrayList<>(List.of(new Sleeve(at(back + deep / 2), AHEAD, deep, hub, hub - wall,
                48).mesh(), new Plate(new Outlines(48).circle(new Spot(0, 0), hub), List.of(new Outlines(48)
                        .circle(new Spot(0, 0), 3)), at(face + GAP + wall / 2), ACROSS, UP, wall).mesh()));
        final double middle = (hub - wall / 2 + size.tip()) / 2;
        final double half = (size.tip() - hub + wall / 2) / 2;
        final double tipped = Math.toRadians(size.tipped());
        for (int k = 0; k < size.blades(); k++) {
            final double turn = 2 * Math.PI * k / size.blades();
            final Vec3 out = ACROSS.times(Math.cos(turn)).plus(UP.times(Math.sin(turn)));
            final Vec3 round = AHEAD.cross(out).times(Math.cos(tipped)).plus(AHEAD.times(Math.sin(tipped)));
            made.add(new Plate(List.of(new Spot(-half, -size.root()), new Spot(half, -size.end()),
                    new Spot(half, size.end()), new Spot(-half, size.root())), List.of(),
                    at(size.middle()).plus(out.times(middle)), out, round, THIN).mesh());
        }
        return part(FAN, Material.PLASTIC, Collections.singletonMap("clutch", at(face)), shapes.joined(made))
                .as(new ServiceParts.CoolingFan());
    }

    private Part part(final String name, final Material material, final Map<String, Vec3> points, final Mesh form) {
        return ahead.carried(new Making(new Made(material, true)).root(name, Group.ENGINE, points, form));
    }
}
