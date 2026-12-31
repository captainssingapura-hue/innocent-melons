package melons.innocent.grounds.kept;

import melons.innocent.grounds.leaves.Figures;

/** How exactly the figures of a grid are written down, and so which whole numbers stand for them. */
enum Exactness {

    /** Every figure as it is, by its own bits: the nearer two figures are, the nearer their bits. */
    EXACT {
        @Override
        int number(final float figure) {
            return Float.floatToIntBits(figure);
        }

        @Override
        float figure(final int number) {
            return Float.intBitsToFloat(number);
        }
    },
    /** Whole centimetres, a third as large: no other figure can be written so. */
    CENTIMETRES {
        @Override
        int number(final float figure) {
            final int whole = Math.round(figure);
            if (Float.compare(whole, figure) != 0) {
                throw new IllegalArgumentException(figure + " is not a whole centimetre");
            }
            return whole;
        }

        @Override
        float figure(final int number) {
            return number;
        }
    };

    abstract int number(float figure);

    abstract float figure(int number);

    int[] numbers(final Figures figures) {
        final int[] numbers = new int[figures.count()];
        for (int at = 0; at < numbers.length; at++) {
            numbers[at] = number(figures.at(at));
        }
        return numbers;
    }

    Figures figures(final int[] numbers) {
        final float[] figures = new float[numbers.length];
        for (int at = 0; at < figures.length; at++) {
            figures[at] = figure(numbers[at]);
        }
        return new Figures(figures);
    }
}
