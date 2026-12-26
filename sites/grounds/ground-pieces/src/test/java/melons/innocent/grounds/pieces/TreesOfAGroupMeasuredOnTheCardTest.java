package melons.innocent.grounds.pieces;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.bench.Viewing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Spent;
import com.example.fxsuite.vulkan.device.Standing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Opened;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * What the trees of the wooded hill and the eight pieces round it cost, one by one and baked, in a game's window: the
 * group with its trees beside the same without any. Run only where asked for, with {@code -Dbench.measure=true}.
 */
class TreesOfAGroupMeasuredOnTheCardTest {

    private static final int TIMED = 40;

    @Test
    void theGroupWithItsTreesOneByOneAndBakedAndWithNone() {
        Assumptions.assumeTrue(Boolean.getBoolean("bench.measure"), "run with -Dbench.measure=true");
        for (int time = 0; time < 2; time++) {
            said("real", Set.of(Has.TREES));
            said("baked", Set.of(Has.TREES));
            said("real", Set.of());
        }
    }

    private void said(final String form, final Set<Has> has) {
        final Siblings all = new Siblings(new Piece(Cutting.HILL, 250, has), 1);
        final Map<Siblings.At, Opened> opened = all.opened();
        final Relief land = opened.get(new Siblings.At(0, 0)).composed().sited().relief();
        final long trees = opened.values().stream().map(one -> one.composed().sited().relief()).mapToLong(one -> one
                .heights().orElseThrow().grown(one::high).stream().filter(tree -> tree.sort().tree()).count()).sum();
        final Alike alike = new Alike(new OnScreen(250, 13), 4_000, new Pixel());
        final Asked asked = new Asked(1, true, new Asked.Sun(48, 232));
        asked.brightness(new Asked.Brightness(true, true, 0, 0.02));
        try (Card card = new Card(); Canvas canvas = card.canvas(3_840, 2_080)) {
            final Laid laid = new Laid().asking(card.rays());
            final List<Place> places = new ArrayList<>();
            final List<Joined.Part> parts = opened.entrySet().stream().map(one -> {
                places.add(new Techniques().named(form).place(one.getValue(), card, laid));
                return new Joined.Part(places.getLast(), all.stands(one.getKey()), null);
            }).toList();
            final Joined group = new Joined(parts);
            try (Viewing viewing = new Viewing(card, laid, asked); Standing stood = card.standing()) {
                System.out.printf(Locale.ENGLISH, "GROUP %s, %,d trees, %.0f MB%n", form, trees, card.memory()
                        .carded());
                for (final int which : new int[] {0, 2, 4}) {
                    final Camera seen = alike.all().get(which).camera(land, alike, 180, canvas.height(), 1);
                    asked.shadowed(false);
                    System.out.printf("GROUP    view %d, no shadows: %s%n", which, viewing.timed(card, canvas, group,
                            seen).said());
                    asked.shadowed(true);
                    System.out.printf("GROUP    view %d, rays: %s%n", which, viewing.timed(card, canvas, group, seen)
                            .said());
                    card.spent();
                    final long began = System.nanoTime();
                    for (int time = 0; time < TIMED; time++) {
                        stood.stood(pass -> group.drawn(pass, seen));
                    }
                    final double each = (System.nanoTime() - began) / 1e6 / TIMED;
                    final Spent spent = card.spent();
                    System.out.printf(Locale.ENGLISH, "GROUP      gathering alone %.2f ms, %,d things, the card %.2f%n",
                            each, stood.count(), spent.done() / TIMED);
                }
            } finally {
                places.forEach(Place::close);
            }
        }
    }
}
