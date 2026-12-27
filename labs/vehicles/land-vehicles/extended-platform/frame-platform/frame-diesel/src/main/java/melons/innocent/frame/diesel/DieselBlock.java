package melons.innocent.frame.diesel;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.engine.HalfRound;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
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
 * A diesel's block, cast in iron: its two sides ({@link BlockWalls}); its top, holed for its liners, its head's bolts
 * and its water; under that the floor its liners stand on, water between the two; a boss down from its top round every
 * head bolt; and at each main bearing a web across, from that floor down to the crank, cut out in a half round over it
 * and square under it for the bearing's cap. It is open under the crank, and at its ends under the water.
 *
 * <p>Its points: each main bearing; where each cap meets it; each liner's seat; the middle of its top; its crank at its
 * front face and at its rear; the middle of its open foot; and the pads its mounts are bolted to.
 *
 * @param figures what the engine is made to
 */
record DieselBlock(DieselFigures figures) {

    private static final int ROUND = 36;

    /** It. */
    Part part() {
        return new Part(figures.name() + " block", Group.ENGINE, false, points(), new Shapes(ROUND).joined(meshes()),
                figures.casting().made()).as(new EngineParts.InlineBlockForDiesel());
    }

    /** Where its head's bolts are, seen from over it: across, and ahead. */
    List<Spot> bolts() {
        final Casting.HeadBolts holes = figures.casting().bolts();
        final double out = figures.casting().sides().inner(figures.deck()) - holes.in();
        final List<Spot> all = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            for (int j = 0; j <= figures.cylinders().count(); j++) {
                all.add(new Spot(side * out, figures.main(j)));
            }
            for (int k = 0; k < figures.cylinders().count(); k++) {
                all.add(new Spot(side * out, figures.along(k) + holes.own()));
                all.add(new Spot(side * out, figures.along(k) - holes.own()));
            }
        }
        return all;
    }

    private List<Point> points() {
        final List<Point> points = new ArrayList<>();
        final double deck = figures.deck();
        for (int j = 0; j <= figures.cylinders().count(); j++) {
            points.add(new Point("main " + (j + 1), new Vec3(0, 0, figures.main(j))));
        }
        for (int k = 0; k < figures.cylinders().count(); k++) {
            points.add(new Point("seat " + (k + 1), new Vec3(0, deck - figures.liner().seat(), figures.along(k))));
        }
        points.add(new Point("top", new Vec3(0, deck, figures.length() / 2)));
        points.add(new Point("crank, front", new Vec3(0, 0, figures.length())));
        points.add(new Point("crank, rear", new Vec3(0, 0, 0)));
        points.add(new Point("sump", new Vec3(0, -figures.casting().sides().foot(), figures.length() / 2)));
        points.add(new Point("mount, right", new BlockWalls(figures).mount(1)));
        points.add(new Point("mount, left", new BlockWalls(figures).mount(-1)));
        return points;
    }

    private List<Mesh> meshes() {
        final List<Mesh> made = new ArrayList<>(new BlockWalls(figures).meshes());
        final double deck = figures.deck();
        final double thick = figures.casting().floors().deck();
        final double floor = deck - figures.liner().seat();
        made.add(level(deck - thick / 2, thick, deckHoles()));
        made.add(level(floor - figures.casting().floors().seat() / 2, figures.casting().floors().seat(),
                bores(figures.liner().low())));
        final Casting.HeadBolts holes = figures.casting().bolts();
        for (final Spot bolt : bolts()) {
            made.add(new Sleeve(new Vec3(bolt.u(), deck - thick - holes.deep() / 2, bolt.v()), new Vec3(0, 1, 0),
                    holes.deep(), holes.boss(), holes.hole(), 14).mesh());
        }
        final double wide = figures.casting().sides().inner(deck);
        final double end = figures.casting().floors().ends();
        for (final double z : List.of(end / 2, figures.length() - end / 2)) {
            made.add(across(List.of(new Spot(-wide, floor), new Spot(wide, floor), new Spot(wide, deck - thick),
                    new Spot(-wide, deck - thick)), z, end));
        }
        for (int j = 0; j <= figures.cylinders().count(); j++) {
            made.addAll(web(j));
        }
        return made;
    }

    /** What is across at main bearing {@code j}, its saddle wider; at an end carried out to the block's face. */
    private List<Mesh> web(final int j) {
        final double z = figures.main(j);
        final double saddle = (figures.bearings().cap().wide() - figures.casting().webs().thick()) / 2;
        final double off = (figures.casting().webs().thick() + saddle) / 2;
        final int out = j == 0 ? 1 : j == figures.cylinders().count() ? -1 : 0;
        if (out != 0) {
            final double thick = figures.casting().end() + figures.casting().webs().thick() / 2;
            final double face = out > 0 ? figures.length() : 0;
            return List.of(across(webbed(), face - out * thick / 2, thick), across(saddle(), z - out * off, saddle));
        }
        return List.of(across(webbed(), z, figures.casting().webs().thick()), across(saddle(), z + off, saddle),
                across(saddle(), z - off, saddle));
    }

    private List<Spot> webbed() {
        final Casting.Sides walls = figures.casting().sides();
        final double ears = -figures.casting().webs().ears();
        final double cap = figures.bearings().cap().half();
        final double top = figures.deck() - figures.liner().seat() - figures.casting().floors().seat();
        final List<Spot> right = List.of(new Spot(cap, 0), new Spot(cap, ears), new Spot(walls.inner(ears), ears),
                new Spot(walls.inner(walls.shoulder()), walls.shoulder()), new Spot(walls.inner(top), walls.neck()),
                new Spot(walls.inner(top), top));
        final List<Spot> all = new ArrayList<>(right);
        all.addAll(right.reversed().stream().map(s -> new Spot(-s.u(), s.v())).toList());
        all.addAll(new HalfRound(figures.bearings().cap().bore()).over().reversed());
        return all;
    }

    private List<Spot> saddle() {
        final List<Spot> all = new ArrayList<>(new HalfRound(figures.bearings().cap().half()).over());
        all.addAll(new HalfRound(figures.bearings().cap().bore()).over().reversed());
        return all;
    }

    private Mesh across(final List<Spot> section, final double z, final double thick) {
        return new Plate(section, List.of(), new Vec3(0, 0, z), new Vec3(1, 0, 0), new Vec3(0, 1, 0), thick).mesh();
    }

    /** A floor between its sides, as long as it is, {@code thick} about {@code up}. */
    private Mesh level(final double up, final double thick, final List<List<Spot>> holes) {
        final double wide = figures.casting().sides().inner(up);
        final double end = figures.length();
        return new Plate(List.of(new Spot(-wide, 0), new Spot(wide, 0), new Spot(wide, end), new Spot(-wide, end)),
                holes, new Vec3(0, up, 0), new Vec3(1, 0, 0), new Vec3(0, 0, 1), thick).mesh();
    }

    private List<List<Spot>> deckHoles() {
        final Casting casting = figures.casting();
        final List<List<Spot>> holes = new ArrayList<>(
                bores(figures.liner().high()));
        bolts().forEach(at -> holes.add(new Outlines(14).circle(at, casting.bolts().hole())));
        for (int j = 1; j < figures.cylinders().count(); j++) {
            for (final int side : List.of(1, -1)) {
                holes.add(new Outlines(12).circle(new Spot(side * casting.water().out(), figures.main(j)),
                        casting.water().hole()));
            }
        }
        return holes;
    }

    private List<List<Spot>> bores(final double radius) {
        final List<List<Spot>> all = new ArrayList<>();
        for (int k = 0; k < figures.cylinders().count(); k++) {
            all.add(new Outlines(ROUND).circle(new Spot(0, figures.along(k)), radius));
        }
        return all;
    }
}
