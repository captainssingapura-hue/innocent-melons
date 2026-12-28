package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.EngineParts;
import melons.innocent.powertrain.parts.FoldedCover;

import java.util.List;
import java.util.Optional;

/**
 * A pushrod engine's head's cover, cast in aluminium: bolted round its head's top, closing in its rockers, its springs
 * and its pushrods' tops; straight up a little, then leaning in over them each side to its flat top; on the first
 * bank's the oil's filler. Drawn so that the two reach as far apart as is published for the engine, 23.5 in across
 * their tops. Its points: where it sits on its head, and the middle of its top.
 *
 * @param head how the head is laid out
 * @param bank which bank's head it covers, from nought
 */
record RockerCover(PushrodHead head, int bank) implements FoldedCover.Laid {
    private static final double THICK = 0.4;
    /** How high its top stands over the deck, and its sides before they lean; how far its top reaches each way. */
    static final double TOP = 14.6;
    private static final double STRAIGHT = 8.8;
    static final double OUTER = -2.6;
    private static final double INNER = 9.6;

    /** It. */
    Part part() {
        final double front = head.front(bank);
        final Optional<FoldedCover.Filler> filler = bank == 0
                ? Optional.of(new FoldedCover.Filler(new Spot(INNER - 3.2, TOP), front + 4, 2.4, 1.6))
                : Optional.empty();
        return new Part(head.figures().name() + " rocker cover, bank " + (bank + 1), Group.COVERS, false,
                List.of(new Point("head", at(new Spot(0, PushrodHead.HIGH), middle())), new Point("top", top())),
                new FoldedCover(section(), section(), front, head.rear(bank) - front, THICK, filler).mesh(this, 20),
                new Made(Material.ALUMINIUM, true)).as(new EngineParts.HeadCover());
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

    @Override
    public Vec3 at(final Spot p, final double z) {
        return head.at(bank, 0, new Vec3(p.u(), p.v(), z - head.figures().along(bank, 0)));
    }

    @Override
    public Vec3 way(final Spot p) {
        return head.way(bank, new Vec3(p.u(), p.v(), 0));
    }
}
