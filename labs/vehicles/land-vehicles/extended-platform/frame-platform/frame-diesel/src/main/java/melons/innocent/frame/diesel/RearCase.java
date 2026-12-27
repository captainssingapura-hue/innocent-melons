package melons.innocent.frame.diesel;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Trimmed;

import java.util.ArrayList;
import java.util.List;

/**
 * What closes a diesel's gears in behind it ({@link RearCasting}): its flywheel's housing, which is their case too,
 * and the cover over those that turn its camshafts.
 *
 * @param round what goes round its gears
 * @param cast  how they are cast
 */
record RearCase(GearRound round, RearCasting cast) {

    private static final int SIDES = 72;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);

    /**
     * The housing, called {@code name}. Its points: where it meets its plate, the middle of its flange, and its
     * starter's.
     */
    Part housing(final String name) {
        final RearCasting.Bell bell = cast.bell();
        final Outlines drawn = new Outlines(SIDES);
        final Spot middle = new Spot(0, 0);
        final double front = -round.layout().gears().plate().thick();
        final double flange = bell.to() + bell.flange().v();
        final double rear = cast.deep() - cast.rear();
        final List<Spot> outline = round.lower();
        final RearCasting.Seat seat = cast.seat();
        final List<Spot> behind = new ArrayList<>(outline);
        behind.addAll(drawn.circle(middle, bell.bore() + bell.wall()));
        behind.addAll(drawn.circle(seat.at(), seat.round()));
        final List<Spot> nose = drawn.circle(seat.at(), seat.hole());
        final double pocket = seat.pocket().v();
        final List<List<Spot>> bolted = new ArrayList<>(List.of(drawn.circle(middle, bell.bore())));
        for (int i = 0; i < bell.bolts().count(); i++) {
            final double turn = 2 * Math.PI * (i + 0.5) / bell.bolts().count();
            bolted.add(new Outlines(12).circle(new Spot(bell.bolts().out() * Math.cos(turn),
                    bell.bolts().out() * Math.sin(turn)), bell.bolts().radius()));
        }
        final Mesh form = new Shapes(SIDES).joined(List.of(
                across(round.parted(outline, cast.gap()), List.of(), cast.seam(), front),
                across(outline, List.of(round.inside(outline)), cast.deep(), cast.seam()),
                across(new Hull(behind).outline(), List.of(drawn.circle(middle, cast.hole()), nose), rear, cast.deep()),
                across(drawn.circle(seat.at(), seat.round()), List.of(nose), cast.deep(), seat.face()),
                across(pocketed(bell.wall()), List.of(pocketed(0)), pocket, rear),
                across(pocketed(bell.wall()), List.of(drawn.circle(middle, bell.bore())), pocket - bell.wall(), pocket),
                across(drawn.circle(middle, bell.bore() + bell.wall()), List.of(drawn.circle(middle, bell.bore())),
                        flange, pocket - bell.wall()),
                across(drawn.circle(middle, bell.flange().u()), bolted, bell.to(), flange)));
        return new Part(name, Group.ENGINE, false, List.of(new Point("plate", new Vec3(0, 0, front)),
                new Point("gearbox", new Vec3(0, 0, bell.to())),
                new Point("starter", new Vec3(seat.at().u(), seat.at().v(), seat.face()))), form, cast.made())
                .as(new EngineParts.FlywheelHousing());
    }

    /** The bell and its starter's pocket in one outline, {@code out} past their insides. */
    private List<Spot> pocketed(final double out) {
        final List<Spot> all = new ArrayList<>(new Outlines(SIDES).circle(new Spot(0, 0), cast.bell().bore() + out));
        all.addAll(new Outlines(SIDES).circle(cast.seat().at(), cast.seat().pocket().u() + out));
        return new Hull(all).outline();
    }

    /** The cover, called {@code name}. Its points: where it meets the head, and where it stands on the housing. */
    Part cover(final String name) {
        final List<Spot> outline = round.upper();
        final double half = round.layout().plan().figures().casting().sides().half() - cast.back() / 2;
        final List<Mesh> forms = new ArrayList<>(List.of(
                across(round.parted(outline, cast.gap()), List.of(), cast.seam(), 0),
                across(outline, List.of(), cast.seam() - cast.back(), cast.seam())));
        for (final int side : List.of(1, -1)) {
            forms.add(across(new Trimmed(round.inside(outline), new Spot(side * half, 0), new Spot(0, -side)).left(),
                    List.of(), -cast.back(), 0));
        }
        return new Part(name, Group.COVERS, false, List.of(
                new Point("head", round.layout().plan().at(true, new Spot(0, 0), 0)),
                new Point("housing", new Vec3(0, round.parting(), cast.seam()))),
                new Shapes(SIDES).joined(forms), cast.made()).as(new EngineParts.TimingCoverForGears());
    }

    private Mesh across(final List<Spot> outline, final List<List<Spot>> holes, final double from, final double to) {
        return new Plate(outline, holes, new Vec3(0, 0, (from + to) / 2), ACROSS, UP, to - from).mesh();
    }
}
