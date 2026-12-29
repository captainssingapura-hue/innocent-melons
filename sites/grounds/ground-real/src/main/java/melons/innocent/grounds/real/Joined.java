package melons.innocent.grounds.real;

import java.util.ArrayList;
import java.util.List;

/**
 * Lines of a map joined end to end: a long shore is drawn as several, in any order and either way round, each ending on
 * the very spot another begins or ends on.
 *
 * @param runs the lines as they are drawn
 */
record Joined(List<List<MappedWaters.At>> runs) {

    /** As few lines as they make: a closed one for each shore all of whose lines are there. */
    List<List<MappedWaters.At>> all() {
        final List<List<MappedWaters.At>> left = new ArrayList<>(runs.stream().filter(run -> run.size() > 1).toList());
        final List<List<MappedWaters.At>> all = new ArrayList<>();
        while (!left.isEmpty()) {
            final List<MappedWaters.At> line = new ArrayList<>(left.removeFirst());
            boolean more = true;
            while (more && !line.getFirst().equals(line.getLast())) {
                more = lengthened(line, left);
            }
            all.add(line);
        }
        return all;
    }

    /** Puts one of {@code left} on to an end of a line, where one of them goes on from it. */
    private boolean lengthened(final List<MappedWaters.At> line, final List<List<MappedWaters.At>> left) {
        for (final List<MappedWaters.At> run : left) {
            final boolean on = run.getFirst().equals(line.getLast()) || run.getLast().equals(line.getLast());
            if (on || run.getFirst().equals(line.getFirst()) || run.getLast().equals(line.getFirst())) {
                left.remove(run);
                if (on) {
                    final List<MappedWaters.At> next = run.getFirst().equals(line.getLast()) ? run : run.reversed();
                    line.addAll(next.subList(1, next.size()));
                } else {
                    final List<MappedWaters.At> next = run.getLast().equals(line.getFirst()) ? run : run.reversed();
                    line.addAll(0, next.subList(0, next.size() - 1));
                }
                return true;
            }
        }
        return false;
    }
}
