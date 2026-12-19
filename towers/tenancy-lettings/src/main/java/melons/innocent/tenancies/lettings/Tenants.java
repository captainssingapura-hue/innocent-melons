package melons.innocent.tenancies.lettings;

import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Path;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.walk.Stand;

import java.util.List;

/**
 * Every tenancy a set-up lets, worked out, and they as whoever stands, draws and walks things has them: one stand of
 * all of them, each drawn and met where the scene sets it, which is in its building.
 *
 * @param all   each tenancy, as it is let
 * @param stand all of them as things that stand
 */
public record Tenants(List<Tenanted> all, Stand stand) {

    public Tenants {
        all = List.copyOf(all);
    }

    /** Each tenancy set in {@code changes} in its building, where its frame lies in the building's. */
    public Changes into(final Changes changes) {
        Changes now = changes;
        for (final Matrix.Stood one : stand.matrix().stood()) {
            final Tenanted tenanted = all.stream().filter(it -> it.tenancy().equals(one.existence())).findFirst()
                    .orElseThrow();
            now = now.set(tenanted.letting().address(), new Let(tenanted.room(), stand, one).umbrella(),
                    new Path(tenanted.letting().host()), tenanted.frame());
        }
        return now;
    }
}
