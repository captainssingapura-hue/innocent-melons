package melons.innocent.powertrain.belts;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.AccessoryParts;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * How what is on the engine's front is made: in the belt's own frame, and carried to where the engine is.
 *
 * @param ahead  what carries it there
 * @param layout where the belt runs
 */
public record OnTheFront(Carrying ahead, BeltLayout layout) {

    /** Which way ahead is, in the belt's frame. */
    public static final Vec3 AHEAD = new Vec3(0, 0, 1);
    /** A driven pulley's shaft: how far round it is, how far through the nut that holds the pulley on, and the nut. */
    public static final double BORE = 0.8;
    private static final double THROUGH = 1.9;
    private static final double NUT = 1.45;
    private static final double NUT_HIGH = 0.9;
    private static final double GAP = 0.02;

    /** A part of {@code material}, bare or painted, its points and its form in the belt's frame. */
    public Part part(final String name, final Material material, final boolean bare, final Map<String, Vec3> points,
              final Mesh form) {
        return ahead.carried(new Making(new Made(material, bare)).root(name, Group.ENGINE, points, form));
    }

    /** Points by name, two and two. */
    public Map<String, Vec3> named(final Object... pairs) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        for (int k = 0; k < pairs.length; k += 2) {
            named.put((String) pairs[k], (Vec3) pairs[k + 1]);
        }
        return named;
    }

    /** The place at {@code spot}, {@code along} ahead. */
    public Vec3 at(final Spot spot, final double along) {
        return new Vec3(spot.u(), spot.v(), along);
    }

    /** The belt, a point on it at the middle of each of {@code pulleys}. */
    public Part belt(final String name, final BeltLayout.What... pulleys) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        for (final BeltLayout.What what : pulleys) {
            named.put(what.name(), at(layout.of(what).at(), layout.ahead()));
        }
        return part(name, Material.RUBBER, true, named, new RibbedBelt(layout.line(), layout.wide(), BeltLayout.THICK)
                .mesh(layout.ahead())).as(new AccessoryParts.AccessoryBelt());
    }

    /** The pulley for {@code turned}, bored {@code bore}. */
    public Mesh pulley(final BeltLayout.Turned turned, final double bore) {
        return new Pulley(turned.round(), layout.rim(), bore, !turned.backed())
                .mesh(at(turned.at(), layout.ahead()), AHEAD);
    }

    /**
     * The pulley {@code turned} is, with the shaft it is held on by a nut: that goes into what it drives {@code from}
     * ahead. Both turn, and what they are in does not.
     */
    public Part driving(final String name, final BeltLayout.Turned turned, final double from) {
        final double face = layout.ahead() + layout.rim() / 2;
        final Shapes shapes = new Shapes(32);
        return part(name, Material.STEEL, true, named("shaft", at(turned.at(), from), "belt",
                at(turned.at(), layout.ahead())), shapes.joined(List.of(
                shapes.drum(at(turned.at(), from + GAP), at(turned.at(), layout.ahead() + THROUGH + NUT_HIGH), BORE),
                new Shapes(6).drum(at(turned.at(), face), at(turned.at(), face + NUT_HIGH), NUT),
                pulley(turned, BORE)))).as(new AccessoryParts.AccessoryPulley());
    }
}
