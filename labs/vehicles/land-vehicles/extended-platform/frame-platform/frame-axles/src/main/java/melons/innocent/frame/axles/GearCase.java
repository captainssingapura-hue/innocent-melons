package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The case of a live axle's gears, cast hollow: a band round the crown wheel, flat where its cover is and open across
 * from that where the pinion comes in; a side to each hand with the shafts' hole through it; and the pinion's nose,
 * out from it toward the propeller shaft and tipped up as the pinion is. Said as its gears are ({@link Geared#at}): so
 * far toward the propeller shaft, so far to the pinion's side and so far to the right of their middle. All but its
 * walls is as big as its crown wheel asks.
 *
 * @param in     where its gears are
 * @param shapes what it is shaped with
 */
public record GearCase(Geared in, Shapes shapes) {

    /** How thick its walls are. */
    public static final double WALL = 1.2;
    /** How far out its cover's face is, inside, and how far up and down that reaches. */
    private static final double FLAT = 12.7;
    private static final double TALL = 9.9;
    /** Where round it the band leaves its round for the cover, in degrees, and how many flats it is round in. */
    private static final double CORNER = 112;
    private static final int STEPS = 14;
    /** How far off the wall the pinion comes in by is, and how far round the nose is, outside and in. */
    private static final double BACK = 12.9;
    private static final double NOSE = 7.8;
    private static final double SEAT = 5.2;
    /** Where the nose narrows, and how far round it is from there. */
    private static final double NECK = 21.2;
    private static final double NECK_ROUND = 5.1;
    private static final double NECK_IN = 3.6;
    /** How long the flange the propeller shaft is bolted to is, and what it stands off the nose. */
    static final double FLANGE = 2.1;
    private static final double OFF = 0.1;

    /** How far off the wall the pinion comes in by is. */
    public double back() {
        return BACK * in.big();
    }

    /** How far round its nose is inside, where the pinion's bearings are. */
    public double seat() {
        return SEAT * in.big();
    }

    /** Where its nose narrows. */
    double neck() {
        return NECK * in.big();
    }

    /** Where in it its pinion is held. */
    public Vec3 held() {
        return in.nose(back());
    }

    /** What the propeller shaft is bolted to, the axle standing. */
    public Flange flange() {
        final Vec3 end = in.nose(housing().nose());
        return new Flange(end, end.minus(in.nose(0)).unit());
    }

    /** Its forms. */
    public List<Mesh> forms() {
        final List<Mesh> made = new ArrayList<>(List.of(band()));
        made.addAll(open());
        made.addAll(cover());
        return made;
    }

    /** All but what goes round the crown wheel: the wall the pinion comes in by, its sides and its nose. */
    public List<Mesh> open() {
        return List.of(rear(), side(1), side(-1), sleeve(back() + 1, neck(), nose(), seat()),
                sleeve(neck() - 0.1, housing().nose() - FLANGE - OFF, NECK_ROUND * in.big(), NECK_IN * in.big()));
    }

    private Housing housing() {
        return in.housing();
    }

    public double nose() {
        return NOSE * in.big();
    }

    /** Round the crown wheel, from one side of the nose round by the cover to the other. */
    private Mesh band() {
        return drawn(outline(), List.of(), 0, 2 * (housing().side() - WALL) + 0.02);
    }

    /** That, drawn round its outside and back round its inside. */
    public List<Spot> outline() {
        final List<Spot> outline = new ArrayList<>(round(0));
        outline.addAll(round(WALL).reversed());
        return outline;
    }

    /** How far on from the middle its cover is bolted: behind it, less than nought. */
    public double face() {
        return -FLAT * in.big() - WALL;
    }

    /** Its outline, {@code within} from its outside, drawn round to the left. */
    public List<Spot> round(final double within) {
        final double reach = housing().round() - within;
        final double over = housing().pinion() + nose() - within;
        final double under = housing().pinion() - nose() + within;
        final double flat = FLAT * in.big() + WALL - within;
        final double tall = TALL * in.big() + 0.75 * (WALL - within);
        final List<Spot> spots = new ArrayList<>();
        spots.add(new Spot(back() + WALL, over));
        arc(spots, reach, Math.toDegrees(Math.asin(over / reach)), CORNER);
        spots.add(new Spot(-flat, tall));
        spots.add(new Spot(-flat, -tall));
        arc(spots, reach, 360 - CORNER, 360 + Math.toDegrees(Math.asin(under / reach)));
        return spots;
    }

    private void arc(final List<Spot> spots, final double reach, final double from, final double to) {
        for (int k = 0; k <= STEPS; k++) {
            final double turn = Math.toRadians(from + (to - from) * k / STEPS);
            spots.add(new Spot(reach * Math.cos(turn), reach * Math.sin(turn)));
        }
    }

    /** One of its sides, a hole through it for the shaft. */
    private Mesh side(final int side) {
        return drawn(round(0), List.of(circle(0, housing().tube() - housing().wall())),
                side * (housing().side() - WALL / 2), WALL);
    }

    /** The wall the pinion comes in by, a hole through it for that. */
    private Mesh rear() {
        final double wide = housing().side();
        return new Plate(List.of(new Spot(-wide, -nose()), new Spot(wide, -nose()), new Spot(wide, nose()),
                new Spot(-wide, nose())), List.of(circle(0, seat())), in.nose(back() + WALL / 2), new Vec3(1, 0, 0),
                in.at(0, 1, 0).minus(in.at(0, 0, 0)), WALL).mesh();
    }

    /** A rim bolted on across from the pinion, and a hollow dome on that. */
    private List<Mesh> cover() {
        final double big = in.big();
        final double face = face();
        return List.of(across(face + 0.05, face - 1.1, 12.2 * big, 9.4 * big),
                across(face - 1, face - 2.8, 10.2 * big, 9.5 * big),
                shapes.drum(in.at(face - 2.2, 0, 0), in.at(face - 2.8, 0, 0), 9.6 * big));
    }

    private Mesh across(final double from, final double to, final double outer, final double inner) {
        return new Sleeve(in.at((from + to) / 2, 0, 0), in.at(to, 0, 0).minus(in.at(from, 0, 0)),
                Math.abs(to - from), outer, inner, shapes.round()).mesh();
    }

    private Mesh sleeve(final double from, final double to, final double outer, final double inner) {
        return new Sleeve(in.nose((from + to) / 2), in.nose(to).minus(in.nose(from)), to - from, outer, inner,
                shapes.round()).mesh();
    }

    private List<Spot> circle(final double up, final double reach) {
        return new Outlines(shapes.round()).circle(new Spot(0, up), reach);
    }

    /** Drawn toward the propeller shaft and to the pinion's side, {@code right} of the middle. */
    public Mesh drawn(final List<Spot> outline, final List<List<Spot>> holes, final double right,
                       final double thick) {
        final Vec3 origin = in.at(0, 0, right);
        return new Plate(outline, holes, origin, in.at(1, 0, right).minus(origin),
                in.at(0, 1, right).minus(origin), thick).mesh();
    }
}
