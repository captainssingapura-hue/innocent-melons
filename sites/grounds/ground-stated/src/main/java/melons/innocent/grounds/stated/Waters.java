package melons.innocent.grounds.stated;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.walk.WaterFormed;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Water on the card: all the sheets of one part of a land's as one thing, seen through but for what is frozen. */
final class Waters implements Drawn {

    /** Water formed and not yet on the card: the waters it is, a sea being none of them, and their sheets together. */
    record Formed(List<Iced> waters, Whole.Prepared prepared) {

        /** The sheets of {@code all}, each in the look {@code looks} has for what its top is of. No card is asked. */
        Formed(final List<Iced> all, final Map<Material, Looked> looks) {
            this(all, new Whole.Prepared(all.stream().map(one -> new Whole.Piece(looks.get(one.top()), new Vec3(1, 1,
                    1), new WaterFormed(one.water()).mesh(), new Mat4(new Vec3(one.water().middle().across(), one
                    .water().middle().up(), one.water().middle().along())))).toList()));
        }

        /** How many sheets it is, and how many of them are frozen, where any are. */
        String said() {
            final List<Iced> frozen = waters.stream().filter(Iced::frozen).toList();
            final double most = frozen.stream().mapToDouble(Iced::thick).max().orElse(0);
            return waters.size() + " sheets" + (frozen.isEmpty() ? "" : String.format(Locale.ENGLISH, ", %d frozen, up"
                    + " to %.0f cm thick", frozen.size(), most));
        }

        /** A sea's top, so high over the land's base. */
        Formed(final Mesh sheet, final double level, final Looked water) {
            this(List.of(), new Whole.Prepared(List.of(new Whole.Piece(water, new Vec3(1, 1, 1), sheet,
                    new Mat4(new Vec3(0, level, 0))))));
        }
    }

    private final String said;
    private final Formed formed;
    private final Optional<Whole> whole;
    private final Copies copies;

    /** {@code formed} on the card, said to be of {@code what}. */
    Waters(final Card card, final Laid laid, final Formed formed, final String what) {
        this.said = what;
        this.formed = formed;
        this.whole = formed.prepared().triangles() == 0 ? Optional.empty() : Optional.of(new Whole(card, laid, formed
                .prepared(), false));
        this.copies = card.copies(laid, 1).filled(List.of(laid.copied(new Mat4())));
    }

    @Override
    public String said() {
        return said;
    }

    /** Its waters, as they are now. */
    List<Iced> waters() {
        return formed.waters();
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        whole.ifPresent(one -> one.drawn(pass, camera, copies));
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        whole.ifPresent(one -> one.seenThrough(pass, camera, copies));
    }

    @Override
    public void close() {
        whole.ifPresent(Whole::close);
        copies.close();
    }
}
