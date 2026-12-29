package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.vehicles.Sheet;

import java.util.List;
import java.util.Optional;

/**
 * A motorcycle with a car made fast to its side: a hull with a seat in it, on a frame of tubes and a wheel.
 *
 * @param engine the motorcycle's
 */
record Sidecars(InIt engine) implements Look {

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        new Motorcycles(Optional.of(engine)).drawn(sheet, to);
        final Room car = new Room(sheet, "sidecar");
        final Room frame = new Room(sheet, "sidecar's frame");
        hull(car, to);
        final Forms forms = new Forms();
        final double up = frame.up(0.5);
        final Rolling rolling = new Rolling(sheet);
        final Vec3 wheel = new Vec3(rolling.out(1), rolling.radius(1), rolling.along(1));
        final Vec3 in = frame.at(-frame.half() - 12, up, 0);
        final Vec3 out = frame.at(frame.half() - 3, up, 0);
        to.put(Shape.Sort.UNDER, "sidecar's frame", forms.bar(ahead(in, frame.along(0.2)), ahead(out, frame.along(
                0.2)), 5), forms.bar(ahead(in, frame.along(0.75)), ahead(out, frame.along(0.75)), 5), forms.bar(ahead(
                        out, frame.back()), ahead(out, frame.front() - 6), 5), forms.bar(frame.at(6 - frame.half(), up,
                                frame.back()), frame.at(6 - frame.half(), up, frame.front() - 6), 5), forms.bar(
                                        new Vec3(out.x() - 20, wheel.y(), wheel.z()), wheel, 4), forms.bar(new Vec3(8,
                                                car.high() - 12, frame.along(0.55)), car.at(-car.half() + 4, car.up(
                                                        0.5), frame.along(0.65)), 4));
        to.put(Shape.Sort.BODY, "sidecar's mudguard", forms.guard(wheel, wheel.y() + 3, new double[] {rolling.wide(1)
                + 3, 1.5}, -80, 60));
    }

    private Vec3 ahead(final Vec3 at, final double along) {
        return new Vec3(at.x(), at.y(), along);
    }

    private void hull(final Room car, final Shapes to) {
        final double all = car.half();
        final double sill = car.up(0.8);
        to.put(Shape.Sort.BODY, "sidecar", new Loft(car.middle(), List.of(new Rib(car.back(), car.up(0.42), car.up(
                0.72), 0.62 * all), new Rib(car.along(0.16), car.low() + 2, car.high(), 0.8 * all, 0.92 * all),
                new Rib(car.along(0.3), car.low(), car.high(), 0.84 * all, all), new Rib(car.along(0.3), car.low(),
                        sill, 0.84 * all, all), new Rib(car.along(0.6), car.low(), sill, 0.84 * all, all),
                new Rib(car.along(0.66), car.low(), car.up(0.92), 0.82 * all, 0.94 * all), new Rib(car.along(0.86),
                        car.up(0.1), car.up(0.66), 0.62 * all, 0.72 * all), new Rib(car.front(), car.up(0.32), car.up(
                                0.5), 0.2 * all, 0.26 * all))).mesh());
        final Forms forms = new Forms();
        to.put(Shape.Sort.SEAT, "sidecar's seat", forms.box(car.at(-0.78 * all, sill - 2, car.along(0.3)), car.at(0.78
                * all, sill + 1, car.along(0.6))), forms.box(car.at(-0.78 * all, sill, car.along(0.29)), car.at(0.78
                        * all, car.high() + 3, car.along(0.34))));
        final double foot = car.up(0.92);
        to.put(Shape.Sort.GLASS, "sidecar's screen", forms.pane(1.5, car.at(-0.82 * all, foot, car.along(0.67)), car
                .at(0.82 * all, foot, car.along(0.67)), car.at(0.66 * all, foot + 24, car.along(0.61)), car.at(-0.66
                        * all, foot + 24, car.along(0.61))));
        to.put(Shape.Sort.LAMP, "sidecar's lamp", forms.moved(new Turned(Turned.About.ALONG, 5, 7).mesh(), car.at(0.55
                * all, car.up(0.68), car.along(0.88))));
    }
}
