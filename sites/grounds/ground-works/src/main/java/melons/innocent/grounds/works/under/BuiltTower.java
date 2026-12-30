package melons.innocent.grounds.works.under;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Digs;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.grounds.core.growing.Part;
import melons.innocent.towers.core.Glue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * A spiral tower as it stands, from its surfaces and what is stated of it. A beam goes under each of its floors
 * wherever that passes a column's way, to the columns on either side of it; or only to the floor's edge, where no
 * column goes up so far, since a road comes in or goes out there.
 *
 * @param tower  it
 * @param floors its surfaces, in its own frame
 * @param begins where that frame begins
 */
record BuiltTower(SpiralTower tower, List<Strip> floors, Spot begins) implements Standing {

    private static final double METRE = 100;

    /** Where a floor passes a way from the middle: its edge toward the middle, and the one away from it. */
    record Passed(Spot inner, Spot outer) {
    }

    private Built deck(final Strip floor) {
        final Bridge.Girder girder = new Bridge.Girder(tower.floor().wide(), tower.floor().deep());
        return new Built(new Bridge(tower.name(), tower.supports(), tower.floor().slab(), girder, List.of(),
                new Sides.Side(1, 1)), floor);
    }

    /** So far from the middle, and so high over the sea, in that frame. */
    private Spot at(final double way, final double round, final double up) {
        final double turned = Math.toRadians(way);
        return new Spot(tower.middle().x() * METRE + Math.sin(turned) * round, up, tower.middle().z() * METRE + Math
                .cos(turned) * round).minus(begins);
    }

    private double round(final Spot spot) {
        final Spot there = spot.plus(begins);
        return Math.hypot(there.across() - tower.middle().x() * METRE, there.along() - tower.middle().z() * METRE);
    }

    /** How far past a way a floor's middle is at one of its places, in degrees, from half a turn back to half on. */
    private double past(final Strip floor, final int place, final double way) {
        final Spot there = floor.left().get(place).plus(floor.right().get(place)).times(0.5).plus(begins);
        final double turned = Math.toDegrees(Math.atan2(there.across() - tower.middle().x() * METRE, there.along()
                - tower.middle().z() * METRE));
        return Math.IEEEremainder(turned - way, 360);
    }

    /** Each time a floor passes a way between the first of the rings and the last. */
    List<Passed> passed(final Strip floor, final double way) {
        final List<Passed> passed = new ArrayList<>();
        for (int k = 0; k + 1 < floor.left().size(); k++) {
            final double one = past(floor, k, way);
            final double next = past(floor, k + 1, way);
            if (one > 0 != next > 0 && Math.abs(one - next) < 90) {
                final double share = one / (one - next);
                final Spot left = floor.left().get(k).plus(floor.left().get(k + 1).minus(floor.left().get(k)).times(
                        share));
                final Spot right = floor.right().get(k).plus(floor.right().get(k + 1).minus(floor.right().get(k)).times(
                        share));
                final double middle = (round(left) + round(right)) / 2;
                if (middle > tower.rings().getFirst() * METRE && middle < tower.rings().getLast() * METRE) {
                    passed.add(round(left) < round(right) ? new Passed(left, right) : new Passed(right, left));
                }
            }
        }
        return passed;
    }

    /** A column: upright, its sides away from the middle and round it. */
    Cast column(final SpiralTower.Column column) {
        final double round = tower.rings().get(column.ring()) * METRE;
        final double up = column.top() * METRE;
        final Spot out = at(column.way(), 1, 0).minus(at(column.way(), 0, 0)).times(tower.column().one() * METRE / 2);
        final Spot on = new Spot(out.along(), 0, -out.across()).unit().times(tower.column().other() * METRE / 2);
        final Spot middle = at(column.way(), round, up);
        return new Cast(new Flat(List.of(middle.minus(out).minus(on), middle.plus(out).minus(on), middle.plus(out).plus(
                on), middle.minus(out).plus(on))), (column.top() - column.foot()) * METRE);
    }

    /** The column in a ring that goes up as far as a height there; none, where there is none. */
    private Optional<SpiralTower.Column> column(final int ring, final double way, final double up) {
        return tower.columns().stream().filter(one -> one.ring() == ring && one.way() == way && one.top() * METRE >= up)
                .findFirst();
    }

    /** The beam under a floor where that passes a way, set into the floor's girder as anything built is. */
    Cast beam(final double way, final Passed floor) {
        final double inner = round(floor.inner());
        final double outer = round(floor.outer());
        int ring = 0;
        while (tower.rings().get(ring + 1) * METRE < (inner + outer) / 2) {
            ring++;
        }
        final double under = tower.floor().all() * METRE - new Glue().thick() - begins.up();
        final double foot = tower.beam().other() * METRE;
        final double from = column(ring, way, floor.inner().up() - under - foot).isPresent() ? tower.rings().get(ring)
                * METRE : inner;
        final double to = column(ring + 1, way, floor.outer().up() - under - foot).isPresent() ? tower.rings().get(ring
                + 1) * METRE : outer;
        final double rise = (floor.outer().up() - floor.inner().up()) / (outer - inner);
        final Spot one = at(way, from, floor.inner().up() - under + rise * (from - inner));
        final Spot other = at(way, to, floor.inner().up() - under + rise * (to - inner));
        final Spot along = other.minus(one);
        final Spot on = new Spot(along.along(), 0, -along.across()).unit().times(tower.beam().one() * METRE / 2);
        return new Cast(new Flat(List.of(one.minus(on), other.minus(on), other.plus(on), one.plus(on))), foot);
    }

    /** All that stands in one way from the middle: its columns, and the beams between them. */
    private List<Cast> frame(final double way) {
        final List<Cast> frame = new ArrayList<>();
        tower.columns().stream().filter(one -> one.way() == way).forEach(one -> frame.add(column(one)));
        floors.forEach(floor -> passed(floor, way).forEach(one -> frame.add(beam(way, one))));
        return frame;
    }

    @Override
    public Mass solid() {
        final List<Umbrella.Fitted> lengths = new ArrayList<>();
        floors.forEach(floor -> lengths.addAll(deck(floor).solid().lengths()));
        for (final double way : tower.ways()) {
            // a length of its own, turned as it is
            final Spot from = at(way, tower.rings().getFirst() * METRE, 0);
            final Spot to = at(way, tower.rings().getLast() * METRE, 0);
            final Spot aside = new Spot(1, 0, 0);
            final Strip along = new Strip(List.of(from, to), List.of(from.plus(aside), to.plus(aside)));
            lengths.addAll(new Mass(along, List.of(frame(way))).lengths());
        }
        return new Mass(lengths);
    }

    @Override
    public Faces faces() {
        final List<Sheet> sheets = new ArrayList<>();
        floors.forEach(floor -> sheets.addAll(deck(floor).faces().sheets()));
        final List<Patch> patches = new ArrayList<>();
        tower.ways().forEach(way -> frame(way).forEach(one -> patches.addAll(new Sheets().round(one))));
        sheets.add(new Sheet(patches, new Cover(new Materials.Concrete())));
        return new Faces(List.of(), sheets);
    }

    /** Nothing: it stands on the land as that is. */
    @Override
    public Digs dug() {
        return new Digs(List.of());
    }

    /** Where its columns stand, and all that its floors are over: of floors over each other what the lowest is over. */
    @Override
    public Claim takes() {
        final double under = (tower.floor().all() + tower.beam().other()) * METRE;
        return new Claim().and(Part.Is.RAISED, tower.columns().stream().map(one -> column(one).top()).toList()).and(
                Part.Is.SPANNED, floors.stream().flatMap(floor -> floor.raised(-under).flats().stream()).sorted(
                        Comparator.comparingDouble(flat -> flat.round().least().up())).toList());
    }
}
