package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;
import melons.innocent.vehiclelab.drawn.Coats;
import melons.innocent.vehiclelab.forms.Coat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * A machine on the card with what moves as one and is finished alike made one mesh: a car's body is then a draw for
 * each of its finishes and no longer one for each of its two hundred parts. It looks as it does part by part.
 */
final class Joined implements AutoCloseable {

    /** What lies together: one of its parts, which moves as they all do; the mesh of them all; and their finish. */
    private record Piece(PartAt one, Shaped form, Coat coat) {
    }

    /** What tells those that lie together from the others: how they move, pose by pose, and their finish. */
    private record Alike(List<Double> moves, Coat coat) {
    }

    private final List<Piece> pieces = new ArrayList<>();
    private final Coats coats;

    /** {@code built}, finished as {@code shown} has it, on {@code card}: what lies alike in all the poses is one. */
    Joined(final Card card, final Laid laid, final Assembled built, final OnShow shown,
           final List<Function<PartAt, Mat4>> poses) {
        final Map<Alike, List<PartAt>> alike = new LinkedHashMap<>();
        built.placed().keySet().stream().filter(part -> !shown.hidden().contains(part.part().group())).forEach(part -> {
            final List<Double> moves = poses.stream().flatMap(pose -> cells(pose.apply(part)).stream()).toList();
            alike.computeIfAbsent(new Alike(moves, shown.coat(part.part())), any -> new ArrayList<>()).add(part);
        });
        coats = new Coats(card, laid);
        try {
            alike.forEach((as, parts) -> pieces.add(new Piece(parts.getFirst(), new Shaped(card, laid, new Merged(parts
                    .stream().map(part -> new Merged.Placed(part.shape().form(), new Mat4(built.placed().get(part))))
                    .toList()).mesh()), as.coat())));
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    private List<Double> cells(final Mat4 of) {
        final List<Double> cells = new ArrayList<>();
        for (int row = 0; row < 4; row++) {
            for (int column = 0; column < 4; column++) {
                cells.add(of.at(row, column) + 0.0);
            }
        }
        return cells;
    }

    /** How many draws it is. */
    int count() {
        return pieces.size();
    }

    /** All of it, carried {@code by}, each part first moved as {@code each} says; what is seen through last. */
    void drawn(final Pass pass, final Camera camera, final Mat4 by, final Function<PartAt, Mat4> each) {
        for (final boolean clear : new boolean[] {false, true}) {
            for (final Piece piece : pieces) {
                if (coats.seenThrough(piece.coat()) == clear) {
                    coats.drawn(pass, piece.form(), by.times(each.apply(piece.one())), camera, piece.coat());
                }
            }
        }
    }

    @Override
    public void close() {
        pieces.forEach(piece -> piece.form().close());
        pieces.clear();
        coats.close();
    }
}
