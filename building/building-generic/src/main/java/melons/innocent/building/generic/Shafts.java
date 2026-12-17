package melons.innocent.building.generic;

import com.example.fxsuite.avatar.build.Material;
import com.example.fxsuite.avatar.build.Role;
import com.example.fxsuite.building.Structure.Part;
import com.example.fxsuite.existence.Elements;
import melons.innocent.lifts.spec.Bank;
import melons.innocent.lifts.spec.Deriving;
import melons.innocent.lifts.spec.Doorway;
import melons.innocent.lifts.spec.Landing;
import melons.innocent.lifts.spec.Shaft;
import melons.innocent.lifts.spec.Stated;
import melons.innocent.lifts.spec.Use;
import melons.innocent.lifts.spec.Well;

import java.util.ArrayList;
import java.util.List;

/**
 * The lift shafts of a plan raised so many storeys: a well for each, a landing to every storey, the floors named from 1
 * at the ground; and the front wall of each, its openings just those that the lifts for that well have.
 *
 * @param shafts the shafts of the plan
 * @param levels how high each storey's floor is, the lowest first
 * @param over   how much room there is over the highest floor, under its slab
 */
record Shafts(List<LiftShaft> shafts, List<Double> levels, double over) {

    /** The wells they are, each for lifts of flats. */
    List<Well> wells() {
        return shafts.stream().map(this::well).toList();
    }

    private Well well(final LiftShaft shaft) {
        final List<Landing> landings = new ArrayList<>();
        levels.forEach(level -> landings.add(new Landing(String.valueOf(landings.size() + 1), level)));
        return new Well(shaft.name(), shaft.across(), shaft.along(), shaft.turned(), shaft.wall(), new Bank(
                new Shaft(shaft.wide(), shaft.deep(), over), landings, shaft.cars(), new Stated(Use.HOMES)));
    }

    /** What they take of a floor. */
    List<Box> boxes() {
        return shafts.stream().map(LiftShaft::box).toList();
    }

    /** Their front walls on the storey whose floor is {@code floor} high, up to {@code top}. */
    List<Part> fronts(final double floor, final double top) {
        final Along along = new Along();
        final List<Part> parts = new ArrayList<>();
        for (final LiftShaft shaft : shafts) {
            double from = -shaft.wide() / 2;
            for (final Deriving.Placed lift : new Deriving(well(shaft).bank()).lifts()) {
                final Doorway opening = lift.lift().opening();
                final double left = lift.across() + opening.middle() - opening.wide() / 2;
                final double right = left + opening.wide();
                parts.add(wall(along, shaft.front(from, left), floor, top));
                parts.add(wall(along, shaft.front(left, right), floor + opening.high(), top));
                from = right;
            }
            parts.add(wall(along, shaft.front(from, shaft.wide() / 2), floor, top));
        }
        return parts;
    }

    private Part wall(final Along along, final FloorPlan.Wall wall, final double low, final double high) {
        return new Part(new Elements.BearingWall(), along.whole(wall.name(), Role.STRUCTURE, Material.CONCRETE, wall,
                low, high).tinted(Raised.CORES));
    }
}
