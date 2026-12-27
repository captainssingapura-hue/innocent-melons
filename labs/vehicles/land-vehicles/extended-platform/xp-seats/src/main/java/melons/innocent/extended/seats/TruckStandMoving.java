package melons.innocent.extended.seats;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.SeatParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sheet;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What moves under a truck's seat as it rides, as pieces, the right one's: two arms, a bellows of air, a damper, and a
 * pleated skirt round them.
 *
 * @param at how high and how far along everything is
 */
record TruckStandMoving(TruckStandLevels at) {

    static final String FRONT = "front seat arm";
    private static final String REAR = "rear seat arm";
    private static final String SPRING = "seat air spring";
    private static final String DAMPER = "seat damper";
    private static final String SKIRT = "seat skirt";
    private static final int ROUND = 24;
    /** The damper: how far off the middle; its ends along from the hips and up from the plates; how far round it is. */
    static final double BESIDE = 8;
    static final double HIND = -0.6;
    static final double FORE = 27.4;
    static final double EYE = 3.2;
    static final double BODY = 1.4;
    /** How far round what the arms turn on is, and how far up the rear one the tube between its bars. */
    static final double PIN = 0.9;
    private static final double TUBE = 0.7;
    /** How round the spring is on its way up, and between its ends, 0, and its middle, 1. */
    private static final List<Spot> BELLOWS = List.of(new Spot(0, 0), new Spot(0.12, 0.7), new Spot(0.35, 1),
            new Spot(0.65, 1), new Spot(0.88, 0.7), new Spot(1, 0));
    /** The skirt: how far in from the plates' edges, how many folds, how deep. */
    private static final double IN = 1.6;
    private static final int FOLDS = 10;
    private static final double FOLD = 0.5;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);

    List<Piece> pieces() {
        return List.of(steel(FRONT, new SeatParts.SeatArm(), arm(is().arm().front(), 0)),
                steel(REAR, new SeatParts.SeatArm(), arm(is().arm().rear(), TUBE)),
                new Piece(SPRING, Group.SEATS, new SeatParts.SeatSpring(), true, Material.RUBBER, spring()),
                steel(DAMPER, new SeatParts.SeatDamper(), damper()),
                new Piece(SKIRT, Group.SEATS, new SeatParts.SeatSkirt(), true, Material.RUBBER, skirt()));
    }

    /** Where they are joined to what they stand on, called {@code base}, and to what they bear, {@code frame}. */
    List<Joint> joints(final String base, final String frame) {
        final TruckSeatStand.Arm arm = is().arm();
        final double off = arm.half() + thick(new SeatParts.SeatArm());
        final double spring = at.hips() + is().spring().ahead();
        return List.of(
                new Joint(base, FRONT, at.at(off, at.low(), at.hips() + arm.front()), Joining.HINGE),
                new Joint(base, REAR, at.at(off, at.low(), at.hips() + arm.rear()), Joining.HINGE),
                new Joint(FRONT, frame, at.at(arm.half(), at.high(), at.hips() + arm.front() - at.reach()),
                        Joining.HINGE),
                new Joint(base, SPRING, at.at(is().spring().end(), at.deck(), spring), Joining.BOLTED),
                new Joint(base, DAMPER, at.at(BESIDE + BODY, at.deck() + EYE, at.hips() + HIND), Joining.BUSHED),
                new Joint(base, SKIRT, at.at(is().plate().half() - IN, at.deck(), spring), Joining.BONDED));
    }

    /** One that turns {@code ahead} of the hips: its two bars, and a tube between them so far up. */
    private Mesh arm(final double ahead, final double tube) {
        final TruckSeatStand.Arm arm = is().arm();
        final double thick = thick(new SeatParts.SeatArm());
        final Vec3 foot = at.at(0, at.low(), at.hips() + ahead);
        final Vec3 way = at.at(0, at.high(), at.hips() + ahead - at.reach()).minus(foot);
        final List<Spot> bar = new Outlines(ROUND).slot(new Spot(way.length() / 2, 0), way.length() + arm.broad(),
                arm.broad());
        final Vec3 off = OUT.times(arm.half() + thick / 2);
        final Vec3 across = way.unit().cross(OUT);
        final Vec3 on = foot.plus(way.times(tube));
        return new Blocks().joined(List.of(new Plate(bar, List.of(), foot.plus(off), way, across, thick).mesh(),
                new Plate(bar, List.of(), foot.minus(off), way, across, thick).mesh(),
                new Shapes(ROUND).drum(on.minus(OUT.times(arm.half())), on.plus(OUT.times(arm.half())), PIN)));
    }

    /** Two ends, wider between. */
    private Mesh spring() {
        final TruckSeatStand.Spring spring = is().spring();
        final double wall = thick(new SeatParts.SeatSpring());
        final double high = at.under() - at.deck();
        final List<Spot> outline = new ArrayList<>(BELLOWS.stream().map(s -> new Spot(s.u() * high, spring.end()
                + s.v() * (spring.round() - spring.end()))).toList());
        outline.addAll(outline.reversed().stream().map(s -> new Spot(s.u(), s.v() - wall)).toList());
        return new Lathed(at.at(0, at.deck(), at.hips() + spring.ahead()), UP, outline, 2 * ROUND).mesh();
    }

    /** Its body from the foot up, its rod out of that, and a ring across at either end. */
    private Mesh damper() {
        final Vec3 foot = at.at(BESIDE, at.deck() + EYE, at.hips() + HIND);
        final Vec3 top = at.at(BESIDE, at.under() - EYE, at.carried() + FORE);
        final Vec3 half = OUT.times(BODY);
        final Vec3 between = foot.plus(top.minus(foot).times(0.55));
        final Shapes shapes = new Shapes(ROUND);
        return new Blocks().joined(List.of(shapes.drum(foot.minus(half), foot.plus(half), BODY),
                shapes.drum(top.minus(half), top.plus(half), BODY), shapes.drum(foot, between, BODY),
                shapes.drum(between, top, BODY / 2)));
    }

    /** Round just in from the plates' edges, in and out as it goes up, but upright where it is on either. */
    private Mesh skirt() {
        final TruckSeatStand.Sides plate = is().plate();
        final List<List<Vec3>> levels = new ArrayList<>();
        for (int k = 0; k <= FOLDS; k++) {
            final double share = (double) k / FOLDS;
            final double up = at.deck() + (at.under() - at.deck()) * share;
            final int fold = Math.clamp(k, 1, FOLDS - 1);
            final double by = -IN + (fold % 2 == 0 ? FOLD : -FOLD);
            final double along = at.hips() + (at.carried() - at.hips()) * share;
            final double half = plate.half() + by;
            final List<Spot> ring = new Outlines(ROUND).rounded(List.of(new Spot(-half, plate.back() - by),
                    new Spot(half, plate.back() - by), new Spot(half, plate.front() + by),
                    new Spot(-half, plate.front() + by)), 3);
            final List<Vec3> round = new ArrayList<>();
            for (int s = 0; s <= ring.size(); s++) {
                final Spot on = ring.get(s % ring.size());
                round.add(at.at(on.u(), up, along + on.v()));
            }
            levels.add(round);
        }
        return new Sheet(levels, thick(new SeatParts.SeatSkirt())).mesh();
    }

    private TruckSeatStand is() {
        return at.is();
    }

    private double thick(final Leaf<?> part) {
        return at.walls().of(part);
    }

    private Piece steel(final String name, final Leaf<?> kind, final Mesh form) {
        return new Piece(name, Group.SEATS, kind, true, Material.STEEL, form);
    }
}
