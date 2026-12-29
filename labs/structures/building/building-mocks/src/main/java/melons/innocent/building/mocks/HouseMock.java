package melons.innocent.building.mocks;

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
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;

/**
 * A house as two meshes, its walls and its roof, each of one colour, made from its sheet and nothing else, with no
 * door, window or room. Its floor's middle is its frame's; its walls go on down under its floor, so on ground that
 * falls across it no side hangs in the air. In centimetres, with no card asked.
 *
 * @param sheet its sheet
 */
public record HouseMock(HouseSheet sheet) {

    /** How far its walls go under its floor, and how far its roof reaches out past them. */
    private static final double UNDER = 400;
    private static final double OUT = 40;

    /** One colour's part of it. */
    public record Part(Mesh mesh, Vec3 tint) {
    }

    /** All of it: its walls, then its roof. */
    public List<Part> parts() {
        return List.of(new Part(walls(), sheet.walls()), new Part(roof(), sheet.roof()));
    }

    /** What of it is run into: all of it, for there is no way in. */
    public Umbrella solid() {
        return new Plain(box(1), form());
    }

    /** It as a solid: its walls, on down under its floor, and all that is under its roof but for the roof's edges. */
    public Form form() {
        final double x = sheet.wide() / 2;
        final double z = sheet.deep() / 2;
        final List<List<Spot>> ends = Stream.of(-z, z).map(end -> List.of(new Spot(-x, -UNDER, end), new Spot(x, -UNDER,
                end), new Spot(x, sheet.eaves(), end), new Spot(0, sheet.ridge(), end), new Spot(-x, sheet
                        .eaves(), end))).toList();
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
    public Bounds box(final double sized) {
        return new Bounds(new Spot(-sheet.wide() / 2, -UNDER, -sheet.deep() / 2).times(sized), new Spot(sheet.wide()
                / 2, sheet.ridge(), sheet.deep() / 2).times(sized));
    }

    /** The box that one at {@code foot}, {@code sized} times this, is within, however it is turned. */
    public Bounds within(final Spot foot, final double sized) {
        final double round = Math.hypot(sheet.wide() / 2 + OUT, sheet.deep() / 2 + OUT) * sized;
        return new Bounds(foot.minus(new Spot(round, UNDER * sized, round)), foot.plus(new Spot(round, sheet.ridge()
                * sized, round)));
    }

    /** Its four walls and the two gables over them. */
    Mesh walls() {
        final Forming forming = new Forming(new Vec3(0, sheet.eaves() / 2, 0));
        final double x = sheet.wide() / 2;
        final double z = sheet.deep() / 2;
        for (final int side : new int[] {-1, 1}) {
            sheet(forming, new Vec3(side, 0, 0), new Vec3(side * x, -UNDER, -z), new Vec3(side * x, -UNDER, z),
                    new Vec3(side * x, sheet.eaves(), z), new Vec3(side * x, sheet.eaves(), -z));
            sheet(forming, new Vec3(0, 0, side), new Vec3(-x, -UNDER, side * z), new Vec3(x, -UNDER, side * z),
                    new Vec3(x, sheet.eaves(), side * z), new Vec3(-x, sheet.eaves(), side * z));
            sheet(forming, new Vec3(0, 0, side), new Vec3(-x, sheet.eaves(), side * z), new Vec3(x, sheet.eaves(), side
                    * z), new Vec3(0, sheet.ridge(), side * z));
        }
        return forming.formed();
    }

    /** Its roof's two slopes, each with a face under it too, since it is a sheet. */
    Mesh roof() {
        final Forming forming = new Forming(new Vec3(0, (sheet.eaves() + sheet.ridge()) / 2, 0));
        final double z = sheet.deep() / 2 + OUT;
        final double fall = (sheet.ridge() - sheet.eaves()) / (sheet.wide() / 2);
        final double x = sheet.wide() / 2 + OUT;
        final double low = sheet.eaves() - OUT * fall;
        final double long1 = Math.hypot(fall, 1);
        for (final int side : new int[] {-1, 1}) {
            for (final int face : new int[] {-1, 1}) {
                sheet(forming, new Vec3(face * side * fall / long1, face / long1, 0), new Vec3(side * x, low, -z),
                        new Vec3(side * x, low, z), new Vec3(0, sheet.ridge(), z), new Vec3(0, sheet.ridge(), -z));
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
