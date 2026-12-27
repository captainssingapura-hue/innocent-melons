package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Weighing;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sheet;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Volute;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * A turbocharger, made to figures: its parts closed and joined; its wheels clear of what they turn in wherever they
 * stand; its passages taking evenly from what goes round them; and a sheet as heavy as it is large and thick.
 */
class TurbochargerTest {

    private static final Made IRON = new Made(Material.IRON, true);
    private static final Vec3 IN = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    @Test
    void itsPartsClosedAndJoined() {
        final Turbocharger.Built built = small(0).placed("a small", new Vec3(3, 4, 5), IN, UP, AHEAD, UP);
        final Assembled put = new Assembly(new Platform("it", built.casing(), built.joined())).assembled();
        assertEquals(List.of(), put.problems(1e-9));
        assertEquals(5, built.parts().size());
        built.parts().forEach(p -> assertEquals(0, new Closing().open(p.form()), p.name()));
        assertEquals(0, built.casing().point("manifold").at().minus(new Vec3(3, 4, 5)).length(), 1e-9);
    }

    /** Whichever side its gas comes in on: its oil in over it and out under, and its air out under it. */
    @Test
    void upTheSameWayHowEverItHangs() {
        final Vec3 at = new Vec3(0, 0, 0);
        for (final Vec3 in : List.of(IN, UP.times(-1))) {
            final Vec3 up = in == IN ? UP : IN;
            final List<Part> parts = small(0).placed("a small", at, in, up, AHEAD, UP).parts();
            final Vec3 shaft = parts.get(1).point("shaft").at();
            assertEquals(0, parts.get(1).point("oil in").at().minus(shaft).unit().minus(UP).length(), 1e-9);
            final Vec3 out = parts.get(2).point("out").at().minus(parts.get(2).point("core").at());
            assertEquals(5, out.x(), 1e-9, "out to the right");
            assertEquals(-(5 + 0.4 + 1.8), out.y(), 1e-9, "under its shaft");
        }
    }

    @Test
    void itsWheelsTurnClearOfTheirCasings() {
        for (final double turned : List.of(0.0, 11.0, 25.0)) {
            final List<Part> parts = small(turned).placed("a small", new Vec3(0, 0, 0), IN, UP, AHEAD, UP)
                    .parts();
            for (final int wheel : List.of(3, 4)) {
                for (int still = 0; still < 3; still++) {
                    assertEquals(0, new Shared(parts.get(wheel).form(), parts.get(still).form(), 0.1).volume(), 0.03,
                            parts.get(wheel).name() + " in " + parts.get(still).name() + " turned " + turned);
                }
            }
        }
    }

    @Test
    void aPassageGrowsSmallerEvenlyAndKeepsAsFarFromItsLine() {
        final Volute volute = new Volute(5, 3, 1, 0.5, 300, 6, new Section(6), 40, 24);
        assertEquals(8.5, volute.out(0), 1e-9);
        assertEquals(6.5, volute.out(1), 1e-9);
        assertEquals(5 * Math.PI, Math.PI * Math.pow(volute.out(0.5) - 5.5, 2), 1e-9, "half way from 9 to 1");
        final Vec3 mouth = volute.mouth(new Vec3(0, 0, 0), UP, IN);
        assertEquals(0, mouth.minus(new Vec3(-6, 8.5, 0)).length(), 1e-9);
        assertEquals(0, new Closing().open(volute.mesh(new Vec3(0, 0, 0), UP, IN)));
        assertThrows(IllegalArgumentException.class, () -> new Volute(5, 1, 3, 0.5, 300, 6, new Section(6), 40, 24));
    }

    @Test
    void aSheetIsAsLargeAsItIsAndAsThick() {
        final List<List<Vec3>> rows = new ArrayList<>();
        for (int i = 0; i <= 4; i++) {
            rows.add(List.of(new Vec3(i, 0, 0), new Vec3(i, 0, 1.5), new Vec3(i, 0, 3)));
        }
        final Part sheet = new Part("a sheet", Group.ENGINE, false, List.of(), new Sheet(rows, 0.2).mesh(), IRON);
        assertEquals(0, new Closing().open(sheet.form()));
        final Part box = new Part("as large", Group.ENGINE, false, List.of(),
                new Shapes(4).box(new Vec3(0, 0, 0), 4, 0.2, 3), IRON);
        assertEquals(new Weighing().kilograms(box), new Weighing().kilograms(sheet), 1e-9);
    }

    @Test
    void aManifoldsOpeningsSideBySide() {
        final SplitFlange flange = new SplitFlange(List.of(5.0, 3.0), 6, 1, 2, 1.4, 6);
        assertEquals(9, flange.across(), 1e-9);
        assertEquals(-2, flange.middle(0), 1e-9);
        assertEquals(3, flange.middle(1), 1e-9);
        assertEquals(new Section(3, 6, 6), flange.opening(1));
    }

    /** One with wheels 6 and 7 cm across, turned {@code by} degrees from where they are made. */
    private Turbocharger small(final double by) {
        final BladedWheel gas = new BladedWheel(List.of(new Spot(0.2, 2.9), new Spot(0.8, 1.5), new Spot(2.2, 0.8)),
                List.of(new Spot(1.1, 3), new Spot(1.4, 2.8), new Spot(2.2, 2.6)), List.of(by, by + 8, by + 35), 9, 0.1,
                0.4, 36);
        final BladedWheel air = new BladedWheel(List.of(new Spot(0.2, 3.4), new Spot(0.9, 1.6), new Spot(2.6, 0.7)),
                List.of(new Spot(0.6, 3.5), new Spot(1.2, 2.7), new Spot(2.6, 2.3)), List.of(by, by + 15, by + 45), 6,
                0.08, 0.3, 36);
        final SplitFlange foot = new SplitFlange(List.of(2.5, 2.5), 4, 0.6, 1.5, 1, 6);
        return new Turbocharger(new Turbocharger.Side(gas, new Volute(4, 2, 0.8, 0.5, 310, 5,
                new Section(4, foot.across(), 6), 32, 20), 1.1, List.of(List.of(new Spot(1.2, 4.5), new Spot(1.2, 3.1),
                new Spot(1.5, 2.9), new Spot(2.3, 2.7), new Spot(5, 3), new Spot(5, 3.6), new Spot(2.4, 3.4),
                new Spot(1.9, 4.5))), IRON, IRON), new Turbocharger.Side(air, new Volute(5, 1.8, 0.7, 0.4, 310, 5,
                new Section(3.6), 32, 20), 2.3, List.of(List.of(new Spot(0.7, 5.2), new Spot(0.7, 3.6),
                new Spot(1.3, 2.8), new Spot(2.7, 2.4), new Spot(6, 2.8), new Spot(6, 3.3), new Spot(2.9, 3),
                new Spot(1.6, 5.2))), IRON, IRON), foot, new Turbocharger.Core(8, List.of(new Spot(0.1, 0.45),
                new Spot(0.1, 3), new Spot(0.6, 3), new Spot(0.8, 2.2), new Spot(7.3, 2.2), new Spot(7.5, 5),
                new Spot(7.9, 5), new Spot(7.9, 0.45)), new Spot(0.9, 3.4), IRON),
                new Turbocharger.Shaft(0.4, 0.3, new Spot(0.55, 0.6)), 36);
    }
}
