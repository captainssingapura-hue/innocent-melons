package melons.innocent.figures.drawn;

import com.example.fxsuite.life.body.Paint;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.vulkan.lineup.Paintwork;

/**
 * What a figure's pieces are drawn in, where its limbs may differ from its body: a paintwork for the pieces of its
 * trunk, its neck and its head, and another for those of its arms and its legs, hands and feet with them. So a
 * figure may have a gold body on titanium limbs, which one paintwork, a coat to each kind of piece wherever it is,
 * cannot say.
 *
 * @param body  what the pieces of its trunk, neck and head are drawn in
 * @param limbs what the pieces of its arms and legs are drawn in
 */
public record Suit(Paintwork body, Paintwork limbs) {

    /** One paintwork all over. */
    public Suit(final Paintwork all) {
        this(all, all);
    }

    /** What a piece of {@code paint} on {@code part} is drawn in. */
    public Paintwork.Coat of(final Part part, final Paint paint) {
        return (limb(part) ? limbs : body).of(paint);
    }

    /** Whether {@code part} is of an arm or a leg. */
    private boolean limb(final Part part) {
        return switch (part) {
            case PELVIS, ABDOMEN, CHEST, NECK, HEAD, RIGHT_GIRDLE, LEFT_GIRDLE -> false;
            default -> true;
        };
    }
}
