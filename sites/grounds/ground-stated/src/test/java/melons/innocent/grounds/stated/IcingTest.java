package melons.innocent.grounds.stated;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.attributes.Source;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.climate.Climate;
import melons.innocent.grounds.climate.Here;
import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.climate.Month;
import melons.innocent.grounds.climate.Months;
import melons.innocent.grounds.climate.Perhaps;
import melons.innocent.grounds.climate.Working;
import melons.innocent.grounds.core.Still;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What of a land's lakes is frozen as it is stated: about as in a high valley of the Alps. */
class IcingTest {

    private static final double BASE = 1_000;

    private final Still.Lying shallow = new SquareLake(4, 25_000, 300).lying();
    private final Still.Lying deep = new SquareLake(4, 25_000, 4_000).lying();

    private Climes climes(final double falls) {
        return new Climes(new Working(new Here(new Source.Usual(new Perhaps(new Climate(new Months(-5, 16), 1_250,
                new Months(falls, falls)))))), new Location(46.7, 12.1));
    }

    private Stated in(final int month) {
        return new Stated().month(Optional.of(new Month(month)));
    }

    private Iced iced(final Still.Lying water, final Stated stated) {
        return iced(water, stated, 120);
    }

    private Iced iced(final Still.Lying water, final Stated stated, final double falls) {
        final Climes climes = climes(falls);
        return new Icing(() -> climes.of(stated.icing()), BASE, stated.icing().raised()).on(List.of(water)).getFirst();
    }

    @Test
    void withNoMonthEveryLakeIsOpenHoweverColdItIs() {
        final Iced one = iced(shallow, new Stated().warmer(-20));
        assertFalse(one.frozen());
        assertEquals(new Materials.LakeWater(), one.top());
        assertEquals(new Stated().icing(), new Stated().warmer(-20).fresh(30).icing());
    }

    @Test
    void itIsFrozenInFebruaryUnderSnowAndOpenInJuly() {
        final Iced february = iced(shallow, in(2));
        assertTrue(february.frozen() && february.bears(), "" + february.thick());
        assertEquals(new Materials.Snow(), february.top());
        assertEquals(new Materials.LakeWater(), iced(shallow, in(7)).top());
    }

    @Test
    void whereNoSnowFallsTheIceIsBareUntilFreshSnowIsStated() {
        assertEquals(new Materials.Ice(), iced(shallow, in(2), 0).top());
        assertEquals(new Materials.Snow(), iced(shallow, in(2).fresh(20), 0).top());
    }

    @Test
    void aDeepLakeIsOpenWhenAShallowOneBesideItIsFrozen() {
        assertTrue(iced(shallow, in(12)).frozen());
        assertFalse(iced(deep, in(12)).frozen());
        assertTrue(iced(deep, in(2)).thick() < iced(shallow, in(2)).thick());
    }

    @Test
    void theWarmerItIsTheThinner() {
        final double usual = iced(shallow, in(2)).thick();
        assertTrue(iced(shallow, in(2).warmer(3)).thick() < usual);
        assertTrue(iced(shallow, in(2).warmer(-3)).thick() > usual);
        assertFalse(iced(shallow, in(2).warmer(12)).frozen());
    }

    @Test
    void aSheetLaidOnTheLandIsNotWalkedOnByItself() {
        final Still.Wet sloping = new Still.Wet(List.of(new Spot(0, 0, 0), new Spot(0, 50, 400), new Spot(400, 90, 0)),
                List.of(0.0, 0.0, 0.0));
        assertFalse(new Iced(new Still.Lying(new Spot(0, 0, 0), List.of(sloping)), 50, true).bears());
        assertTrue(new Iced(shallow, 50, true).bears());
        assertFalse(new Iced(shallow, 4, true).bears());
    }
}
