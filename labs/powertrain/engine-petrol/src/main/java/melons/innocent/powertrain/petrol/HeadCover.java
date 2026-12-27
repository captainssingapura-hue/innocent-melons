package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.EngineParts;
import melons.innocent.powertrain.parts.FoldedCover;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A bank's cylinder head cover, cast in aluminium: bolted round the head's top on its gasket, closing in its
 * camshafts, caps, buckets and springs and the oil thrown off them; its sides rising straight, then leaning in to its
 * top, clear of the cams' lobes at their highest and the caps' bolts; its ends closed; through its top a hole over
 * each spark plug's tube for its coil; on the first bank's, the oil's filler. Its points: where it sits on its head,
 * and the middle of its top, where its coils and the engine's trim cover sit.
 *
 * @param figures the engine's figures
 * @param bank    which bank's head it covers, from nought
 */
record HeadCover(EngineFigures figures, int bank) {

    private static final int ROUND = 20;
    /** How far its sides rise straight, how far they lean in, how far clear of the cams it stands; how thick. */
    private static final double STRAIGHT = 1.2;
    private static final double IN = 1.5;
    private static final double CLEAR = 0.8;
    private static final double THICK = 0.4;
    /** How far round a coil's hole is. */
    private static final double COIL = 1.6;

    /** It, called as its head is: on a twin, its cam cover. */
    Part part() {
        final HeadFigures head = new HeadFigures(figures);
        final String called = figures.twin() ? " cam cover" : " cylinder head cover";
        return new Part(figures.name() + called + (figures.banks() == 2 ? ", bank " + (bank + 1) : ""),
                Group.COVERS, false, List.of(new Point("head", head.top(bank)), new Point("top", middle())),
                mesh(head), new Made(Material.ALUMINIUM, true))
                .as(figures.twin() ? new EngineParts.CamCover() : new EngineParts.HeadCover());
    }

    /** How high its top stands over its bank's deck: clear of its cams' lobes at their highest and the caps' bolts. */
    double top() {
        final HeadFigures head = new HeadFigures(figures);
        final double lobes = head.journal() * 1.1 + new ValveTiming(figures).most();
        final double bolts = head.journal() + 0.8 + 0.6;
        return head.high() + Math.max(lobes, bolts) + CLEAR + THICK / 2;
    }

    /** The middle of its top, in the block's frame. */
    Vec3 middle() {
        final HeadFigures head = new HeadFigures(figures);
        return head.at(bank, 0, new Vec3(0, top(), (head.front(bank) + head.rear(bank)) / 2
                - figures.along(bank, 0)));
    }

    /** Its section, across and up in its bank's frame, from its inlet side's foot over to its exhaust side's. */
    List<Spot> section() {
        final HeadFigures head = new HeadFigures(figures);
        final double in = head.side(true);
        final double ex = -head.side(false);
        final double h = head.high();
        return List.of(new Spot(in, h), new Spot(in, h + STRAIGHT), new Spot(in - IN, top()),
                new Spot(ex + IN, top()), new Spot(ex, h + STRAIGHT), new Spot(ex, h));
    }

    private Mesh mesh(final HeadFigures head) {
        final double front = head.front(bank);
        final List<List<Spot>> holes = new ArrayList<>();
        for (int k = 0; k < figures.perBank(); k++) {
            holes.add(new Outlines(ROUND).circle(new Spot(section().get(2).u(), figures.along(bank, k) - front), COIL));
        }
        final Optional<FoldedCover.Filler> filler = bank == 0 ? Optional.of(new FoldedCover.Filler(
                new Spot(head.side(true) - IN - 3, top()), front + 4, 2.2, 1.4)) : Optional.empty();
        return new FoldedCover(section(), section(), front, head.rear(bank) - front, THICK, 2, holes, filler)
                .mesh(new OnBank(head, bank, figures), ROUND);
    }

    /** What is drawn across and up from its bank's deck. */
    private record OnBank(HeadFigures head, int bank, EngineFigures figures) implements FoldedCover.Laid {
        @Override
        public Vec3 at(final Spot spot, final double along) {
            return head.at(bank, 0, new Vec3(spot.u(), spot.v(), along - figures.along(bank, 0)));
        }

        @Override
        public Vec3 way(final Spot spot) {
            return head.way(bank, new Vec3(spot.u(), spot.v(), 0));
        }
    }
}
