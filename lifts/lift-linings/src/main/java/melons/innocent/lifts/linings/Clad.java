package melons.innocent.lifts.linings;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.lifts.spec.Finish;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Facings as they are drawn: all of one finish that go with one part of the lift as one mesh, in one of the lab's
 * materials. Each box is laid out flat and then stood where it belongs, a grain along its length and courses level.
 *
 * @param facings the pieces
 */
public record Clad(List<Facing> facings) {

    /** What pieces are drawn together by. */
    private record Alike(List<String> with, Finish of) {
    }

    /**
     * Some of a lift that is drawn at once.
     *
     * @param with the part it goes with, as a facing has it
     * @param of   its material
     * @param tint the colour it is told
     * @param mesh its mesh, in that part's frame
     */
    public record Piece(List<String> with, Material of, Vec3 tint, Mesh mesh) {
    }

    public Clad {
        facings = List.copyOf(facings);
    }

    public List<Piece> pieces() {
        final Map<Alike, List<Facing>> gathered = new LinkedHashMap<>();
        facings.forEach(facing -> gathered.computeIfAbsent(new Alike(facing.with(), facing.of()),
                any -> new ArrayList<>()).add(facing));
        // what is of the same boxes is one mesh, however many parts go by it, as all the leaves of a bank's landings do
        final Map<List<Bounds>, Mesh> meshes = new HashMap<>();
        final List<Piece> pieces = new ArrayList<>();
        gathered.forEach((alike, its) -> pieces.add(new Piece(alike.with(), material(alike.of().of()),
                tint(alike.of().colour()), meshes.computeIfAbsent(its.stream().map(Facing::box).toList(),
                any -> new Merged(its.stream().map(this::laid).toList()).mesh()))));
        return pieces;
    }

    private Material material(final Finish.Of of) {
        return switch (of) {
            case STEEL -> new Materials.BrushedSteel();
            case BRONZE -> new Materials.Bronze();
            case TIMBER -> new Materials.Timber();
            case STONE -> new Materials.DressedStone();
            case RUBBER -> new Materials.Rubber();
            case PAINT -> new Materials.GlossPaint();
            case LAMP -> new Materials.LitPaper();
        };
    }

    private Vec3 tint(final int colour) {
        return new Vec3((colour >> 16 & 0xff) / 255.0, (colour >> 8 & 0xff) / 255.0, (colour & 0xff) / 255.0);
    }

    private Merged.Placed laid(final Facing facing) {
        final Spot size = facing.box().most().minus(facing.box().least());
        final double[] is = {size.across(), size.up(), size.along()};
        final int thin = is[0] <= is[1] && is[0] <= is[2] ? 0 : is[1] <= is[2] ? 1 : 2;
        final int one = (thin + 1) % 3;
        final int other = (thin + 2) % 3;
        // timber lies along its longest way; anything else has its courses level, or along it where it lies flat
        final boolean first = facing.of().of() == Finish.Of.TIMBER || thin == 1 ? is[one] >= is[other] : other == 1;
        final int length = first ? one : other;
        final int up = first ? other : one;
        final double[] matrix = new double[16];
        matrix[4 * length] = 1;
        // a box looks the same from behind, so the way that keeps it from being turned inside out
        matrix[4 * up + 1] = first ? 1 : -1;
        matrix[4 * thin + 2] = 1;
        matrix[15] = 1;
        final Spot middle = facing.box().least().plus(size.times(0.5));
        return new Merged.Placed(new Cuboid(is[length], is[up], is[thin]).formed(),
                new Mat4(new Vec3(middle.across(), middle.up(), middle.along())).times(new Mat4(matrix)));
    }
}
