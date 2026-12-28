package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The cab of a machine that works: glass on every side between six posts, a wall under it, and a roof that hangs over,
 * its lamps in front.
 *
 * @param room where it is
 * @param wall how far up it its wall goes
 */
record Cabs(Room room, double wall) {

    private static final double IN = 7;

    void drawn(final Shapes to) {
        final Forms forms = new Forms();
        final double all = room.half() - 3;
        final double back = room.back() + 5;
        final double front = room.front() - 5;
        final double sill = room.up(wall);
        final double under = room.high() - 14;
        to.box(Shape.Sort.BODY, "cab's wall", new Vec3(-all, room.low() + 1, back), new Vec3(all, sill, front));
        to.put(Shape.Sort.GLASS, "cab's windows", new Loft(new Rib(back + 1, sill, under, all - 1, all - IN), new Rib(
                front - 1, sill, under, all - 1, all - IN)).mesh());
        final List<Mesh> posts = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (final double along : new double[] {back + 3, (back + front) / 2 - 12, front - 3}) {
                posts.add(forms.bar(new Vec3(side * (all - 1.5), sill, along), new Vec3(side * (all - IN - 0.5), under,
                        along), 6));
            }
        }
        to.put(Shape.Sort.UNDER, "cab's posts", posts);
        to.put(Shape.Sort.BODY, "cab's roof", new Loft(new Rib(room.back(), under, room.high() - 3, room.half() - 4,
                room.half() - 9), new Rib(back + 12, under, room.high(), room.half() - 2, room.half() - 9), new Rib(
                        front - 12, under, room.high(), room.half() - 2, room.half() - 9), new Rib(room.front(), under,
                                room.high() - 4, room.half() - 4, room.half() - 10)).mesh());
        to.pair(Shape.Sort.LAMP, "cab's lamps", new Vec3(all - 24, under + 1, room.front() - 6), new Vec3(all - 8,
                under + 8, room.front() + 1));
    }
}
