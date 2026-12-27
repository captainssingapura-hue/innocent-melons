package melons.innocent.glm.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * How a pushrod V's block is cast ({@link UprightCase} but for its middle): its banks' decks reaching in over the
 * valley past the lifters, so its valley's walls stand inside them and its floor closes over the camshaft, dry above;
 * under it a tunnel along the block for the camshaft, borne in every bulkhead; a bore for each lifter, in line with its
 * bank, over its lobe; and a hole through the deck for each pushrod.
 *
 * @param figures the engine's figures
 * @param pushrod what else a pushrod engine's are
 * @param block   how the block is cast
 */
record PushrodCase(EngineFigures figures, PushrodFigures pushrod, BlockForm block) implements Casing {
    /** How far the valley's walls stand past the lifters' line, and its floor over the camshaft's journals. */
    private static final double PAST = 1.65;
    private static final double OVER = 0.8;
    /** How far the webs between its cylinders stand clear of their liners. */
    private static final double WEB = 0.1;
    /** How much bigger round than what runs in them its bearings are and its lifters' bores; how thick those are. */
    private static final double CLEAR = 0.04;
    private static final double BORED = 0.05;
    private static final double THICK = 0.3;
    /** How far round a pushrod's hole is; how far down from a lifter's cup its bore reaches, and stops short of it. */
    static final double PASSAGE = 0.8;
    private static final double FROM = 4.0;
    private static final double SHORT = 0.6;

    @Override
    public List<Spot> section() {
        final UprightCase upright = new UprightCase(figures, block);
        final double s = upright.skirt();
        final List<Spot> right = new ArrayList<>();
        final List<Spot> left = new ArrayList<>();
        for (final int b : List.of(0, 1)) {
            final Vec3 up = block.up(b);
            final Vec3 deck = up.times(figures.deck());
            final Vec3 inner = deck.minus(block.out(b).times(head().lifters() + PAST));
            final double meet = inner.y() - inner.x() / up.x() * up.y();
            final double floor = Math.max(meet + 1.5, pushrod.camshaft() + pushrod.journals().camshaft() + OVER);
            final List<Spot> side = figures.lean(b) > 0 ? right : left;
            side.addAll(upright.flank(b, s));
            side.add(spot(deck.plus(block.out(b).times(block.half()))));
            side.add(spot(inner));
            side.add(spot(inner.minus(up.times((inner.y() - floor) / up.y()))));
        }
        final List<Spot> all = new ArrayList<>(List.of(new Spot(-s, -UprightCase.SKIRT),
                new Spot(s, -UprightCase.SKIRT)));
        all.addAll(right);
        all.addAll(left.reversed());
        return all;
    }

    /** Between cylinders, a web under them both sides and up between them round the camshaft, clear of their bores. */
    @Override
    public List<Spot> between(final List<Spot> section) {
        final double s = new UprightCase(figures, block).skirt();
        final double foot = figures.deck() - block.deep() - WEB;
        final double wall = figures.bore() / 2 + block.liner() + WEB;
        final double floor = pushrod.camshaft() + pushrod.journals().camshaft() + OVER;
        final List<Spot> right = new ArrayList<>();
        final List<Spot> left = new ArrayList<>();
        for (final int b : List.of(0, 1)) {
            final Vec3 up = block.up(b);
            final Vec3 under = up.times(foot).plus(block.out(b).times(block.half()));
            final Vec3 inner = up.times(foot).minus(block.out(b).times(wall));
            final double side = Math.signum(figures.lean(b));
            (side > 0 ? right : left).addAll(List.of(new Spot(side * s, under.y()), spot(under), spot(inner),
                    spot(inner.plus(up.times((floor - inner.y()) / up.y())))));
        }
        final List<Spot> all = new ArrayList<>(List.of(new Spot(-s, -UprightCase.SKIRT),
                new Spot(s, -UprightCase.SKIRT)));
        all.addAll(right);
        all.addAll(left.reversed());
        return all;
    }

    @Override
    public Vec3 mount(final int side) {
        return new UprightCase(figures, block).mount(side);
    }

    @Override
    public List<Hole> carried() {
        return List.of(new Hole(new Vec3(0, pushrod.camshaft(), 0), pushrod.journals().camshaft() + CLEAR));
    }

    @Override
    public List<Hole> passages(final int bank) {
        final List<Hole> holes = new ArrayList<>();
        for (int k = 0; k < figures.perBank(); k++) {
            for (final boolean inlet : List.of(true, false)) {
                final PushrodValve valve = new PushrodValve(head(), bank, k, inlet);
                holes.add(new Hole(valve.passing(0), PASSAGE));
            }
        }
        return holes;
    }

    /** The lifters' bores. */
    @Override
    public List<Mesh> bosses() {
        final List<Mesh> made = new ArrayList<>();
        final double bore = pushrod.lifter() + BORED;
        for (final PushrodValve valve : valves()) {
            final Vec3 up = block.up(valve.bank());
            final Vec3 cup = valve.at(valve.line().foot(0));
            made.add(new Sleeve(cup.minus(up.times((FROM + SHORT) / 2)), up, FROM - SHORT, bore + THICK, bore, 24)
                    .mesh());
        }
        return made;
    }

    /** What is held in it besides what every block holds: its camshaft at its front, and each lifter in its bore. */
    List<Point> points() {
        final List<Point> points = new ArrayList<>(List.of(new Point("camshaft, front",
                new Vec3(0, pushrod.camshaft(), 0))));
        valves().forEach(valve -> points.add(new Point(valve.called("lifter"), valve.at(valve.line().foot(0)))));
        return points;
    }

    private List<PushrodValve> valves() {
        final List<PushrodValve> all = new ArrayList<>();
        for (int b = 0; b < figures.banks(); b++) {
            for (int k = 0; k < figures.perBank(); k++) {
                all.add(new PushrodValve(head(), b, k, true));
                all.add(new PushrodValve(head(), b, k, false));
            }
        }
        return all;
    }

    private PushrodHead head() {
        return new PushrodHead(figures, pushrod);
    }

    private Spot spot(final Vec3 p) {
        return new Spot(p.x(), p.y());
    }
}
