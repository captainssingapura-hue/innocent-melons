package melons.innocent.grounds.roads.listed;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.StringTokenizer;

/**
 * What is said of a groundwork, line by line, with piers that stand evenly told together: how many they are, the first
 * and the last. Told one by one again each is as it was, to the last figure that is written of it; those of which that
 * is not so are left as they are.
 *
 * @param lines what is said
 */
record Piers(List<String> lines) implements Scalar {

    private static final String PIER = "pier ";
    private static final String PIERS = "piers ";
    private static final String TO = " to ";

    /** How finely each figure of a pier is written: how far along, how wide and thick, how far down, its spread. */
    private static final int[] PLACES = {1, 2, 2, 1, 4};

    /** Fewer than so many are told as briefly one by one. */
    private static final int FEW = 3;

    List<String> together() {
        final List<String> told = new ArrayList<>();
        int k = 0;
        while (k < lines.size()) {
            int last = k;
            if (lines.get(k).startsWith(PIER)) {
                last = lines.size() - 1;
                while (last > k && !(lines.get(last).startsWith(PIER) && between(last - k + 1, lines.get(k), lines.get(
                        last)).equals(lines.subList(k, last + 1)))) {
                    last--;
                }
            }
            if (last - k + 1 < FEW) {
                told.add(lines.get(k));
                k++;
            } else {
                told.add(PIERS + (last - k + 1) + " " + lines.get(k).substring(PIER.length()) + TO + lines.get(last)
                        .substring(PIER.length()));
                k = last + 1;
            }
        }
        return told;
    }

    List<String> each() {
        final List<String> each = new ArrayList<>();
        for (final String line : lines) {
            if (line.startsWith(PIERS)) {
                final int from = line.indexOf(' ', PIERS.length());
                final int to = line.indexOf(TO);
                each.addAll(between(Integer.parseInt(line.substring(PIERS.length(), from)), PIER + line.substring(from
                        + 1, to), PIER + line.substring(to + TO.length())));
            } else {
                each.add(line);
            }
        }
        return each;
    }

    /** So many piers, evenly from the one to the other. */
    private List<String> between(final int many, final String first, final String last) {
        final double[] one = figures(first);
        final double[] other = figures(last);
        final List<String> all = new ArrayList<>();
        for (int k = 0; k < many; k++) {
            final StringBuilder pier = new StringBuilder(PIER.strip());
            for (int figure = 0; figure < PLACES.length; figure++) {
                pier.append(' ').append(String.format(Locale.ROOT, "%." + PLACES[figure] + "f", one[figure]
                        + (other[figure] - one[figure]) * k / Math.max(1, many - 1)));
            }
            all.add(pier.toString());
        }
        return all;
    }

    private double[] figures(final String pier) {
        final StringTokenizer words = new StringTokenizer(pier.substring(PIER.length()));
        final double[] figures = new double[PLACES.length];
        for (int k = 0; k < figures.length; k++) {
            figures[k] = Double.parseDouble(words.nextToken());
        }
        return figures;
    }
}
