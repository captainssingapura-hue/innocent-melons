package melons.innocent.towers.walk;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Standable;
import melons.innocent.towers.core.Tower;

import java.util.List;
import java.util.Map;

/**
 * One thing that stands, of some kind, by itself and as is usual with its kind: what the catalogue has of it.
 *
 * @param kind the kind
 */
public record StoodAlone(Standable kind) {

    /** {@code entry}, and with it its faces and its solid. */
    public Entry in(final Entry entry) {
        return entry.giving(Gives.PARTS, Faces.class, this::faces).giving(Gives.SOLID, Umbrella.class, this::umbrella);
    }

    private Matrix.Stood one() {
        return new Matrix.Stood(kind.existence("the one", Map.of()), "alone", "as is usual", 0, 0);
    }

    private Stand stand(final Matrix.Stood one) {
        return new Stand(kind, new Matrix(new Tower(), List.of(one)));
    }

    private Faces faces() {
        final Matrix.Stood one = one();
        return stand(one).faces(one);
    }

    /** It as an umbrella object. */
    public Umbrella umbrella() {
        final Matrix.Stood one = one();
        return stand(one).umbrella(one);
    }
}
