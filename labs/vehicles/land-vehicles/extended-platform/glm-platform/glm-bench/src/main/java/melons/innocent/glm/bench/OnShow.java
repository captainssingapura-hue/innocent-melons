package melons.innocent.glm.bench;

import melons.innocent.glm.model.Finishes;
import melons.innocent.glm.model.MadeOf;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Coat;

import java.util.Map;
import java.util.Set;

/**
 * What the bench shows, as its window said it last: each part in what {@code finishes} says, those of the groups in
 * {@code hidden} not shown, and every part made of what {@code madeOf} says, its bare parts seen so. To begin with
 * every group shown, each as such parts come, made as designed.
 *
 * @param finishes what each group's coated parts are coated in, and any part that has a coat of its own
 * @param hidden   the groups not shown
 * @param madeOf   what the parts are made of
 */
public record OnShow(Finishes finishes, Set<Group> hidden, MadeOf madeOf) {

    public OnShow {
        hidden = Set.copyOf(hidden);
        if (madeOf == null) {
            throw new IllegalArgumentException("the parts made of something");
        }
    }

    /** Every group shown, each in its finish to begin with ({@link Finishes}), made as designed. */
    public OnShow() {
        this(new Finishes(), Set.of(), new MadeOf());
    }

    /** What each group's coated parts are coated in. */
    public Map<Group, Coat> coats() {
        return finishes.coats();
    }

    /** What {@code part} is seen in. */
    public Coat coat(final Part part) {
        return finishes.of(part, madeOf);
    }
}
