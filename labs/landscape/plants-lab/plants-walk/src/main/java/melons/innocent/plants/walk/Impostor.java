package melons.innocent.plants.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.bake.Allsides;
import com.example.fxsuite.vulkan.bake.Order;
import com.example.fxsuite.vulkan.bake.Stood;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Skyways;
import melons.innocent.plants.tree.Bough;
import melons.innocent.plants.tree.Needled;
import melons.innocent.plants.tree.Stage;
import melons.innocent.plants.tree.Tuft;
import melons.innocent.plants.tree.Wooded;

import java.util.ArrayList;
import java.util.List;

/**
 * One grown tree to be pictured from all sides ({@link Allsides}): its finest wood in its own bark, and its needles as
 * grown where it keeps any; where its middle is, and how far it reaches from there as it is seen from any of the ways,
 * so that every picture holds all of it and as little else as may be. No card is asked.
 */
final class Impostor {

    private static final Vec3 WHITE = new Vec3(1, 1, 1);
    /** Counted up whenever the same tree is no longer put together the same. */
    private static final int FORMED = 1;

    private final Allsides sides;
    private final List<Stood> pieces = new ArrayList<>();
    private final Vec3 middle;
    private final double reaches;
    private final String described;

    Impostor(final WoodDrawn.Grown grown, final Allsides sides) {
        this.sides = sides;
        final List<Bough> boughs = grown.tree().boughs();
        final List<Tuft> tufts = grown.tree().tufts();
        final Surface bark = new Shades().of(new Barks().of(grown.kind()));
        pieces.add(new Stood(bark, WHITE, new Wooded(boughs).formed(), new Mat4(), true));
        if (!tufts.isEmpty()) {
            pieces.add(new Stood(new Shades().of(new Materials.PineNeedles()), WHITE, new Needled(tufts, Stage.FINE)
                    .formed(), new Mat4(), true));
        }
        final List<Vec3> points = pieces.stream().flatMap(piece -> piece.mesh().points().stream()).toList();
        this.middle = middle(points);
        this.reaches = reaches(points, sides.ways());
        final StringBuilder of = new StringBuilder("a tree, put together as ").append(FORMED);
        for (final Stood piece : pieces) {
            of.append('\n').append(print(piece.mesh())).append('\n').append(new Look(new Laid(), piece.surface())
                    .fragment().code());
        }
        this.described = of.toString();
    }

    /** The middle of the box it stands in. */
    private Vec3 middle(final List<Vec3> points) {
        Vec3 least = points.getFirst();
        Vec3 most = least;
        for (final Vec3 point : points) {
            least = new Vec3(Math.min(least.x(), point.x()), Math.min(least.y(), point.y()), Math.min(least.z(),
                    point.z()));
            most = new Vec3(Math.max(most.x(), point.x()), Math.max(most.y(), point.y()), Math.max(most.z(),
                    point.z()));
        }
        return least.plus(most).times(0.5);
    }

    /** How far it reaches from its middle, to either side or up or down, seen from whichever way it does the most. */
    private double reaches(final List<Vec3> points, final Skyways ways) {
        final double[] most = new double[ways.across() * ways.across()];
        java.util.stream.IntStream.range(0, most.length).parallel().forEach(each -> {
            final Mat4 turned = ways.turned(each % ways.across(), each / ways.across());
            for (final Vec3 point : points) {
                final var seen = turned.clip(point.minus(middle));
                most[each] = Math.max(most[each], Math.max(Math.abs(seen.x()), Math.abs(seen.y())));
            }
        });
        return java.util.Arrays.stream(most).max().orElseThrow();
    }

    /** One number for every point of a mesh and how they are joined. */
    private long print(final Mesh mesh) {
        long print = mesh.corners().hashCode();
        for (int point = 0; point < mesh.points().size(); point++) {
            for (final Vec3 of : List.of(mesh.points().get(point), mesh.facings().get(point), mesh.ons().get(point))) {
                print = 31 * (31 * (31 * print + Double.doubleToLongBits(of.x())) + Double.doubleToLongBits(of.y()))
                        + Double.doubleToLongBits(of.z());
            }
        }
        return print;
    }

    /** Where its middle is, in its own frame. */
    Vec3 middle() {
        return middle;
    }

    /** How far it reaches from there. */
    double reaches() {
        return reaches;
    }

    /** What is asked of the baker for it. */
    Order order() {
        return sides.order(described, reaches);
    }

    /** What is pictured. */
    List<Stood> pieces() {
        return sides.pieces(pieces, middle, reaches);
    }
}
