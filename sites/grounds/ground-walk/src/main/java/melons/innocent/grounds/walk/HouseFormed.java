package melons.innocent.grounds.walk;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Faceted;
import melons.innocent.core.scene.Form;

/**
 * A stand-in house as two meshes, its walls and its roof: an oblong of walls under a pitched roof whose ridge lies
 * along it, with no door, window or room. Its floor's middle is its frame's; its walls go on down under its floor, so
 * on ground that falls across it no side hangs in the air. In centimetres, with no card asked.
 *
 * @param wide  how far across it is
 * @param deep  how long it is, along its ridge
 * @param eaves how high its walls are
 * @param ridge how high its ridge is
 */
public record HouseFormed(double wide, double deep, double eaves, double ridge) {

    /** How far its walls go under its floor, and how far its roof reaches out past them. */
    private static final double UNDER = 400;
    private static final double OUT = 40;

    /**
     * A sort of stand-in house: a cottage, a house of two storeys, a hut, a long house.
     *
     * @param sort which, from nothing up
     */
    public HouseFormed(final int sort) {
        this(sort == 0 ? 700 : sort == 1 ? 800 : sort == 2 ? 600 : 900, sort == 0 ? 1_000 : sort == 1 ? 1_200
                : sort == 2 ? 900 : 1_400, sort == 0 ? 300 : sort == 1 ? 580 : sort == 2 ? 280 : 320, sort == 0 ? 480
                        : sort == 1 ? 780 : sort == 2 ? 430 : 520);
    }

    /** It as a solid: its walls, on down under its floor, and all that is under its roof but for the roof's edges. */
    Form solid() {
        final double x = wide / 2;
        final double z = deep / 2;
        final List<List<Spot>> ends = Stream.of(-z, z).map(end -> List.of(new Spot(-x, -UNDER, end), new Spot(x, -UNDER,
                end), new Spot(x, eaves, end), new Spot(0, ridge, end), new Spot(-x, eaves, end))).toList();
        final List<List<Spot>> faces = new ArrayList<>(ends);
        final int corners = ends.getFirst().size();
        for (int corner = 0; corner < corners; corner++) {
            final int next = (corner + 1) % corners;
            faces.add(List.of(ends.get(0).get(corner), ends.get(0).get(next), ends.get(1).get(next), ends.get(1).get(
                    corner)));
        }
        return new Faceted(faces);
    }

    /** The box round that solid in the house's own frame, the house {@code sized} times this. */
    Bounds box(final double sized) {
        return new Bounds(new Spot(-wide / 2, -UNDER, -deep / 2).times(sized), new Spot(wide / 2, ridge, deep / 2).times(
                sized));
    }

    /** The box that one at {@code foot}, {@code sized} times this, is within, however it is turned. */
    public Bounds within(final Spot foot, final double sized) {
        final double round = Math.hypot(wide / 2 + OUT, deep / 2 + OUT) * sized;
        return new Bounds(foot.minus(new Spot(round, UNDER * sized, round)), foot.plus(new Spot(round, ridge * sized,
                round)));
    }

    /** Its four walls and the two gables over them. */
    public Mesh walls() {
        final Forming forming = new Forming(new Vec3(0, eaves / 2, 0));
        final double x = wide / 2;
        final double z = deep / 2;
        for (final int side : new int[] {-1, 1}) {
            sheet(forming, new Vec3(side, 0, 0), new Vec3(side * x, -UNDER, -z), new Vec3(side * x, -UNDER, z),
                    new Vec3(side * x, eaves, z), new Vec3(side * x, eaves, -z));
            sheet(forming, new Vec3(0, 0, side), new Vec3(-x, -UNDER, side * z), new Vec3(x, -UNDER, side * z),
                    new Vec3(x, eaves, side * z), new Vec3(-x, eaves, side * z));
            sheet(forming, new Vec3(0, 0, side), new Vec3(-x, eaves, side * z), new Vec3(x, eaves, side * z),
                    new Vec3(0, ridge, side * z));
        }
        return forming.formed();
    }

    /** Its roof's two slopes, each with a face under it too, since it is a sheet. */
    public Mesh roof() {
        final Forming forming = new Forming(new Vec3(0, (eaves + ridge) / 2, 0));
        final double z = deep / 2 + OUT;
        final double fall = (ridge - eaves) / (wide / 2);
        final double x = wide / 2 + OUT;
        final double low = eaves - OUT * fall;
        final double long1 = Math.hypot(fall, 1);
        for (final int side : new int[] {-1, 1}) {
            for (final int face : new int[] {-1, 1}) {
                sheet(forming, new Vec3(face * side * fall / long1, face / long1, 0), new Vec3(side * x, low, -z),
                        new Vec3(side * x, low, z), new Vec3(0, ridge, z), new Vec3(0, ridge, -z));
            }
        }
        return forming.formed();
    }

    /** A flat piece through its corners going round, facing one way. */
    private void sheet(final Forming forming, final Vec3 facing, final Vec3... corners) {
        final int[] points = new int[corners.length];
        for (int corner = 0; corner < corners.length; corner++) {
            points[corner] = forming.point(corners[corner], facing, corners[corner]);
        }
        for (int corner = 1; corner + 1 < corners.length; corner++) {
            forming.faced(points[0], points[corner], points[corner + 1]);
        }
    }
}
