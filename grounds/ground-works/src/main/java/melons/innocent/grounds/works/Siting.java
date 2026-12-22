package melons.innocent.grounds.works;

import melons.innocent.core.attributes.Kind;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.towers.core.Generic;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Where buildings come to stand on a land: each on the plot it is asked to stand on, at the level it is asked to or the
 * mean of the land under it, those of each kind together as one stand.
 *
 * @param natural the land as it lies
 * @param kinds   the kinds of building there may be
 * @param asked   each building, as it is asked to stand
 */
record Siting(Relief natural, List<Generic> kinds, List<Sited.Asked> asked) {

    /** How far apart the land is looked at under a building, to find the level its foot is put at. */
    private static final double LOOKED = 250;

    /** A stand for each kind there is a building of, in the order the kinds are said. */
    Map<Kind, Stand> stands() {
        final Map<Kind, Stand> made = new LinkedHashMap<>();
        for (final Generic kind : kinds) {
            final List<Matrix.Stood> stood = asked.stream().filter(one -> one.building().id().kind().equals(
                    kind.kind())).map(one -> new Matrix.Stood(one.building(), "sited", one.said(), one.across(),
                    one.along())).toList();
            if (!stood.isEmpty()) {
                // a matrix keeps a tower for rows of its own, which these are not
                made.put(kind.kind(), new Stand(kind, new Matrix(kind instanceof Tower tower ? tower : new Tower(),
                        stood)));
            }
        }
        asked.stream().filter(one -> !made.containsKey(one.building().id().kind())).findFirst().ifPresent(one -> {
            throw new IllegalArgumentException(one.building().id() + " is of no kind said to be sited");
        });
        return made;
    }

    /** Each building's plot, {@code stands} being the buildings of each kind. */
    List<Sited.Plot> plots(final Map<Kind, Stand> stands) {
        final List<Sited.Plot> found = new ArrayList<>();
        for (final Sited.Asked one : asked) {
            final Stand stand = stands.get(one.building().id().kind());
            final Matrix.Stood stood = stand.matrix().stood().stream().filter(it -> it.existence().equals(
                    one.building())).findFirst().orElseThrow();
            final Skeleton frame = stand.skeleton(stood);
            final Site unlevelled = new Site(stood.across(), stood.along(), 0, one.facing());
            final Site site = new Site(stood.across(), stood.along(), one.level().orElseGet(() -> level(unlevelled,
                    frame)), one.facing());
            found.add(new Sited.Plot(stood, site, one.filled()));
        }
        return List.copyOf(found);
    }

    /** The level a building's foot is put at: the mean of the land as it lies under it, as it faces. */
    private double level(final Site site, final Skeleton frame) {
        double sum = 0;
        int count = 0;
        for (double x = -frame.wide(); x <= frame.wide(); x += LOOKED) {
            for (double z = -frame.deep(); z <= frame.deep(); z += LOOKED) {
                final Spot under = site.onLand(x, z);
                sum += natural.natural(under.across(), under.along());
                count++;
            }
        }
        return Math.rint(sum / count);
    }
}
