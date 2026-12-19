package melons.innocent.grounds.roads;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * A groundwork as it is written down, a line to each thing said of it: which section it is {@code under}, the bed
 * {@code across} from left to right at each place along it, how its sides are {@code dug} and {@code banked}, each so
 * steep and so far out, and its {@code foot}. This is the specification; what found it is not.
 */
public record BedText() {

    public Bed read(final String text) {
        Optional<String> name = Optional.empty();
        final List<Bed.Cross> crosses = new ArrayList<>();
        Optional<Bed.Side> dug = Optional.empty();
        Optional<Bed.Side> banked = Optional.empty();
        Optional<Double> foot = Optional.empty();
        for (final String line : text.lines().filter(one -> !one.isBlank() && !one.startsWith("#")).toList()) {
            final String[] said = line.trim().split("\\s+", 2);
            switch (said[0]) {
                case "under" -> name = Optional.of(said[1]);
                case "across" -> crosses.add(cross(told(said[1], 6)));
                case "dug" -> dug = Optional.of(side(told(said[1], 2)));
                case "banked" -> banked = Optional.of(side(told(said[1], 2)));
                case "foot" -> foot = Optional.of(told(said[1], 1)[0]);
                default -> throw new IllegalArgumentException("not said of a groundwork: " + line);
            }
        }
        return new Bed(name.orElseThrow(), crosses, dug.orElseThrow(), banked.orElseThrow(), foot.orElseThrow());
    }

    private double[] told(final String said, final int many) {
        final String[] parts = said.split("\\s+");
        if (parts.length != many) {
            throw new IllegalArgumentException(many + " numbers, and not: " + said);
        }
        final double[] told = new double[many];
        for (int k = 0; k < many; k++) {
            told[k] = Double.parseDouble(parts[k]);
        }
        return told;
    }

    private Bed.Cross cross(final double[] told) {
        return new Bed.Cross(new Bed.Place(told[0], told[1], told[2]), new Bed.Place(told[3], told[4], told[5]));
    }

    private Bed.Side side(final double[] told) {
        return new Bed.Side(told[0], told[1]);
    }

    /** {@code bed} as it is written, {@code said} of it first. */
    public String text(final Bed bed, final String said) {
        final StringBuilder text = new StringBuilder("# " + said + "\nunder " + bed.name() + "\n");
        for (final Bed.Cross cross : bed.crosses()) {
            text.append(String.format(Locale.ROOT, "across %.3f %.3f %.3f  %.3f %.3f %.3f\n", cross.left().x(), cross
                    .left().z(), cross.left().up(), cross.right().x(), cross.right().z(), cross.right().up()));
        }
        text.append(String.format(Locale.ROOT, "dug %.3f %.1f\nbanked %.3f %.1f\nfoot %.1f\n", bed.dug().steep(), bed
                .dug().out(), bed.banked().steep(), bed.banked().out(), bed.foot()));
        return text.toString();
    }
}
