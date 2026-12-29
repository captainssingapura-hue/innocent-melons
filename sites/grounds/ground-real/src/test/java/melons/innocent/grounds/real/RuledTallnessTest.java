package melons.innocent.grounds.real;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** How tall trees are by the rule, on land as high as it is far east, where they end 3,300 m over the sea. */
class RuledTallnessTest {

    private final RuledTallness ruled = new RuledTallness(3_300, (east, north) -> east);

    private double at(final double high) {
        return ruled.metres(high, 0).orElseThrow();
    }

    @Test
    void theyAreGrownWellUnderWhereTheyEndAndLowThereAndOverIt() {
        assertEquals(16, at(500));
        assertEquals(16, at(2_500));
        assertEquals(10, at(2_900), 1e-9);
        assertEquals(4, at(3_300));
        assertEquals(4, at(3_700));
    }
}
