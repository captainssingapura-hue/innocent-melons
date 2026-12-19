package melons.innocent.tenancies.core;

import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.signs.lettering.Edge;
import melons.innocent.signs.lettering.Flat;
import melons.innocent.signs.lettering.Letter;
import melons.innocent.signs.lettering.Triangle;

import java.util.ArrayList;
import java.util.List;

/**
 * What of a sign is drawn and not met, as sheets: lettering's faces and the walls round them where it stands proud,
 * boxes, oblongs and discs, each patch lit as it faces. A triangle is a patch with its last corner twice.
 */
record Sheeting() {

    /** The faces of {@code letters} laid in {@code plane}, as one sheet. */
    Sheet faces(final List<Letter> letters, final Plane plane, final Cover cover) {
        final List<Patch> patches = new ArrayList<>();
        for (final Letter letter : letters) {
            for (final Triangle triangle : letter.triangles()) {
                final Spot a = plane.at(triangle.a(), 0);
                final Spot b = plane.at(triangle.b(), 0);
                final Spot c = plane.at(triangle.c(), 0);
                patches.add(new Patch(List.of(a, b, c, c), List.of(plane.out(), plane.out(), plane.out(),
                        plane.out())));
            }
        }
        return new Sheet(patches, cover);
    }

    /** The walls round {@code letters} laid in {@code plane}, from it back {@code deep}, as one sheet. */
    Sheet walls(final List<Letter> letters, final Plane plane, final double deep, final Cover cover) {
        final List<Patch> patches = new ArrayList<>();
        for (final Letter letter : letters) {
            for (final Edge edge : letter.edges()) {
                final Spot out = plane.way(edge.out());
                patches.add(new Patch(List.of(plane.at(edge.from(), 0), plane.at(edge.from(), deep),
                        plane.at(edge.to(), deep), plane.at(edge.to(), 0)), List.of(out, out, out, out)));
            }
        }
        return new Sheet(patches, cover);
    }

    /** An oblong {@code wide} by {@code high} about the middle of {@code plane}, facing as it does. */
    Patch oblong(final Plane plane, final double wide, final double high) {
        return new Patch(List.of(plane.at(new Flat(-wide / 2, -high / 2), 0), plane.at(new Flat(wide / 2,
                -high / 2), 0), plane.at(new Flat(wide / 2, high / 2), 0), plane.at(new Flat(-wide / 2, high / 2),
                0)), List.of(plane.out(), plane.out(), plane.out(), plane.out()));
    }

    /** The six faces of {@code box}, each facing out of it. */
    List<Patch> box(final Bounds box) {
        final Spot least = box.least();
        final Spot most = box.most();
        final double wide = most.across() - least.across();
        final double high = most.up() - least.up();
        final double deep = most.along() - least.along();
        final Spot middle = least.plus(most).times(0.5);
        final Spot across = new Spot(1, 0, 0);
        final Spot up = new Spot(0, 1, 0);
        final Spot along = new Spot(0, 0, 1);
        return List.of(
                oblong(new Plane(middle.plus(along.times(-deep / 2)), across, up, along.times(-1)), wide, high),
                oblong(new Plane(middle.plus(along.times(deep / 2)), across.times(-1), up, along), wide, high),
                oblong(new Plane(middle.plus(across.times(-wide / 2)), along, up, across.times(-1)), deep, high),
                oblong(new Plane(middle.plus(across.times(wide / 2)), along.times(-1), up, across), deep, high),
                oblong(new Plane(middle.plus(up.times(high / 2)), across, along, up), wide, deep),
                oblong(new Plane(middle.plus(up.times(-high / 2)), across, along.times(-1), up.times(-1)), wide,
                        deep));
    }

    /** A disc of {@code radius} about the middle of {@code plane}, facing as it does, in {@code sides} pieces. */
    List<Patch> disc(final Plane plane, final double radius, final int sides) {
        final List<Patch> patches = new ArrayList<>();
        final Spot middle = plane.at(new Flat(0, 0), 0);
        for (int side = 0; side < sides; side++) {
            final Spot one = plane.at(round(radius, side, sides), 0);
            final Spot two = plane.at(round(radius, side + 1, sides), 0);
            patches.add(new Patch(List.of(middle, one, two, two), List.of(plane.out(), plane.out(), plane.out(),
                    plane.out())));
        }
        return patches;
    }

    /** The rim of a disc of {@code radius} about the middle of {@code plane}, from it back {@code deep}. */
    List<Patch> rim(final Plane plane, final double radius, final double deep, final int sides) {
        final List<Patch> patches = new ArrayList<>();
        for (int side = 0; side < sides; side++) {
            final Flat one = round(radius, side, sides);
            final Flat two = round(radius, side + 1, sides);
            final Spot out = plane.way(round(1, side, sides)).plus(plane.way(round(1, side + 1, sides))).unit();
            patches.add(new Patch(List.of(plane.at(one, 0), plane.at(one, deep), plane.at(two, deep),
                    plane.at(two, 0)), List.of(out, out, out, out)));
        }
        return patches;
    }

    private Flat round(final double radius, final int side, final int sides) {
        final double angle = 2 * Math.PI * side / sides;
        return new Flat(radius * Math.cos(angle), radius * Math.sin(angle));
    }
}
