package melons.innocent.extended.gearbox;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A dry clutch with one disc: that, on the gearbox's shaft, gripped between the flywheel and a plate, springs in it to
 * take up the jerks; and what is bolted to the flywheel round it, the plate and the spring that presses it in it. The
 * spring is drawn flat, as it nearly is with the disc gripped.
 *
 * @param size  how big it is
 * @param face  how far behind where the gearbox is bolted to its engine the flywheel's face is; ahead, less than
 *              nought
 * @param round how many flat sides it is round in
 */
public record DryClutch(ClutchFigures size, double face, int round) {

    private static final Spot MIDDLE = new Spot(0, 0);
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    /** How wide a slit between two fingers is, and how wide the hole it ends in. */
    private static final double SLIT = 0.12;

    /** The disc: what is gripped, the web that is riveted to, its hub, and the springs between two plates on that. */
    public Mesh disc() {
        final Spot drum = size.drum();
        final double from = size.sprung().u();
        final double to = size.sprung().v();
        final double sheet = drum.v();
        final double in = size.hub().u();
        final double web = size.spring().u() + size.spring().v() + 0.2;
        final List<Mesh> all = new ArrayList<>(List.of(
                ring(0, size.thick(), size.facing().u(), size.facing().v()),
                ring(0.3 * size.thick(), 0.7 * size.thick(), size.facing().v(), web),
                ring(size.along().u(), size.along().v(), in, size.hub().v()),
                ring(from, from + sheet, drum.u(), in), ring(to - sheet, to, drum.u(), in)));
        for (int i = 0; i < size.count(); i++) {
            final double turn = 2 * Math.PI * i / size.count();
            final Vec3 out = new Vec3(Math.cos(turn), Math.sin(turn), 0);
            final Vec3 on = new Vec3(-Math.sin(turn), Math.cos(turn), 0);
            final Vec3 at = out.times(size.spring().u()).plus(new Vec3(0, 0, -face - (from + to) / 2));
            final double half = 0.62 * Math.PI * size.spring().u() / size.count();
            all.add(new Shapes(16).drum(at.minus(on.times(half)), at.plus(on.times(half)), size.spring().v()));
        }
        return new Shapes(round).joined(all);
    }

    /** What presses it: the plate, its spring, and what holds that and is bolted to the flywheel. */
    public Mesh pressing() {
        final ClutchFigures.Cover cover = size.cover();
        final ClutchFigures.Press press = size.press();
        final double behind = size.thick() + press.thick();
        final double spring = behind + press.ridge().v();
        return new Shapes(round).joined(List.of(
                ring(size.thick(), behind, press.plate().u(), press.plate().v()),
                ring(behind, spring, press.ridge().u() + 0.4, press.ridge().u() - 0.4), fingers(spring), flange(),
                ring(cover.sheet(), cover.deep() - cover.sheet(), cover.drum(), cover.drum() - cover.sheet()),
                ring(cover.deep() - cover.sheet(), cover.deep(), cover.drum(), cover.mouth()),
                ring(size.fingers(), cover.deep() - cover.sheet(), cover.mouth() + 0.8, cover.mouth())));
    }

    private Mesh flange() {
        final ClutchFigures.Cover cover = size.cover();
        final List<List<Spot>> holes = new ArrayList<>(List.of(new Outlines(round).circle(MIDDLE,
                cover.flange().v())));
        for (int i = 0; i < 12; i++) {
            final double turn = 2 * Math.PI * i / 12;
            holes.add(new Outlines(10).circle(new Spot(cover.bolts().u() * Math.cos(turn),
                    cover.bolts().u() * Math.sin(turn)), cover.bolts().v()));
        }
        return across(new Outlines(round).circle(MIDDLE, cover.flange().u()), holes, 0, cover.sheet());
    }

    /** The spring, slit into fingers from its middle most of the way to its edge. */
    private Mesh fingers(final double from) {
        final ClutchFigures.Press press = size.press();
        final double out = press.reach().u();
        final double in = press.reach().v();
        final double end = out - 0.3 * (out - in);
        final List<Spot> inside = new ArrayList<>();
        for (int i = 0; i < press.slits(); i++) {
            final double each = 2 * Math.PI / press.slits();
            final double turn = each * i;
            inside.add(at(in, turn + SLIT / in));
            inside.add(at(in, turn + each / 2));
            inside.add(at(in, turn + each - SLIT / in));
            inside.add(at(end, turn + each - SLIT / end));
            inside.add(at(end, turn + each + SLIT / end));
        }
        return across(new Outlines(round).circle(MIDDLE, out), List.of(inside), from, from + press.sheet());
    }

    private Spot at(final double out, final double turn) {
        return new Spot(out * Math.cos(turn), out * Math.sin(turn));
    }

    private Mesh ring(final double from, final double to, final double out, final double in) {
        return new TurnedPart(face + from, List.of(new TurnedPart.Step(face + to, out, in)), round).form(MIDDLE);
    }

    private Mesh across(final List<Spot> outline, final List<List<Spot>> holes, final double from, final double to) {
        return new Plate(outline, holes, new Vec3(0, 0, -face - (from + to) / 2), ACROSS, UP, to - from).mesh();
    }
}
