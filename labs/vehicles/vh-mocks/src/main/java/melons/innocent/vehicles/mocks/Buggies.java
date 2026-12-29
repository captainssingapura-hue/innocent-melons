package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/**
 * A dune buggy: a tub with two seats, a cage of tubes over them, its wheels out on arms with long springs, and its
 * engine bare behind.
 *
 * @param engine what drives it
 */
record Buggies(InIt engine) implements Look {

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room tub = new Room(sheet, "tub");
        final Room cage = new Room(sheet, "cage");
        final Room behind = new Room(sheet, "engine");
        final Rolling rolling = new Rolling(sheet);
        tub(tub, to);
        cage(tub, cage, behind, to);
        hung(tub, rolling, to);
        new MotorForm(engine, 1).drawn(to, new Vec3(28, behind.up(0.75), behind.back() + 3));
        rolling.drawn(to);
    }

    private void tub(final Room tub, final Shapes to) {
        final double all = tub.half();
        final double door = tub.along(0.62);
        to.put(Shape.Sort.BODY, "tub", new Loft(new Rib(tub.back(), tub.low(), tub.up(0.8), 0.8 * all, 0.85 * all), new
                Rib( tub.back() + 25, tub.low(), tub.up(0.72), 0.9 * all, all), new Rib(door - 30, tub.low(),
                        tub.up(0.62), 0.9 * all, all), new Rib(door, tub.low(), tub.high(), 0.85 * all, 0.9 * all), new
                                Rib(tub.along(0.8), tub.up(0.05), tub.up(0.85), 0.6 * all, 0.55 * all), new
                                        Rib(tub.front(), tub.up(0.25), tub .up(0.5), 0.35 * all, 0.3 * all)).mesh());
        final Forms forms = new Forms();
        final List<Mesh> seats = new ArrayList<>();
        final double seat = door - 100;
        for (final int side : new int[] {-1, 1}) {
            final double in = side * 6;
            final double out = side * 0.88 * all;
            seats.add(forms.box(new Vec3(in, tub.up(0.55), seat), new Vec3(out, tub.up(0.78), seat + 46)));
            seats.add(forms.bar(new Vec3((in + out) / 2, tub.up(0.7), seat + 2), new Vec3((in + out) / 2, tub.high() +
                    42, seat - 14), Math.abs(out - in), 8));
        }
        to.put(Shape.Sort.SEAT, "seats", seats);
        to.pair(Shape.Sort.LAMP, "headlamps", new Vec3(0.3 * all, tub.up(0.62), tub.along(0.88)), new Vec3(0.62 * all,
                tub .up(0.95), tub.along(0.92)));
    }

    private void cage(final Room tub, final Room cage, final Room behind, final Shapes to) {
        final Forms forms = new Forms();
        final double all = cage.half() - 3;
        final double top = cage.high() - 2.5;
        final double narrow = 0.8 * all;
        final double hoop = cage.along(0.2);
        final Vec3 foot = new Vec3(0.92 * tub.half(), tub.high() - 2, cage.front() - 2);
        final Vec3 fore = new Vec3(narrow, top, cage.along(0.62));
        final Vec3 aft = new Vec3(narrow, top, hoop);
        final Vec3 low = new Vec3(all, tub.up(0.7), hoop - 6);
        final Vec3 end = new Vec3(0.55 * behind.half(), behind.up(0.35), behind.back() + 3);
        final List<Mesh> tubes = new ArrayList<>();
        for (final Vec3[] tube : new Vec3[][] {{foot, fore}, {fore, aft}, {aft, low}, {aft, end}, {new Vec3(all, tub.up(
                0.75), hoop + 4), new Vec3(0.92 * tub.half(), tub.high() - 1, cage.front() - 12)}}) {
            tubes.add(forms.bar(tube[0], tube[1], 4.5));
            tubes.add(forms.bar(to.left(tube[0]), to.left(tube[1]), 4.5));
        }
        for (final Vec3 cross : List.of(fore, aft, end)) {
            tubes.add(forms.bar(to.left(cross), cross, 4.5));
        }
        tubes.add(forms.bar(to.left(aft), low, 4));
        to.put(Shape.Sort.UNDER, "cage", tubes);
        to.pair(Shape.Sort.TAIL, "tail lamps", new Vec3(end.x() - 6, end.y() + 3, end.z() - 3), new Vec3(end.x() + 2,
                end .y() + 10, end.z() + 1));
        to.pair(Shape.Sort.LAMP, "cage's lamps", new Vec3(12, top - 1, fore.z() + 1), new Vec3(26, top + 2.4, fore.z()
                + 6));
    }

    /** Its wheels' arms, and their springs. */
    private void hung(final Room tub, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> arms = new ArrayList<>();
        final List<Mesh> springs = new ArrayList<>();
        for (int axle = 0; axle < 2; axle++) {
            final double at = rolling.along(axle);
            final double way = axle == 0 ? -1 : 1;
            for (final int side : new int[] {-1, 1}) {
                final Vec3 hub = new Vec3(side * (rolling.in(axle) + 2), rolling.radius(axle), at);
                final double in = side * tub.half() * (axle == 0 ? 0.4 : 0.8);
                arms.add(forms.bar(new Vec3(in, tub.up(0.15), at + way * 34), hub, 5));
                arms.add(forms.bar(new Vec3(in, tub.up(0.2), at - way * 6), hub.minus(new Vec3(0, 5, 0)), 4));
                springs.add(forms.bar(new Vec3(in, tub.up(0.95), at + way * 16), hub.plus(new Vec3(-side * 8, 2, way *
                        4)), 6.5));
            }
        }
        to.put(Shape.Sort.METAL, "arms", arms);
        to.put(Shape.Sort.SPRING, "springs", springs);
    }
}
