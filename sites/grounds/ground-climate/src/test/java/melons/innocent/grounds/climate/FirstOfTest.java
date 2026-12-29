package melons.innocent.grounds.climate;

import melons.innocent.core.attributes.Told;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FirstOfTest {

    private final Here here = new Here();
    private final FirstOf first = new FirstOf(List.of(here.said(), here.byGlobe()));
    private final Month one = new Month(1);
    private final Month other = new Month(2);

    private Object of(final Perhaps... all) {
        return first.computed(new Told(List.of(List.of(all))));
    }

    @Test
    void theFirstThatThereIsHasItsWay() {
        assertEquals(one, of(new Perhaps(one), new Perhaps(other)));
        assertEquals(one, of(new Perhaps(one), new Perhaps()));
        assertEquals(other, of(new Perhaps(), new Perhaps(other)));
    }

    @Test
    void whereThereIsNoneItSaysSo() {
        assertEquals("there is none of [the climate as said of a place, the climate by the globe of a place]",
                assertThrows(IllegalArgumentException.class, () -> of(new Perhaps(), new Perhaps())).getMessage());
        assertThrows(IllegalArgumentException.class, () -> new FirstOf(List.of()));
    }

    @Test
    void allOfThemAreRead() {
        assertEquals(List.of(here.said(), here.byGlobe()), first.stages().getFirst().asks(here.id(), new Told())
                .stream().map(ask -> ask.what()).toList());
    }
}
