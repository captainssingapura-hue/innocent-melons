package melons.innocent.parts.core;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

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
public record Pieced(String title, String root, List<Piece> pieces, List<Joint> joints, List<Held> held) {

    /**
     * A place that a piece is held at, on the right or on the middle line; or wherever there is only that one.
     *
     * @param piece the piece
     * @param name  what the place is called
     * @param at    where it is
     * @param alone whether there is no other over from it, though it is off the middle and its piece is not paired
     */
    public record Held(String piece, String name, Vec3 at, boolean alone) {

        /** One that has another over from it, if it is off the middle. */
        public Held(final String piece, final String name, final Vec3 at) {
            this(piece, name, at, false);
        }
    }

    /** They as parts and how those are joined. */
    public Platform platform() {
        final List<Connection> joined = connections();
        return new Platform(title, joined.stream().flatMap(c -> Stream.of(c.carrier(), c.carried()))
                .filter(p -> p.name().equals(root)).findFirst().orElseThrow(), joined);
    }

    /** How they are joined, as parts, by themselves. */
    public List<Connection> connections() {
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
    public Assembled assembled() {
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
                .forEach(h -> points.addAll(points(h.name(), !is.paired() && !h.alone() && h.at().x() != 0,
                        h.at(), from)));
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
