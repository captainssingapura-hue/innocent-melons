package melons.innocent.grounds.works.earth;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Whether all that is built and the groundworks match, each taken together as a route: every metre of what is built is
 * supported, and by one groundwork. Which is how many of the one go to how many of the other does not matter. It is
 * told from the specifications alone, and nothing of the land is asked.
 *
 * @param built how long each thing that is built is, by its name, in metres
 * @param works the groundworks
 */
public record Matching(Map<String, Double> built, List<Earthwork> works) {

    /** How far a part may end from where the next begins, and still meet it, in metres. */
    private static final double SAME = 0.002;

    /** What is wrong, in words: something supported that there is not, or supported twice. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        for (final Earthwork work : works) {
            for (final Earthwork.Part part : work.supports()) {
                final Double length = built.get(part.of());
                if (length == null) {
                    problems.add(work.name() + " supports " + part.of() + ", which there is not");
                } else if (part.to() > length + SAME) {
                    problems.add(String.format("%s supports %s, which is only %.0f m long", work.name(), part.name(),
                            length));
                }
            }
        }
        for (final String of : built.keySet().stream().sorted().toList()) {
            final List<Earthwork.Part> parts = parts(of);
            for (int k = 1; k < parts.size(); k++) {
                if (parts.get(k).from() < parts.get(k - 1).to() - SAME) {
                    problems.add(String.format("%s is supported twice from %.0f m on", of, parts.get(k).from()));
                }
            }
        }
        return problems;
    }

    /** What is built that nothing supports yet, in order: no fault, while a map is being built bit by bit. */
    public List<Earthwork.Part> missing() {
        final List<Earthwork.Part> missing = new ArrayList<>();
        for (final String of : built.keySet().stream().sorted().toList()) {
            double so = 0;
            for (final Earthwork.Part part : parts(of)) {
                if (part.from() > so + SAME) {
                    missing.add(new Earthwork.Part(of, so, part.from()));
                }
                so = Math.max(so, part.to());
            }
            if (so < built.get(of) - SAME) {
                missing.add(new Earthwork.Part(of, so, built.get(of)));
            }
        }
        return missing;
    }

    /** The parts of something that are supported, in order along it. */
    private List<Earthwork.Part> parts(final String of) {
        return works.stream().flatMap(work -> work.supports().stream()).filter(part -> part.of().equals(of)).sorted(
                Comparator.comparingDouble(Earthwork.Part::from)).toList();
    }
}
