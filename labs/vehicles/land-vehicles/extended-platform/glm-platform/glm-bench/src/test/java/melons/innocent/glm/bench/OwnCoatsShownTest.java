package melons.innocent.glm.bench;

import melons.innocent.glm.model.MadeOf;
import melons.innocent.glm.model.Santana;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Part;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/** A part with a coat of its own is shown in that and not in its group's: the retro saloon's seats in their cloth. */
class OwnCoatsShownTest {

    @Test
    void theSaloonsSeatsInTheirCloth() {
        final Santana car = new Santana();
        final OnShow shown = new OnShow(car.finishes(), Set.of(), new MadeOf());
        final List<Part> cushions = new Assembly(car.platform(null).platform()).assembled().placed().keySet().stream()
                .map(p -> p.part()).filter(p -> p.name().endsWith("seat cushion")).distinct().toList();
        assertEquals(2, cushions.stream().map(Part::name).distinct().count());
        for (final Part cushion : cushions) {
            assertEquals(car.finishes().of(cushion, new MadeOf()), shown.coat(cushion));
            assertNotEquals(new OnShow().coat(cushion), shown.coat(cushion), "not as any other part of its group");
        }
    }
}
