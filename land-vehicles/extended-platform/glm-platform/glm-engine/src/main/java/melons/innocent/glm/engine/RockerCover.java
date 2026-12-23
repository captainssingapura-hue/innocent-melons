package melons.innocent.glm.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Point;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A pushrod engine's head's cover, cast in aluminium: bolted round its head's top, closing in its rockers, its springs
 * and its pushrods' tops; straight up a little, then leaning in over them each side to its flat top; on the first
 * bank's the oil's filler. Drawn so that the two reach as far apart as is published for the engine, 23.5 in across
 * their tops. Its points: where it sits on its head, and the middle of its top.
 *
 * @param head how the head is laid out
 * @param bank which bank's head it covers, from nought
 */
record RockerCover(PushrodHead head, int bank) {
    private static final Vec3 ALONG = new Vec3(0, 0, 1);
    private static final double THICK = 0.4;
    /** How high its top stands over the deck, and its sides before they lean; how far its top reaches each way. */
    static final double TOP = 14.6;
    private static final double STRAIGHT = 8.8;
    static final double OUTER = -2.6;
    private static final double INNER = 9.6;

    /** It. */
    Part part() {
        final List<Mesh> made = new ArrayList<>();
        final List<Spot> section = section();
        final double front = head.front(bank);
        final double length = head.rear(bank) - front;
        for (int i = 0; i + 1 < section.size(); i++) {
            final Vec3 from = at(section.get(i), front);
            final Vec3 way = at(section.get(i + 1), front).minus(from);
            made.add(new Plate(List.of(new Spot(0, 0), new Spot(way.length(), 0), new Spot(way.length(), length),
                    new Spot(0, length)), List.of(), from, way, ALONG, THICK).mesh());
        }
        for (final double z : List.of(front + THICK / 2, front + length - THICK / 2)) {
            made.add(new Plate(section, List.of(), at(new Spot(0, 0), z), head.way(bank, new Vec3(1, 0, 0)),
                    head.way(bank, new Vec3(0, 1, 0)), THICK).mesh());
        }
        if (bank == 0) {
            final Vec3 cap = at(new Spot(INNER - 3.2, TOP), front + 4);
            made.add(new Shapes(20).drum(cap, cap.plus(head.way(bank, new Vec3(0, 1.6, 0))), 2.4));
        }
        return new Part(head.figures().name() + " rocker cover, bank " + (bank + 1), Group.COVERS, false,
                List.of(new Point("head", at(new Spot(0, PushrodHead.HIGH), middle())), new Point("top", top())),
                new Shapes(20).joined(made), new Made(Material.ALUMINIUM, true)).as(new EngineParts.HeadCover());
    }

    /** The middle of its top. */
    Vec3 top() {
        return at(new Spot(0, TOP), middle());
    }

    /** Its section, across and up in its bank's frame, from its foot toward the V over to its outer one. */
    List<Spot> section() {
        return List.of(new Spot(head.side(true), PushrodHead.HIGH), new Spot(head.side(true), STRAIGHT),
                new Spot(INNER, TOP), new Spot(OUTER, TOP), new Spot(-head.side(false), STRAIGHT),
                new Spot(-head.side(false), PushrodHead.HIGH));
    }

    private double middle() {
        return (head.front(bank) + head.rear(bank)) / 2;
    }

    private Vec3 at(final Spot p, final double z) {
        return head.at(bank, 0, new Vec3(p.u(), p.v(), z - head.figures().along(bank, 0)));
    }
}
