package melons.innocent.powertrain.parts;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Weighing;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.EngineParts;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * An engine brake's parts, each made to its figures: closed, of its kind, not inside out, with its points where others
 * go on it.
 */
class BrakePartsTest {

    private static final Made STEEL = new Made(Material.STEEL, true);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 ALONG = new Vec3(0, 0, 1);
    private static final Vec3 AT = new Vec3(5, 6, 7);

    @Test
    void aRockerWithACupForItsPistonAndAForkForItsRoller() {
        final BrakeRocker rocker = new BrakeRocker(new BrakeRocker.Hub(1.8, 1.2, 4, -4),
                new BrakeRocker.Cup(-2.5, 1, 0.7, 1.6, 2.2, 0.4, new Spot(0.7, 1.2)),
                new BrakeRocker.Boss(1.8, 0.7, new Spot(-6, -2)),
                new BrakeRocker.Fork(-3.9, 0.8, new Spot(1.2, 0.5), new Spot(1, 1.7), 0.4),
                new BrakeRocker.Pad(new Spot(2.6, 0.5), new Spot(1.5, 0.7)), 24, STEEL);
        final Part made = rocker.part("rocker", s -> new Vec3(s.u(), s.v(), 0), new Vec3(1, 0, 0), UP, new Spot(8, 20),
                new Spot(3, 20.6), new Spot(11.6, 17.6));
        sound(made, new EngineParts.RockerArmForEngineBrake());
        at(new Vec3(8, 20, -4), made, "pivot");
        at(new Vec3(3, 20.6, -2.5), made, "cup");
        at(new Vec3(3, 22.8, -2.5), made, "screw");
        at(new Vec3(10.6, 19.5, -3.9), made, "spring");
    }

    @Test
    void whatIsRoundAndInSteps() {
        final Stepped pin = new Stepped(List.of(new Spot(0.8, 0.2), new Spot(0.5, 1.5)), 48, STEEL);
        final Part made = pin.part("pin", AT, UP, 0.2, new EngineParts.BridgePin());
        assertEquals(1.7, pin.length(), 1e-9);
        assertEquals(Math.PI * (0.64 * 0.2 + 0.25 * 1.5) * 7.85e-3, sound(made, new EngineParts.BridgePin()), 2e-4);
        at(AT.plus(UP.times(0.2)), made, "on");
        assertThrows(IllegalArgumentException.class, () -> new Stepped(List.of(), 24, STEEL));
        assertThrows(IllegalArgumentException.class, () -> new Stepped(List.of(new Spot(0, 1)), 24, STEEL));
    }

    @Test
    void whatKeepsRockersApartARingOrASleeve() {
        for (final Spot lip : List.of(new Spot(0, 0), new Spot(0.2, 0.3))) {
            final Part made = new RockerSpacer(1.3, 1.6, lip, 32, STEEL).part("spacer", AT, AT.plus(ALONG.times(4)));
            sound(made, new EngineParts.RockerSpacer());
            at(AT.plus(ALONG.times(2)), made, "on");
        }
    }

    @Test
    void whatItsSpringsPushAgainstAndWhatLetsItsOilIn() {
        final SpringBar bar = new SpringBar(new Spot(2, 0.6), new Spot(1.4, 1.8), new Spot(0.4, 0.7), 24, STEEL);
        final Part made = bar.part("bar", List.of(new Vec3(0, 0, 30), new Vec3(0, 0, 0)), 4, 0.3,
                List.of(new Vec3(-0.3, 4, 12)));
        sound(made, new EngineParts.EngineBrakeSpringBar());
        at(new Vec3(0, 0, 0), made, "foot 2");
        at(new Vec3(-0.3, 4, 12), made, "spring 1");
        for (final Vec3 way : List.of(new Vec3(1, 0, 0), ALONG)) {
            sound(new BrakeSolenoid(new Spot(1.4, 2.6), new Spot(0.8, 0.5), new Spot(2.4, 0.8), 0.4, new Spot(0.5, 0.4),
                    new Vec3(1.2, 1, 1), 24, STEEL).part("solenoid", AT, way), new EngineParts.EngineBrakeSolenoid());
        }
    }

    /** With a pin's hole in place of one foot, and a shaft's hole stopped, the shaft heavier by its stops. */
    @Test
    void aBridgeForAPinAndAShaftInTwoHalves() {
        final Part bridge = new ValveBridge(2.5, 0.9, 1, 0.8, 24, STEEL).bored("bridge", AT, 1.6, ALONG, UP, 0.5);
        sound(bridge, new EngineParts.ValveBridge());
        assertEquals(AT.y() - 1, lowest(bridge, -1), 1e-9, "no foot where the pin is");
        assertEquals(AT.y() - 1.6, lowest(bridge, 1), 1e-9, "a foot on the other valve");
        final RockerShaft shaft = new RockerShaft(1.2, 0.5, 0.8, 2, 24, STEEL);
        final Vec3 end = AT.plus(ALONG.times(40));
        final double open = sound(shaft.part("shaft", AT, end, List.of(), List.of(), UP, List.of()),
                new EngineParts.RockerShaft());
        final double shut = sound(shaft.part("shaft", AT, end, List.of(), List.of(AT.plus(ALONG.times(20))), UP,
                List.of()), new EngineParts.RockerShaft());
        assertEquals(Math.PI * 0.25 * 7.85e-3, shut - open, 3e-4);
    }

    /** How low {@code part} goes behind {@link #AT}, or ahead of it. */
    private double lowest(final Part part, final int side) {
        return part.form().points().stream().filter(p -> side * (p.z() - AT.z()) > 1.7).mapToDouble(Vec3::y).min()
                .orElseThrow();
    }

    private void at(final Vec3 where, final Part part, final String point) {
        assertEquals(0, part.point(point).at().minus(where).length(), 1e-9, part.name() + ", " + point);
    }

    /** That {@code part} is closed, of this {@code kind} and not inside out: how heavy it is. */
    private double sound(final Part part, final Leaf<?> kind) {
        assertEquals(Optional.of(kind), part.kind());
        assertEquals(0, new Closing().open(part.form()), part.name() + " open");
        final double kilograms = new Weighing().kilograms(part);
        assertTrue(kilograms > 0, part.name() + " inside out");
        return kilograms;
    }
}
