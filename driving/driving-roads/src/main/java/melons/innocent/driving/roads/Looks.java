package melons.innocent.driving.roads;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;

import melons.innocent.road.spec.Lining;
import melons.innocent.road.spec.Padding;

import java.util.ArrayList;
import java.util.List;

/**
 * What each sheet of a tile is drawn in: asphalt, road paint, concrete, the steel of barriers, the grass of banks
 * or what else the land is covered with, the light of lamps, hedges in flower and signs' boards, green and blue; the
 * panels on tunnels' walls, a course to each; and the ground, after them all; each built once for every tile.
 */
final class Looks implements AutoCloseable {

    private static final Colour NONE = new Colour(0, 0, 0);
    private static final Colour GRASS = new Colour("#8fa66f");
    private static final Colour BANK = new Colour("#86a164");
    private static final Colour STEEL = new Colour("#a9b0b5");
    private static final Colour LAMP = new Colour("#fff4dc");
    /** Signs' boards: on fast roads, and on others. */
    private static final Colour GREEN = new Colour("#1d6b3e");
    private static final Colour BLUE = new Colour("#1f4c94");

    /** Which sheet the barriers are. */
    private static final int METAL = 3;

    private final List<Looked> looks = new ArrayList<>();

    /** With a look for each of {@code courses}, on land covered so. */
    Looks(final Card card, final Laid laid, final List<Lining.Course> courses, final Padding.Cover land) {
        final Shades shades = new Shades();
        try {
            final List<Surface> surfaces = new ArrayList<>(List.of(shades.of(new Materials.Asphalt()),
                    shades.of(new Materials.RoadPaint()), shades.of(new Materials.Concrete()),
                    plain(STEEL), land == Padding.Cover.PAVED ? shades.of(new Materials.Concrete()) : plain(BANK),
                    plain(LAMP).glowing(LAMP), new FlowersLook().surface(), plain(GREEN), plain(BLUE)));
            courses.forEach(course -> surfaces.add(new PanelLook(course).surface()));
            surfaces.add(land == Padding.Cover.PAVED ? shades.of(new Materials.Concrete()) : plain(GRASS));
            for (final Surface surface : surfaces) {
                looks.add(new Looked(card, new Look(laid, surface)));
            }
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    private Surface plain(final Colour colour) {
        return new Surface(colour, List.of(), NONE, 1);
    }

    Looked of(final int sheet) {
        return looks.get(sheet);
    }

    /** Whether a sheet is of thin things, as the rails of barriers are. */
    boolean fine(final int sheet) {
        return sheet == METAL;
    }

    /** The ground's. */
    Looked ground() {
        return looks.getLast();
    }

    @Override
    public void close() {
        looks.forEach(Looked::close);
        looks.clear();
    }
}
