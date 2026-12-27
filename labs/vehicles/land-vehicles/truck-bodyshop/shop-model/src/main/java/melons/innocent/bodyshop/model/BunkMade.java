package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.InsideParts;
import melons.innocent.bodyshop.spec.BunkLines;
import melons.innocent.bodyshop.spec.CabInside;
import melons.innocent.bodyshop.spec.Traced;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A sleeper's bed as pieces: three beams across on the rails under its windows, a sheet on those and a mattress on
 * that; a sheet with two openings under the front; and what keeps whoever sleeps there in ({@link BunkStraps}).
 *
 * @param inside the figures of the inside it is in
 * @param is     its own
 */
record BunkMade(CabInside inside, BunkLines is) {

    static final String MATTRESS = "mattress";
    private static final String BEAM = " bunk beam";
    private static final String PAN = "bunk pan";
    private static final String PANEL = "bunk front panel";
    private static final String RAIL = "sleeper waist rail";
    private static final List<String> WHICH = List.of("rear", "middle", "front");
    private static final double HAIR = 0.05;
    /** How far in from the bed's edges the mattress is, and how round that is there. */
    private static final double IN = 0.3;
    private static final double ROUND = 3;

    /** That in {@code inside}. */
    BunkMade(final CabInside inside) {
        this(inside, new BunkLines(inside.cell()));
    }

    List<Piece> pieces() {
        final double low = low();
        final double sheet = thick(new InsideParts.BunkPan());
        final List<Piece> all = new ArrayList<>();
        for (int k = 0; k < WHICH.size(); k++) {
            all.add(piece(WHICH.get(k) + BEAM, new InsideParts.BunkBeam(), Material.ALUMINIUM, beam(along(k))));
        }
        all.add(piece(PAN, new InsideParts.BunkPan(), Material.ALUMINIUM, new Blocks().box(-is.half(), is.half(),
                low + is.beam(), low + is.beam() + sheet, is.back(), is.front())));
        all.add(piece(PANEL, new InsideParts.BunkFront(), Material.ALUMINIUM, panel()));
        all.add(piece(MATTRESS, new InsideParts.Mattress(), Material.FOAM, mattress()));
        all.addAll(new BunkStraps(inside, is).pieces());
        return all;
    }

    List<Joint> joints() {
        final double top = low() + is.beam();
        final List<Joint> all = new ArrayList<>();
        for (int k = 0; k < WHICH.size(); k++) {
            all.add(new Joint(RAIL, WHICH.get(k) + BEAM, new Vec3(inside.cell().side().out(), is.low(), along(k)),
                    Joining.BOLTED));
            all.add(new Joint(WHICH.get(k) + BEAM, PAN, new Vec3(0, top, along(k))));
        }
        all.addAll(List.of(new Joint(SkinMade.FLOOR, PANEL, new Vec3(0, inside.floor(), is.front()), Joining.BOLTED),
                new Joint(PANEL, WHICH.getLast() + BEAM, new Vec3(0, low(), along(2)), Joining.BOLTED),
                new Joint(PAN, MATTRESS, new Vec3(0, top + thick(new InsideParts.BunkPan()), along(1)),
                        Joining.SEATED)));
        all.addAll(new BunkStraps(inside, is).joints());
        return all;
    }

    /** A box across, its middle {@code along}. */
    private Mesh beam(final double along) {
        final double half = is.beam() / 2;
        final double in = half - thick(new InsideParts.BunkBeam());
        return new Plate(square(half), List.of(square(in)), new Vec3(0, low() + half, along), new Vec3(0, 0, 1),
                new Vec3(0, 1, 0), 2 * is.half()).mesh();
    }

    private List<Spot> square(final double half) {
        return List.of(new Spot(-half, -half), new Spot(half, -half), new Spot(half, half), new Spot(-half, half));
    }

    /** From the floor up under the front beam, bent back at both. */
    private Mesh panel() {
        final double thick = thick(new InsideParts.BunkFront());
        final double floor = inside.floor();
        final double half = is.panel().half();
        final Traced right = is.panel().opening();
        final List<Spot> hole = new ArrayList<>();
        final List<Spot> other = new ArrayList<>();
        for (int k = 0; k < right.on().size(); k++) {
            hole.add(new Spot(right.on().get(k), floor + right.up().get(k)));
            other.add(new Spot(-right.on().get(k), floor + right.up().get(k)));
        }
        final Blocks blocks = new Blocks();
        final double back = is.front() - is.panel().flange();
        return blocks.joined(List.of(blocks.upright(List.of(new Spot(-half, floor), new Spot(half, floor),
                        new Spot(half, low()), new Spot(-half, low())), List.of(hole, other.reversed()),
                        is.front() - thick, is.front()),
                blocks.box(-half, half, floor, floor + thick, back, is.front() - thick),
                blocks.box(-half, half, low() - thick, low(), back, is.front() - thick)));
    }

    private Mesh mattress() {
        final double low = is.lain(thick(new InsideParts.BunkPan())) + HAIR;
        final Traced round = is.lying(IN, ROUND);
        final List<Spot> section = new ArrayList<>();
        for (int k = 0; k < round.on().size(); k++) {
            section.add(new Spot(round.on().get(k), round.up().get(k)));
        }
        return new Plate(section, List.of(), new Vec3(0, low, (is.back() + is.front()) / 2), new Vec3(0, 0, 1),
                new Vec3(0, 1, 0), 2 * (is.half() - IN)).mesh();
    }

    /** How far along the middle of beam {@code k} is, the rear one first. */
    private double along(final int k) {
        final double rear = is.back() + is.beam() / 2;
        final double front = is.front() - is.beam() / 2;
        return rear + (front - rear) * k / (WHICH.size() - 1);
    }

    /** How high the beams' undersides are. */
    private double low() {
        return is.low() + HAIR;
    }

    private double thick(final Leaf<?> part) {
        return inside.thick(part);
    }

    private Piece piece(final String name, final Leaf<?> kind, final Material of, final Mesh form) {
        return new Piece(name, Group.SEATS, kind, false, of, form);
    }
}
