package melons.innocent.powertrain.petrol.running;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import melons.innocent.sound.core.Spectrum;

/**
 * The lines of a spectrum: its bins that stand over both neighbours within so many hertz either way, strongest first.
 *
 * @param spectrum what the lines are of
 */
record Peaks(Spectrum spectrum) {

    /** How far either way a line must stand over every bin, in hertz. */
    private static final double APART = 8;

    /** The {@code most} strongest lines between {@code from} and {@code to} hertz, as bins, strongest first. */
    List<Integer> strongest(final double from, final double to, final int most) {
        final double[] s = spectrum.strengths();
        final int reach = Math.max(1, (int) Math.round(APART / spectrum.apart()));
        final List<Integer> found = new ArrayList<>();
        for (int k = spectrum.bin(from); k <= spectrum.bin(to); k++) {
            boolean over = true;
            for (int j = Math.max(0, k - reach); j <= Math.min(s.length - 1, k + reach) && over; j++) {
                over = j == k || s[j] < s[k];
            }
            if (over) {
                found.add(k);
            }
        }
        found.sort(Comparator.comparingDouble((Integer k) -> s[k]).reversed());
        return List.copyOf(found.subList(0, Math.min(most, found.size())));
    }
}
