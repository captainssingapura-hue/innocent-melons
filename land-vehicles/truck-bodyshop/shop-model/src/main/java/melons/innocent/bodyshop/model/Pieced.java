package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Assembly;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.PartAt;
import melons.innocent.glm.core.Platform;
import melons.innocent.glm.core.Point;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Pieces and where they are joined, made into parts: each in its own frame, its first joint at nought there, with a
 * point named after each other piece it meets and one for each place it is held at from outside.
 *
 * @param title  what they make together
 * @param root   the piece they are put together from
 * @param pieces the pieces
 * @param joints where they are joined
 * @param held   where something else holds them
 */
record Pieced(String title, String root, List<Piece> pieces, List<Joint> joints, List<Held> held) {

    /**
     * A place that a piece is held at, on the right.
     *
     * @param piece the piece
     * @param name  what the place is called
     * @param at    where it is
     */
    record Held(String piece, String name, Vec3 at) {
    }

    /** They as parts and how those are joined. */
    Platform platform() {
        final List<Connection> joined = connections();
        return new Platform(title, joined.stream().flatMap(c -> Stream.of(c.carrier(), c.carried()))
                .filter(p -> p.name().equals(root)).findFirst().orElseThrow(), joined);
    }

    /** How they are joined, as parts, by themselves. */
    List<Connection> connections() {
        final Map<String, Part> parts = new LinkedHashMap<>();
        pieces.forEach(p -> parts.put(p.name(), part(p)));
        final List<Connection> joined = new ArrayList<>();
        for (final Joint j : joints) {
            final Part carrier = parts.get(j.carrier());
            final Part carried = parts.get(j.carried());
            joined.add(new Connection(j.carried() + " on the " + j.carrier(), carrier, met(carrier, carried), carried,
                    met(carried, carrier), j.joining()));
        }
        return joined;
    }

    /** They put together, where their forms were said to stand. */
    Assembled assembled() {
        final Assembled made = new Assembly(platform()).assembled();
        final Vec3 at = anchor(root);
        final Map<PartAt, Vec3> placed = new LinkedHashMap<>();
        made.placed().forEach((part, where) -> placed.put(part, where.plus(at)));
        return new Assembled(placed, made.gaps(), made.unreached());
    }

    /** What the point of {@code part} is called where {@code other} meets it. */
    private String met(final Part part, final Part other) {
        return other.paired() && !part.paired() ? other.name() + ", right" : other.name();
    }

    private Part part(final Piece is) {
        final Vec3 from = anchor(is.name());
        final List<Point> points = new ArrayList<>();
        meeting(is.name()).forEach(j -> {
            final String other = j.carrier().equals(is.name()) ? j.carried() : j.carrier();
            points.addAll(points(other, !is.paired() && pairs(other), j.at(), from));
        });
        held.stream().filter(h -> h.piece().equals(is.name()))
                .forEach(h -> points.addAll(points(h.name(), !is.paired(), h.at(), from)));
        final Mesh form = is.form();
        return new Part(is.name(), is.group(), is.paired(), points, new Mesh(form.points().stream()
                .map(p -> p.minus(from)).toList(), form.facings(), form.corners(), form.ons().stream()
                .map(p -> p.minus(from)).toList()), new Made(is.of(), !coated(is.of()))).as(is.kind());
    }

    /** Whether what is made of {@code material} is seen as its group is: steel is painted, plastic dyed. */
    private boolean coated(final Material material) {
        return material == Material.STEEL || material == Material.PLASTIC;
    }

    /** The point called {@code name} at {@code at}, or, {@code both}, that and its mirror. */
    private List<Point> points(final String name, final boolean both, final Vec3 at, final Vec3 from) {
        return both ? List.of(new Point(name + ", right", at.minus(from)),
                new Point(name + ", left", new Vec3(-at.x(), at.y(), at.z()).minus(from)))
                : List.of(new Point(name, at.minus(from)));
    }

    private boolean pairs(final String name) {
        return pieces.stream().filter(p -> p.name().equals(name)).findFirst().orElseThrow().paired();
    }

    private Stream<Joint> meeting(final String name) {
        return joints.stream().filter(j -> j.carrier().equals(name) || j.carried().equals(name));
    }

    /** Where the frame of the piece called {@code name} has its nought. */
    private Vec3 anchor(final String name) {
        return meeting(name).findFirst().orElseThrow().at();
    }
}
