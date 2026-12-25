package melons.innocent.ropeways.station;

import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A station's faces, from its sizes alone. A concrete plinth down to whatever ground is lower; on it a platform in
 * three strips, a way each side and an island between the rope's two sides, with a channel 45 cm lower under where
 * the carriers pass and round behind the wheel, so nothing that hangs from the rope touches the floor; steel posts
 * along each side carrying a flat steel roof; side walls solid to the waist and glass above; a back wall with a wide
 * way in and steps down to the ground behind it; the front open, for the line; and over the wheel, hung from the
 * roof, the housing of the drive, or of the carriage that keeps the rope taut.
 *
 * @param hall the station's sizes
 */
public record HallFacesOf(Attribute hall) implements Derivation {

    private static final double CHANNEL = 45;
    private static final double POST = 30;
    private static final double WALL = 18;
    private static final double WAIST = 110;
    private static final double ROOF = 35;
    private static final double DOOR = 420;
    private static final double RISER = 16.5;
    private static final double TREAD = 30;

    @Override
    public String name() {
        return "the faces of a lift station";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(hall)));
    }

    private Panel box(final double x0, final double x1, final double y0, final double y1, final double z0,
                      final double z1, final Cover cover) {
        return new Panel(new Bounds(new Spot(Math.min(x0, x1), y0, Math.min(z0, z1)), new Spot(Math.max(x0, x1), y1,
                Math.max(z0, z1))), cover);
    }

    @Override
    public ValueObject computed(final Told told) {
        final Hall is = told.one(0, Hall.class);
        final Cover concrete = new Cover(new Materials.Concrete());
        final Cover steel = new Cover(new Materials.BrushedSteel());
        final Cover dark = new Cover(new Materials.Gunmetal());
        final Cover glass = new Cover(new Materials.Glass());
        final double half = is.half();
        final double back = -is.back();
        final double front = is.reach();
        final double top = is.platform();
        final double low = top - CHANNEL;
        // where the carriers' channel lies: either side of each rope, and round behind the wheel
        final double inner = is.gauge() / 2 - is.swept() - 20;
        final double outer = is.gauge() / 2 + is.swept() + 20;
        final List<Panel> all = new ArrayList<>();
        all.add(box(-half, half, -is.under() - 60, low, back, front, concrete));
        for (final int side : new int[] {-1, 1}) {
            all.add(box(side * outer, side * half, low, top, back, front, concrete));
        }
        all.add(box(-inner, inner, low, top, 0, front, concrete));
        all.add(box(-outer, outer, low, top, back, -outer, concrete));
        final double eaves = is.eaves();
        final int bays = Math.max(2, (int) Math.round((front - back) / 600));
        for (final int side : new int[] {-1, 1}) {
            final double wall = side * (half - WALL);
            for (int post = 0; post <= bays; post++) {
                final double z = back + (front - back - POST) * post / bays;
                all.add(box(side * (half - POST), side * half, top, eaves, z, z + POST, dark));
            }
            all.add(box(wall, side * half, top, top + WAIST, back, front, steel));
            all.add(box(wall + side * 6, side * half - side * 6, top + WAIST, eaves, back + POST, front - POST,
                    glass));
        }
        // the back wall, with a way in at its middle, and steps down behind it to the station's ground
        all.add(box(-half, -DOOR / 2, top, eaves, back, back + WALL, steel));
        all.add(box(DOOR / 2, half, top, eaves, back, back + WALL, steel));
        all.add(box(-DOOR / 2, DOOR / 2, top + 260, eaves, back, back + WALL, steel));
        final int steps = (int) Math.ceil(top / RISER);
        for (int step = 1; step <= steps; step++) {
            final double high = top - top * step / steps;
            all.add(box(-DOOR / 2, DOOR / 2, -is.under() - 60, high, back - step * TREAD, back - (step - 1) * TREAD,
                    concrete));
        }
        all.add(box(-half - 60, half + 60, eaves, eaves + ROOF, back - 60, front + 150, steel));
        // over the wheel, hung from the roof: the drive, or the carriage that keeps the rope taut
        final double housed = is.drives() ? 170 : 110;
        all.add(box(-housed, housed, is.rope() + 60, eaves, -housed, housed * (is.drives() ? 1.6 : 1), dark));
        return new Faces(all, List.of());
    }
}
