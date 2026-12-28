package melons.innocent.earth.regions;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Regions kept from before are used as long as the rules they were found by are said to be the same. When this fails
 * because regions are found otherwise now, {@link Mark#RULES} is to be one more, and what is found is to be put here.
 */
class MarkTest {

    @Test
    void otherRulesHaveAnotherNumber() {
        final Made made = new Made();
        final OnLand land = new OnLand(made.study(), made);
        final long corners = land.study().borders().stream().mapToLong(border -> border.line().size()).sum();
        assertEquals("rules 1: 32 corners, -1421430486", "rules " + Mark.RULES + ": " + corners + " corners, " + Arrays
                .hashCode(land.cells().of()));
    }
}
