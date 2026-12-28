package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.spec.CabSkins;
import melons.innocent.bodyshop.spec.DoorHardware;
import melons.innocent.bodyshop.spec.MirrorLines;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.parts.core.Shared;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A cab's mirrors, handles and hinges: as big as the law asks, seen in as they should be; and a door swung open. */
class MirrorMadeTest {

    /** What the law asks: a flat glass's square centimetres, and the room behind what is held on to. */
    private static final double GLASS = 323;
    private static final double HAND = 3.8;
    /** Half as wide as the widest trailer is, 102 in. */
    private static final double TRAILER = 129.54;
    private static final double FINE = 0.3;
    private static final double LEAST = 0.2;
    private static final List<String> SWUNG = List.of("door skin", "door frame", "door window", "door handle cup",
            "door handle", "lower door hinge, door side", "upper door hinge, door side", "mirror arm",
            "mirror housing", "far mirror glass", "far convex mirror");

    @Test
    void asBigAsTheLawAsksAndPastATrailersSide() {
        final MirrorLines lines = new MirrorLines();
        assertTrue(lines.flat().area() > 2 * GLASS, "as big as " + lines.flat().area());
        final Map<String, Mesh> forms = cab().forms();
        for (final String glass : List.of("far mirror glass", "driver's mirror glass")) {
            final double out = forms.get(glass).points().stream().mapToDouble(p -> Math.abs(p.x())).max()
                    .orElseThrow();
            assertTrue(out > TRAILER + 8, glass + " out to " + out);
        }
        final DoorHardware.Grab grab = new DoorHardware().grab();
        assertTrue(grab.clear() > HAND);
    }

    /** What comes from straight behind to the middle of each flat glass goes on to the driver's eyes. */
    @Test
    void theDriverSeesStraightBackInBoth() {
        final Place eye = new MirrorLines().eye();
        final Map<String, Mesh> forms = cab().forms();
        for (final String glass : List.of("far mirror glass", "driver's mirror glass")) {
            final Mesh form = forms.get(glass);
            final Vec3 middle = form.points().stream().reduce(new Vec3(0, 0, 0), Vec3::plus)
                    .times(1.0 / form.points().size());
            final Vec3 out = facing(form);
            final Vec3 came = new Vec3(0, 0, 1);
            final Vec3 on = came.minus(out.times(2 * came.dot(out)));
            final Vec3 to = new Vec3(-eye.across() - middle.x(), 0, eye.along() - middle.z()).unit();
            assertTrue(on.dot(to) > Math.cos(Math.toRadians(2)), glass + ": " + on + " and not " + to);
        }
    }

    /** A door opened about its pins, all on it with it: nothing of it goes into what stays. */
    @ParameterizedTest
    @ValueSource(doubles = {3, 15, 40, 70})
    void aDoorOpensClearOfTheCab(final double degrees) {
        final Map<String, Mesh> forms = cab().forms();
        final Mesh hinge = forms.get("upper door hinge, door side");
        final DoorHardware.Hinge is = new DoorHardware().hinge();
        final double out = hinge.points().stream().filter(p -> Math.abs(p.y() - is.ups().getLast()) < 0.5 * is.mid()
                + 0.1).mapToDouble(Vec3::x).max().orElseThrow() - is.round();
        final CabSkins skins = new CabSkins(new SafetyCell());
        final double lean = (skins.out(is.ups().getLast()) - skins.out(is.ups().getFirst()))
                / (is.ups().getLast() - is.ups().getFirst());
        final Pins pins = new Pins(new Vec3(out, is.ups().getLast(), is.along()), lean);
        final List<String> met = SWUNG.parallelStream().flatMap(name -> {
            final Mesh open = turned(forms.get(name), pins, degrees);
            return forms.keySet().stream().filter(n -> !SWUNG.contains(n)).filter(n -> new Shared(open, forms.get(n),
                    FINE).volume() > LEAST).map(n -> name + " in " + n);
        }).toList();
        assertEquals(List.of(), met);
    }

    private Stood cab() {
        return new Stood(new CabMade(new CabSkins(new SafetyCell()).cell(), true).assembled());
    }

    /** The way a flat glass's hinder face faces. */
    private Vec3 facing(final Mesh glass) {
        return glass.facings().stream().filter(f -> Math.abs(f.y()) < 1e-6 && f.z() < -0.5).findFirst().orElseThrow();
    }

    /**
     * The line a door turns about.
     *
     * @param on   a place on it
     * @param lean how far out it goes for each centimetre up
     */
    private record Pins(Vec3 on, double lean) {

        private Vec3 at(final double up) {
            return new Vec3(on.x() + lean * (up - on.y()), up, on.z());
        }
    }

    private Mesh turned(final Mesh form, final Pins pins, final double degrees) {
        return new Mesh(form.points().stream().map(p -> turned(p.minus(pins.at(p.y())), degrees)
                        .plus(pins.at(p.y()))).toList(),
                form.facings().stream().map(f -> turned(f, degrees)).toList(), form.corners());
    }

    /** Its hinder edge out. */
    private Vec3 turned(final Vec3 at, final double degrees) {
        final double turn = Math.toRadians(degrees);
        return new Vec3(at.x() * Math.cos(turn) - at.z() * Math.sin(turn), at.y(),
                at.z() * Math.cos(turn) + at.x() * Math.sin(turn));
    }
}
