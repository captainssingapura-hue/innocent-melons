package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/** What flies by two rotors that tilt: a long body, a wing across it, an engine at either end of that, and two fins. */
record TiltRotors() implements Look {

    private static final double CM = 100;
    private static final int BLADES = 3;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room body = new Room(sheet, "fuselage");
        final Room nose = new Room(sheet, "cockpit");
        final Room tail = new Room(sheet, "tail");
        body(body, nose, tail, to);
        wings(sheet, to);
        nacelle("left", new Room(sheet, "left nacelle"), to);
        nacelle("right", new Room(sheet, "right nacelle"), to);
        rotor("left", -1, sheet, to);
        rotor("right", 1, sheet, to);
        wheels(new Room(sheet, "nose wheel"), new Room(sheet, "main wheels"), body, to);
    }

    private void body(final Room body, final Room nose, final Room tail, final Shapes to) {
        final double all = body.half();
        final double low = body.low();
        final double high = body.high();
        to.put(Shape.Sort.BODY, "fuselage", new Loft(new Rib(tail.back(), tail.up(0.55), tail.high(), 0.3 * tail
                .half(), 0.4 * tail.half()), new Rib(body.back(), body.up(0.36), high, 0.6 * all, 0.6 * all), new Rib(
                        body.along(0.22), low, high, 0.86 * all, 0.7 * all), new Rib(body.along(0.24), low, high, all,
                                0.8 * all), new Rib(body.along(0.86), low, high, all, 0.8 * all), new Rib(body.front(),
                                        nose.low() - 12, nose.high() + 18, 0.8 * all, 0.66 * all), new Rib(nose.along(
                                                0.7), nose.up(0.1), nose.up(0.62), 0.5 * all, 0.42 * all), new Rib(nose
                                                        .front(), nose.up(0.25), nose.up(0.42), 0.16 * all)).mesh());
        to.put(Shape.Sort.GLASS, "cockpit's windows", new Loft(new Rib(body.along(0.9), high - 58, high - 6, 0.97
                * all, 0.78 * all), new Rib(body.front(), nose.high() - 28, nose.high() + 20, 0.82 * all, 0.68 * all),
                new Rib(nose.along(0.52), nose.up(0.68), nose.up(0.82), 0.6 * all, 0.5 * all)).mesh());
        final Forms forms = new Forms();
        final List<Mesh> panes = new ArrayList<>();
        final List<Mesh> pods = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (final double along : new double[] {0.36, 0.48, 0.7, 0.8}) {
                panes.add(forms.box(new Vec3(side * 0.8 * all, body.up(0.56), body.along(along) - 17), new Vec3(side
                        * 0.94 * all, body.up(0.74), body.along(along) + 17)));
            }
            pods.add(new Loft(side * all, List.of(new Rib(body.along(0.22), body.up(0.12), body.up(0.2), 12), new Rib(
                    body.along(0.3), low + 2, body.up(0.34), 34), new Rib(body.along(0.5), low + 2, body.up(0.34), 34),
                    new Rib(body.along(0.6), body.up(0.12), body.up(0.2), 12))).mesh());
        }
        to.put(Shape.Sort.GLASS, "side windows", panes);
        to.put(Shape.Sort.BODY, "wheels' pods", pods);
    }

    private void wings(final Sheet sheet, final Shapes to) {
        final Room wing = new Room(sheet, "wing");
        final Room plane = new Room(sheet, "tailplane");
        to.put(Shape.Sort.WING, "wing", wing(wing));
        to.put(Shape.Sort.WING, "tailplane", wing(plane));
        final List<Mesh> fins = new ArrayList<>();
        for (final String name : List.of("left fin", "right fin")) {
            final Room fin = new Room(sheet, name);
            fins.add(new Loft(fin.middle(), List.of(new Rib(fin.back(), fin.up(0.1), fin.up(0.98), 2), new Rib(fin
                    .along(0.5), fin.low(), fin.high(), fin.half()), new Rib(fin.along(0.75), fin.up(0.05), fin.up(
                            0.8), fin.half()), new Rib(fin.front(), fin.up(0.25), fin.up(0.45), 2))).mesh());
        }
        to.put(Shape.Sort.WING, "fins", fins);
        to.box(Shape.Sort.BODY, "wing's middle", new Vec3(-90, wing.low() - 34, wing.back() + 10), new Vec3(90, wing
                .low() + 8, wing.front() - 5));
    }

    /** As thick as its box a third of the way back from its front, and thin behind. */
    private Mesh wing(final Room wing) {
        final double all = wing.half();
        return new Loft(new Rib(wing.back(), wing.up(0.4), wing.up(0.55), all), new Rib(wing.along(0.62), wing.low(),
                wing.high(), all), new Rib(wing.along(0.88), wing.up(0.12), wing.up(0.94), all), new Rib(wing.front(),
                        wing.up(0.4), wing.up(0.66), all)).mesh();
    }

    private void nacelle(final String which, final Room of, final Shapes to) {
        final double all = of.half();
        to.put(Shape.Sort.BODY, which + " nacelle", new Loft(of.middle(), List.of(new Rib(of.back(), of.up(0.22), of
                .up(0.7), 0.5 * all), new Rib(of.along(0.25), of.up(0.08), of.high(), 0.9 * all, 0.6 * all), new Rib(of
                        .along(0.7), of.up(0.08), of.high(), all, 0.6 * all), new Rib(of.front(), of.up(0.25), of.up(
                                0.72), 0.6 * all, 0.5 * all))).mesh());
        final Forms forms = new Forms();
        final double foot = of.low() + 0.05 * of.tall();
        to.put(Shape.Sort.UNDER, which + " nacelle's exhaust", forms.moved(new Turned(Turned.About.UP, 0.55 * all, 0.1
                * of.tall()).mesh(), new Vec3(of.middle(), foot, of.along(0.5))));
        to.box(Shape.Sort.UNDER, which + " nacelle's intake", of.at(-0.4 * all, of.up(0.5), of.front() - 14), of.at(0.4
                * all, of.up(0.66), of.front() - 2));
    }

    /** A rotor standing up: its mast, a spinner over that, and its blades, narrower to their ends. */
    private void rotor(final String which, final int side, final Sheet sheet, final Shapes to) {
        final Carried.ByRotors by = (Carried.ByRotors) sheet.carried();
        final double reach = by.reach() * CM;
        final Vec3 hub = new Vec3(side * by.apart() / 2 * CM, by.up() * CM, -by.behind() * CM);
        final double top = new Room(sheet, which + " nacelle").high();
        final Forms forms = new Forms();
        to.put(Shape.Sort.UNDER, which + " rotor's mast", forms.bar(new Vec3(hub.x(), top - 10, hub.z()), hub, 28));
        to.put(Shape.Sort.METAL, which + " rotor's spinner", forms.moved(new Turned(Turned.About.UP, new double[] {0,
            -14}, new double[] {34, -14}, new double[] {34, 8}, new double[] {22, 26}, new double[] {0, 36}).mesh(),
                hub));
        final List<Mesh> blades = new ArrayList<>();
        for (int blade = 0; blade < BLADES; blade++) {
            final double round = side * (2 * Math.PI * blade / BLADES + 0.3);
            final Vec3 out = new Vec3(Math.sin(round), 0, Math.cos(round));
            final Vec3 aside = new Vec3(out.z(), 0.22, -out.x());
            final Vec3 root = hub.plus(out.times(30));
            final Vec3 end = hub.plus(out.times(reach)).plus(new Vec3(0, 12, 0));
            blades.add(forms.pane(6, root.minus(aside.times(0.075 * reach)), root.plus(aside.times(0.075 * reach)),
                    end.plus(aside.times(0.045 * reach)), end.minus(aside.times(0.045 * reach))));
        }
        to.put(Shape.Sort.ROTOR, which + " rotor's blades", blades);
    }

    private void wheels(final Room nose, final Room main, final Room body, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> tyres = new ArrayList<>();
        final List<Mesh> hubs = new ArrayList<>();
        final List<Mesh> legs = new ArrayList<>();
        for (final Room room : List.of(nose, main)) {
            final double radius = room.tall() / 2 * 0.86;
            final double at = room.along(0.5);
            final double out = room == nose ? 0 : body.half() - 5;
            for (final int side : new int[] {-1, 1}) {
                for (final double by : new double[] {-13, 13}) {
                    final Vec3 middle = new Vec3(side * out + by, radius, at);
                    tyres.add(forms.moved(new Turned(Turned.About.ACROSS, radius, 16).mesh(), middle));
                    hubs.add(forms.moved(new Turned(Turned.About.ACROSS, 0.5 * radius, 18).mesh(), middle));
                }
                legs.add(forms.bar(new Vec3(side * out, radius, at), new Vec3(side * out, body.low() + 12, at), 9));
            }
        }
        to.put(Shape.Sort.TYRE, "tyres", tyres);
        to.put(Shape.Sort.WHEEL, "wheels", hubs);
        to.put(Shape.Sort.UNDER, "wheels' legs", legs);
    }
}
