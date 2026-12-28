package melons.innocent.parts.core;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Which parts of a platform, put together, take up the same room though nothing joins them: so what is fitted into what
 * carries it, a pin in its eye, is no matter, and one pipe through another is. A pair on the left is not said where it
 * is the mirror of one on the right.
 *
 * @param platform the platform, how its parts are joined
 * @param built    it put together
 * @param apart    how far apart the places looked at are, in centimetres
 */
public record Overlapping(Platform platform, Assembled built, double apart) {

    /** Two parts in each other, and by how many cubic centimetres. */
    public record Pair(PartAt one, PartAt other, double volume) {
    }

    /** A part and its form where it stands. */
    private record Standing(PartAt part, Mesh form) {
    }

    /** Every such pair that shares more than {@code least} cubic centimetres, the most first. */
    public List<Pair> found(final double least) {
        final Set<List<String>> joined = new HashSet<>();
        for (final Connection c : platform.connections()) {
            joined.add(List.of(c.carrier().name(), c.carried().name()));
            joined.add(List.of(c.carried().name(), c.carrier().name()));
        }
        final List<Standing> all = built.placed().entrySet().parallelStream().map(e -> new Standing(e.getKey(),
                new Merged(List.of(new Merged.Placed(e.getKey().shape().form(), new Mat4(e.getValue())))).mesh()))
                .sorted(Comparator.comparing(s -> s.part().said())).toList();
        final List<Pair> found = new ArrayList<>(IntStream.range(0, all.size()).parallel().boxed()
                .flatMap(i -> all.subList(i + 1, all.size()).stream().filter(o -> asked(all.get(i).part(), o.part(),
                        joined)).map(o -> new Pair(all.get(i).part(), o.part(), new Shared(all.get(i).form(), o.form(),
                        apart).volume()))).filter(p -> p.volume() > least).toList());
        found.sort(Comparator.comparingDouble(Pair::volume).reversed());
        return found;
    }

    /** Whether two parts are to be looked at: not joined to each other, and not both on the left. */
    private boolean asked(final PartAt one, final PartAt other, final Set<List<String>> joined) {
        return !(one.side() == Side.LEFT && other.side() == Side.LEFT)
                && !joined.contains(List.of(one.part().name(), other.part().name()));
    }
}
