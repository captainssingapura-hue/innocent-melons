package melons.innocent.towers.walk;

import melons.innocent.core.aspects.Fit;
import melons.innocent.core.aspects.Needs;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.scene.Boxes;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Tower;

import java.util.ArrayList;
import java.util.List;

/**
 * The matrix of towers as whoever asks of them has it, with no card: each asker is first held against what a tower
 * offers, and refused in words where the two do not fit; then each is told only the aspect it asked for.
 */
record Stand(Tower tower, Matrix matrix, Resolved resolved) {

    Stand() {
        this(new Tower());
    }

    private Stand(final Tower tower) {
        this(tower, new Matrix(tower));
    }

    private Stand(final Tower tower, final Matrix matrix) {
        this(tower, matrix, new Resolver(new Plan(tower.slots()), matrix.existences()).resolved(matrix.stood().stream()
                .flatMap(one -> List.of(new Ask(one.existence().id(), tower.faces()), new Ask(one.existence().id(),
                        tower.boxes())).stream()).toList()));
    }

    /** That a tower gives {@code needs} what it asks for, or why not. */
    void fits(final Needs needs) {
        final Plan plan = new Plan(tower.slots());
        final List<String> problems = new ArrayList<>(plan.problems());
        problems.addAll(new Fit(tower.contracts(), plan).problems(needs, tower.offers()));
        problems.addAll(resolved.problems());
        if (!problems.isEmpty()) {
            throw new IllegalStateException(String.join("; ", problems));
        }
    }

    /** How {@code one}'s faces are laid out. */
    Faces faces(final Matrix.Stood one) {
        return resolved.value(new Ask(one.existence().id(), tower.faces()), Faces.class).orElseThrow();
    }

    /** The boxes {@code one} is inside. */
    Boxes boxes(final Matrix.Stood one) {
        return resolved.value(new Ask(one.existence().id(), tower.boxes()), Boxes.class).orElseThrow();
    }

    /** The first look at what a flight among them meets. */
    CoarseLook look() {
        final CoarseLook look = new CoarseLook();
        fits(look.needs());
        matrix.stood().forEach(one -> look.stood(boxes(one), one.across(), one.along()));
        return look;
    }
}
