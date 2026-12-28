package melons.innocent.earth.regions.text;

import melons.innocent.earth.regions.Cells;

import java.util.List;

/**
 * What is beside a region, in words.
 *
 * @param names what the regions are called
 */
record Beside(List<String> names) {

    private static final String SEA = "the sea";
    private static final String NOBODY = "no region";

    Beside {
        names = List.copyOf(names);
        if (names.contains(SEA) || names.contains(NOBODY)) {
            throw new IllegalArgumentException("a region cannot be called that: " + names);
        }
    }

    /** That in words. */
    String said(final int beside) {
        if (beside == Cells.SEA) {
            return SEA;
        }
        return beside == 0 ? NOBODY : names.get(beside - 1);
    }

    /** What words say is beside. */
    int of(final String said) {
        if (said.equals(SEA)) {
            return Cells.SEA;
        }
        if (said.equals(NOBODY)) {
            return 0;
        }
        final int region = names.indexOf(said);
        if (region < 0) {
            throw new IllegalArgumentException("no region of this study is called " + said);
        }
        return region + 1;
    }
}
