package melons.innocent.earth.regions;

import java.util.Arrays;

/** Cells waiting their turn, each with a number: the one with the lowest is next. */
final class Lowest {

    private double[] numbers = new double[1_024];
    private int[] cells = new int[1_024];
    private int many;

    boolean isEmpty() {
        return many == 0;
    }

    void add(final double number, final int cell) {
        if (many == cells.length) {
            numbers = Arrays.copyOf(numbers, 2 * many);
            cells = Arrays.copyOf(cells, 2 * many);
        }
        int at = many++;
        while (at > 0 && numbers[(at - 1) / 2] > number) {
            put(at, (at - 1) / 2);
            at = (at - 1) / 2;
        }
        numbers[at] = number;
        cells[at] = cell;
    }

    /** The number of the next. */
    double number() {
        return numbers[0];
    }

    /** The next, which waits no longer. */
    int next() {
        final int next = cells[0];
        many--;
        final double number = numbers[many];
        final int cell = cells[many];
        int at = 0;
        while (2 * at + 1 < many) {
            int under = 2 * at + 1;
            if (under + 1 < many && numbers[under + 1] < numbers[under]) {
                under++;
            }
            if (numbers[under] >= number) {
                break;
            }
            put(at, under);
            at = under;
        }
        numbers[at] = number;
        cells[at] = cell;
        return next;
    }

    private void put(final int at, final int from) {
        numbers[at] = numbers[from];
        cells[at] = cells[from];
    }
}
