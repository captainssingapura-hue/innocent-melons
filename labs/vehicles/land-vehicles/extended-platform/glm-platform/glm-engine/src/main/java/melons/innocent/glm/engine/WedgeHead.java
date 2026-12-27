package melons.innocent.glm.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A pushrod engine's cylinder head, cast in aluminium, laid out as {@link PushrodHead} says: its fire deck on the
 * block's deck, over each bore a wedge of a chamber ({@link Chamber}), and in it an inlet and an exhaust port, a guide
 * up each valve's stem and a tube for its plug out through its outer side; its side walls, opened where its ports come
 * out; its top deck, where the springs sit and the pushrods come up; and for each rocker a stand of two cheeks with the
 * pivot across them. Its points: the middle of its deck; of its top, where its cover is bolted; its first inlet port,
 * where the manifold is; each cylinder's chamber, exhaust port and plug; each valve's and each spring's seat; and each
 * rocker's pivot.
 *
 * @param head how it is laid out
 * @param bank which bank it is, from nought
 */
record WedgeHead(PushrodHead head, int bank) {
    private static final int ROUND = 20;
    private static final double GUIDE = 0.75;
    /** How thick its top deck is, and how far down a guide reaches from it. */
    private static final double THICK = 0.4;
    private static final double GUIDED = 3.4;
    /** How thick a rocker's stand's cheeks are, how wide, and how far apart, each side of its rocker. */
    private static final double CHEEK = 0.35;
    private static final double STAND = 0.75;
    private static final double BETWEEN = RockerParts.HUB_THICK / 2 + 0.05 + CHEEK / 2;

    /** It. */
    Part part() {
        final EngineFigures figures = head.figures();
        final List<Point> points = new ArrayList<>();
        points.add(new Point("deck", middle(0)));
        points.add(new Point("top", middle(PushrodHead.HIGH)));
        points.add(new Point("inlet port", head.at(bank, 0, head.out(bank, true))));
        for (int k = 0; k < figures.perBank(); k++) {
            final String at = (bank + 1) + "." + (k + 1);
            points.add(new Point("chamber " + at, head.at(bank, k, new Vec3(0, 0, 0))));
            points.add(new Point("exhaust port " + at, head.at(bank, k, head.out(bank, false))));
            for (final boolean inlet : List.of(true, false)) {
                final PushrodValve valve = new PushrodValve(head, bank, k, inlet);
                points.add(new Point(valve.called("valve"), valve.up(0)));
                points.add(new Point(valve.called("valve spring"), valve.up(new RockerParts(valve).foot())));
                points.add(new Point(valve.called("rocker"), valve.at(valve.line().pivot())));
            }
        }
        return new Part(figures.name() + " cylinder head, bank " + (bank + 1), Group.ENGINE, false, points, mesh(),
                new Made(Material.ALUMINIUM, true)).as(new EngineParts.WedgeHead());
    }

    /** The middle of its length {@code high} over its deck, on its bores' axes' plane; its deck's as the block's is. */
    private Vec3 middle(final double high) {
        final double z = high == 0 ? head.figures().length() / 2 : (head.front(bank) + head.rear(bank)) / 2;
        return head.at(bank, 0, new Vec3(0, high, z - head.figures().along(bank, 0)));
    }

    private Mesh mesh() {
        final List<Mesh> made = new ArrayList<>();
        final Outlines outlines = new Outlines(ROUND);
        final List<List<Spot>> bores = new ArrayList<>(passages(0));
        for (int k = 0; k < head.figures().perBank(); k++) {
            bores.add(outlines.circle(new Spot(0, head.figures().along(bank, k)), head.radius()));
        }
        made.add(level(HeadFigures.DECK / 2, HeadFigures.DECK, bores));
        made.add(level(PushrodHead.TOP, THICK, passages(PushrodHead.TOP)));
        made.add(side(true));
        made.add(side(false));
        made.add(end(head.front(bank) + HeadFigures.WALL / 2));
        made.add(end(head.rear(bank) - HeadFigures.WALL / 2));
        for (int k = 0; k < head.figures().perBank(); k++) {
            final int at = k;
            made.add(new Chamber(head).roofed(p -> head.at(bank, at, p)));
            made.add(new PlugWell(head, bank, k).tube());
            for (final boolean inlet : List.of(true, false)) {
                final PushrodValve valve = new PushrodValve(head, bank, k, inlet);
                made.addAll(guided(valve));
                made.add(port(valve));
                made.addAll(stand(valve));
            }
        }
        return new Shapes(ROUND).joined(made);
    }

    /** The pushrods' holes {@code high} over its deck. */
    private List<List<Spot>> passages(final double high) {
        final List<List<Spot>> holes = new ArrayList<>();
        for (int k = 0; k < head.figures().perBank(); k++) {
            for (final boolean inlet : List.of(true, false)) {
                final Vec3 at = new PushrodValve(head, bank, k, inlet).passing(high);
                final double across = at.dot(head.way(bank, new Vec3(1, 0, 0)));
                holes.add(new Outlines(ROUND).circle(new Spot(across, at.z()), PushrodCase.PASSAGE));
            }
        }
        return holes;
    }

    /** A deck across it, {@code high} up. */
    private Mesh level(final double high, final double thick, final List<List<Spot>> holes) {
        final double front = head.front(bank);
        final double rear = head.rear(bank);
        final List<Spot> outline = List.of(new Spot(-head.side(false), front), new Spot(head.side(true), front),
                new Spot(head.side(true), rear), new Spot(-head.side(false), rear));
        return new Plate(outline, holes, head.at(bank, 0, new Vec3(0, high, -head.figures().along(bank, 0))),
                head.way(bank, new Vec3(1, 0, 0)), new Vec3(0, 0, 1), thick).mesh();
    }

    /** Its side toward the V, or its outer one, opened where its ports come out, and on the outer side its plugs. */
    private Mesh side(final boolean inlet) {
        final Outlines outlines = new Outlines(ROUND);
        final List<List<Spot>> holes = new ArrayList<>();
        for (int k = 0; k < head.figures().perBank(); k++) {
            final Vec3 out = head.out(bank, inlet);
            holes.add(outlines.circle(new Spot(head.figures().along(bank, k) + out.z(), out.y()), head.port(inlet)));
            if (!inlet) {
                final Vec3 mouth = new PlugWell(head, bank, k).mouth();
                holes.add(outlines.circle(new Spot(head.figures().along(bank, k) + mouth.z(), mouth.y()),
                        PlugWell.MOUTH));
            }
        }
        final List<Spot> outline = List.of(new Spot(head.front(bank), 0), new Spot(head.rear(bank), 0),
                new Spot(head.rear(bank), PushrodHead.HIGH), new Spot(head.front(bank), PushrodHead.HIGH));
        final double u = (inlet ? 1 : -1) * head.side(inlet);
        return new Plate(outline, holes, head.at(bank, 0, new Vec3(u, 0, -head.figures().along(bank, 0))),
                new Vec3(0, 0, 1), head.way(bank, new Vec3(0, 1, 0)), HeadFigures.WALL).mesh();
    }

    private Mesh end(final double z) {
        final List<Spot> outline = List.of(new Spot(-head.side(false), 0), new Spot(head.side(true), 0),
                new Spot(head.side(true), PushrodHead.HIGH), new Spot(-head.side(false), PushrodHead.HIGH));
        return new Plate(outline, List.of(), head.at(bank, 0, new Vec3(0, 0, z - head.figures().along(bank, 0))),
                head.way(bank, new Vec3(1, 0, 0)), head.way(bank, new Vec3(0, 1, 0)), HeadFigures.WALL).mesh();
    }

    /** {@code valve}'s guide, and the pad its spring sits on. */
    private List<Mesh> guided(final PushrodValve valve) {
        final double pad = new RockerParts(valve).foot();
        final double bore = RockerParts.STEM + 0.04;
        return List.of(new Sleeve(valve.up(pad - GUIDED / 2), valve.way(), GUIDED, GUIDE, bore, ROUND).mesh(),
                new Sleeve(valve.up(pad - 0.15), valve.way(), 0.3, 1.6, bore, ROUND).mesh());
    }

    /** {@code valve}'s port, from its seat round out of its side. */
    private Mesh port(final PushrodValve valve) {
        final Vec3 seat = head.seat(bank, valve.inlet());
        final Vec3 bend = seat.plus(head.axis().times(1.9));
        final Vec3 out = head.out(bank, valve.inlet());
        final Vec3 elbow = new Vec3(out.x() * 0.5, out.y(), bend.z() + (out.z() - bend.z()) * 0.5);
        final Vec3 straight = new Vec3(out.x() * 0.8, out.y(), out.z());
        return new Shapes(ROUND).pipe(List.of(head.at(bank, valve.k(), seat), head.at(bank, valve.k(), bend),
                head.at(bank, valve.k(), elbow), head.at(bank, valve.k(), straight), head.at(bank, valve.k(), out)),
                head.port(valve.inlet()));
    }

    /** {@code valve}'s rocker's stand: a cheek each side from the top deck up, and the pivot across them. */
    private List<Mesh> stand(final PushrodValve valve) {
        final Spot pivot = valve.line().pivot();
        final List<Spot> cheek = List.of(new Spot(pivot.u() - STAND, PushrodHead.TOP),
                new Spot(pivot.u() + STAND, PushrodHead.TOP), new Spot(pivot.u() + STAND, pivot.v() + STAND),
                new Spot(pivot.u() - STAND, pivot.v() + STAND));
        final List<Mesh> made = new ArrayList<>();
        final Vec3 wide = new Vec3(0, 0, BETWEEN + CHEEK / 2);
        for (final int s : List.of(-1, 1)) {
            made.add(new Plate(cheek, List.of(), valve.at(new Spot(0, 0)).plus(new Vec3(0, 0, s * BETWEEN)),
                    head.way(bank, new Vec3(1, 0, 0)), head.way(bank, new Vec3(0, 1, 0)), CHEEK).mesh());
        }
        made.add(new Shapes(ROUND).drum(valve.at(pivot).minus(wide), valve.at(pivot).plus(wide),
                RockerParts.PIVOT));
        return made;
    }
}
