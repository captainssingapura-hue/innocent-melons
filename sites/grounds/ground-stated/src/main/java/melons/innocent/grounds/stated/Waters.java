package melons.innocent.grounds.stated;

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
import melons.innocent.grounds.core.Still;
import melons.innocent.grounds.walk.WaterFormed;

import java.util.List;
import java.util.Optional;

/** Water on the card: all the sheets of one part of a land's, seen through, as one thing. */
final class Waters implements Drawn {

    /** Water formed and not yet on the card: how many waters it is, and its sheets lain together. */
    record Formed(int waters, Whole.Prepared prepared) {

        /** The sheets of {@code all}, in the look {@code water}. No card is asked. */
        Formed(final List<Still.Lying> all, final Looked water) {
            this(all.size(), new Whole.Prepared(all.stream().map(one -> new Whole.Piece(water, new Vec3(1, 1, 1),
                    new WaterFormed(one).mesh(), new Mat4(new Vec3(one.middle().across(), one.middle().up(), one.middle()
                    .along())))).toList()));
        }

        /** A sea's top, so high over the land's base. */
        Formed(final Mesh sheet, final double level, final Looked water) {
            this(1, new Whole.Prepared(List.of(new Whole.Piece(water, new Vec3(1, 1, 1), sheet, new Mat4(new Vec3(0,
                    level, 0))))));
        }
    }

    private final String said;
    private final Optional<Whole> whole;
    private final Copies copies;

    /** {@code formed} on the card, said to be of {@code what}. */
    Waters(final Card card, final Laid laid, final Formed formed, final String what) {
        this.said = what;
        this.whole = formed.prepared().triangles() == 0 ? Optional.empty() : Optional.of(new Whole(card, laid, formed
                .prepared(), false));
        this.copies = card.copies(laid, 1).filled(List.of(laid.copied(new Mat4())));
    }

    @Override
    public String said() {
        return said;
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
