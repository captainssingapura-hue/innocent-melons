package melons.innocent.grounds.pieces;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Growing;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.villages.Village;
import melons.innocent.grounds.walk.GrowthFormed;
import melons.innocent.grounds.works.Opened;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * How high what stands on a piece is, in metres: each tree and each house from its foot to its top, or where there is
 * neither, each patch of what grows low; and how much the land itself rises, from its lowest to its highest.
 *
 * @param mean    how high they are on the mean, each counting as one; nothing, where nothing stands
 * @param tallest how high the tallest is
 * @param many    how many there are
 * @param rises   how much the land rises
 */
public record Standing(double mean, double tallest, int many, double rises) {

    private static final double METRE = 100;
    private static final double LOOKED = 500;

    /** What stands on {@code piece}. */
    public Standing(final Opened piece) {
        final Relief land = piece.composed().sited().relief();
        final List<Double> all = new Tops(land, piece).all();
        this(all.stream().mapToDouble(Double::doubleValue).average().orElse(0) / METRE, all.stream().mapToDouble(
                Double::doubleValue).max().orElse(0) / METRE, all.size(), new Rise(land).metres());
    }

    /** How high each thing is, in centimetres. */
    private record Tops(Relief land, Opened piece) {

        List<Double> all() {
            final Map<Growing, Double> sorts = new EnumMap<>(Growing.class);
            for (final Growing sort : Growing.values()) {
                sorts.put(sort, new GrowthFormed().of(sort).stream().flatMap(part -> part.mesh().points().stream())
                        .mapToDouble(Vec3::y).max().orElse(0));
            }
            final Map<Boolean, List<Double>> grown = land.heights().orElseThrow().grown(land::high).stream().collect(
                    Collectors.partitioningBy(one -> one.sort().tree(), Collectors.mapping(one -> sorts.get(one.sort())
                            * one.sized(), Collectors.toList())));
            final List<Double> all = new ArrayList<>(grown.get(true));
            piece.besides().stream().filter(Village.class::isInstance).map(Village.class::cast).map(Village::homes)
                    .forEach(homes -> homes.all().forEach(home -> all.add(homes.kinds().high(home.kind()))));
            return all.isEmpty() ? grown.get(false) : all;
        }
    }

    private record Rise(Relief land) {

        double metres() {
            double least = Double.MAX_VALUE;
            double most = -Double.MAX_VALUE;
            for (double x = -land.side() / 2; x <= land.side() / 2; x += LOOKED) {
                for (double z = -land.deep() / 2; z <= land.deep() / 2; z += LOOKED) {
                    least = Math.min(least, land.high(x, z));
                    most = Math.max(most, land.high(x, z));
                }
            }
            return (most - least) / METRE;
        }
    }
}
