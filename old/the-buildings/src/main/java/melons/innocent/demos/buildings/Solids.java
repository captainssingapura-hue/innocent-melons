package melons.innocent.demos.buildings;

import com.example.fxsuite.avatar.build.Material;
import com.example.fxsuite.avatar.build.Point;
import com.example.fxsuite.avatar.build.Role;
import com.example.fxsuite.avatar.build.Solid;
import com.example.fxsuite.avatar.build.StandIns;
import com.example.fxsuite.building.Structure;
import com.example.fxsuite.existence.Elements;
import com.example.fxsuite.taxonomy.Leaf;

import melons.innocent.lifts.spec.Well;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

/**
 * An older building's solids, and where across it its way in is, if it has one. They are said in the taxonomy's terms
 * by what each does in the building and what it is called, which is all they say of themselves.
 *
 * @param all   its solids, its front toward along
 * @param in    how far across its way in is
 * @param wells the room it has for lifts
 */
record Solids(List<Solid> all, OptionalDouble in, List<Well> wells) {

    private static final double LEAF = 5;

    /** Those of a building whose way in is in the middle of it, or that has none. */
    Solids(final List<Solid> all) {
        this(all, OptionalDouble.empty());
    }

    /** Those of a building with no room for lifts. */
    Solids(final List<Solid> all, final OptionalDouble in) {
        this(all, in, List.of());
    }

    /** Half turned about, its back where its front was. */
    Solids turned() {
        return new Solids(all.stream().map(solid -> new Solid(solid.name(), solid.role(), solid.material(),
                solid.corners().stream().map(at -> new Point(-at.across(), -at.along(), at.up())).toList())).toList(),
                in.isEmpty() ? in : OptionalDouble.of(-in.getAsDouble()), wells.stream().map(well -> new Well(
                well.name(), -well.across(), -well.along(), well.turned() + 180, well.wall(), well.bank())).toList());
    }

    /** Those but the ones called something beginning with {@code name}. */
    Solids without(final String name) {
        return new Solids(all.stream().filter(solid -> !solid.name().startsWith(name)).toList(), in, wells);
    }

    /**
     * The leaf and the posts of its one door, if it has one made of boards and rails, taken out, and one board put in
     * the doorway, its lintel kept: so what a doorway is filled with is said as every building says it, and a door that
     * opens can be hung there, in posts of its own.
     */
    Solids doored() {
        final List<Solid> frame = all.stream().filter(solid -> solid.name().startsWith("door, ")).toList();
        if (frame.stream().noneMatch(solid -> solid.name().startsWith("door, leaf"))) {
            return this;
        }
        final Solid left = named(frame, "door, post left");
        final Solid right = named(frame, "door, post right");
        final double from = -most(List.of(left), at -> -at.across());
        final double to = most(List.of(right), Point::across);
        final double head = most(List.of(left), Point::up);
        final double foot = most(all.stream().filter(solid -> solid.name().startsWith("floor ")).toList(), Point::up);
        final double middle = (most(List.of(left), Point::along) - most(List.of(left), at -> -at.along())) / 2;
        final List<Point> corners = new ArrayList<>();
        for (int corner = 0; corner < 8; corner++) {
            corners.add(new Point((corner & 1) == 0 ? from : to, middle + ((corner & 2) == 0 ? -LEAF : LEAF) / 2,
                    (corner & 4) == 0 ? foot : head));
        }
        final List<Solid> doored = new ArrayList<>(without("door, leaf").without("door, post").all());
        doored.add(new Solid("front door", Role.FRAME, left.material(), corners));
        return new Solids(doored, OptionalDouble.of((from + to) / 2), wells);
    }

    private Solid named(final List<Solid> among, final String name) {
        return among.stream().filter(solid -> solid.name().equals(name)).findFirst().orElseThrow();
    }

    private double most(final List<Solid> of, final ToDoubleFunction<Point> way) {
        return of.stream().flatMap(solid -> solid.corners().stream()).mapToDouble(way).max().orElse(0);
    }

    /** It as any building is built. */
    Structure structure() {
        return new Structure(all.stream().map(solid -> new Structure.Part(element(solid), solid)).toList(),
                StandIns.prisms(all), List.of(), in.isEmpty() ? List.of() : List.of(new Structure.WayIn(
                in.getAsDouble(), most(all, Point::along), 0)), List.of(), wells);
    }

    /** What {@code solid} is of a building. */
    private Leaf<?> element(final Solid solid) {
        final Predicate<String> called = word -> solid.name().contains(word);
        if (solid.name().equals("front door")) {
            return new Elements.Door();
        }
        if (solid.material() == Material.GLASS) {
            return new Elements.Window();
        }
        if (called.test("parapet") || called.test("coping") || called.test("crown")) {
            return new Elements.Parapet();
        }
        return switch (solid.role()) {
            case WALL -> new Elements.Wall();
            case ROOF -> new Elements.Roof();
            case SPIRE -> new Elements.Crown();
            case GLAZING, FRAME -> called.test("beam") ? new Elements.Beam() : new Elements.Window();
            case DRESSING -> called.test("canopy") ? new Elements.Canopy() : new Elements.Bracket();
            case BASE, STRUCTURE -> called.test("floor") ? new Elements.Floor()
                    : called.test("roof") ? new Elements.Roof()
                    : called.test("column") || called.test("pillar") || called.test("pilotis")
                    ? new Elements.Column() : solid.role() == Role.BASE ? new Elements.Platform() : new Elements.Beam();
        };
    }
}
