package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.plants.mocks.Guise;
import melons.innocent.plants.mocks.PlantMock;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Snowfall;
import melons.innocent.grounds.core.Woods;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * What grows low about the eye, on any land that knows its woods: grass, flowers, bushes, crops and what stands under
 * trees, a patch at a time. The ground about the eye is taken in squares 100 m each way; what grows in one is worked
 * out on another thread as the eye comes near, put on the card, and let go once the eye is well past. Beyond that the
 * ground's own colour is what is seen. How far off is a slider in the window, or {@code -Dland.low=<metres>}; the
 * smallest things are drawn a part of the way only, being nothing to see further off, and a field nearest the eye is
 * its plants one by one, and beyond that its rows. None of it casts a shadow or
 * is in anybody's way, and under snow there is none.
 */
final class LowGrowth implements AutoCloseable {

    private static final double METRE = 100;
    private static final double MOST = 1_000;
    private static final double USUAL = 500;
    /** How far the smallest things are drawn, as a share of how far the others are. */
    private static final double SMALL = 0.5;
    /** Within how far of the eye a field is seen as its plants, and no longer as its rows. */
    private static final double PLANTS = 60 * METRE;
    /** A square is let go once it is so many times further than what is drawn. */
    private static final double GONE = 1.3;
    /** How many squares are worked out at once, and put on the card in one picture. */
    private static final int AT_ONCE = 8;
    private static final int A_PICTURE = 2;

    private final Card card;
    private final Laid laid;
    private final Looks looks;
    private final TreesFormed formed = new TreesFormed();
    private final Map<Guise, Whole> wholes = new HashMap<>();
    /** The crops with every plant of them by itself, for near by. */
    private final Map<Guise, Whole> fields = new HashMap<>();
    private final Map<LowSquare.At, LowSquare> squares = new HashMap<>();
    private final boolean snowed = new Snowfall().lies();
    private final Dial dial = new Dial("Low plants shown within, metres", 0, MOST, Double.parseDouble(System
            .getProperty("land.low", Double.toString(USUAL))));
    private final ExecutorService worker = Executors.newSingleThreadExecutor(task -> {
        final Thread thread = new Thread(task, "low plants");
        thread.setDaemon(true);
        return thread;
    });
    private Optional<Stacked> land = Optional.empty();
    private boolean settled = true;

    LowGrowth(final Card card, final Laid laid) {
        this.card = card;
        this.laid = laid;
        this.looks = new Looks(card, laid);
    }

    /** Its slider. */
    Dial dial() {
        return dial;
    }

    /** Whether all that is to be seen from where the eye was last is on the card. */
    boolean settled() {
        return settled;
    }

    /**
     * Looked after for a picture from {@code eye} of the land as it is {@code seen}. A square of a land that has since
     * been covered otherwise stays as it was until it is made again.
     */
    void tended(final Vec3 eye, final Sighted seen) {
        final Relief relief = seen.land().relief();
        final Optional<Woods> woods = snowed || seen.tops().isEmpty() ? Optional.empty() : relief.heights().flatMap(
                heights -> heights.woods());
        final double reach = woods.isPresent() ? dial.value() * METRE : 0;
        if (land.isEmpty() || land.get() != seen.land()) {
            land = Optional.of(seen.land());
            squares.values().forEach(LowSquare::stale);
        }
        gone(eye, reach);
        final List<LowSquare> wanted = new ArrayList<>();
        woods.ifPresent(known -> about(eye, reach, relief).forEach(square -> {
            if (square.wanted()) {
                wanted.add(square);
            }
        }));
        // whatever was worked out is put there, though the eye has gone on: else it would be in the way of the next
        squares.values().stream().filter(LowSquare::done).sorted(nearest(eye)).limit(A_PICTURE).toList().forEach(
                square -> square.put(this::copies));
        wanted.sort(nearest(eye));
        int busy = (int) squares.values().stream().filter(LowSquare::busy).count();
        for (final LowSquare square : wanted) {
            if (busy < AT_ONCE && square.idle()) {
                square.begun(worker, () -> placed(square, relief, woods.orElseThrow()));
                busy++;
            }
        }
        settled = wanted.stream().noneMatch(LowSquare::wanted);
    }

    private Comparator<LowSquare> nearest(final Vec3 eye) {
        return Comparator.comparingDouble(square -> square.away(eye));
    }

    /** Lets go of the squares the eye is well past, and of all where nothing is to be seen. */
    private void gone(final Vec3 eye, final double reach) {
        final List<LowSquare> past = squares.values().stream().filter(square -> reach == 0 || square.away(
                eye) > reach * GONE).toList();
        past.forEach(square -> {
            square.close();
            squares.remove(square.at());
        });
    }

    /** The squares any of which is within {@code reach} of the eye, over the ground and up. */
    private List<LowSquare> about(final Vec3 eye, final double reach, final Relief relief) {
        final List<LowSquare> about = new ArrayList<>();
        for (int column = one(eye.x() - reach); column <= one(eye.x() + reach) && reach > 0; column++) {
            for (int row = one(eye.z() - reach); row <= one(eye.z() + reach); row++) {
                final LowSquare square = squares.computeIfAbsent(new LowSquare.At(column, row), at -> new LowSquare(at,
                        relief::high));
                if (square.away(eye) <= reach) {
                    about.add(square);
                }
            }
        }
        return about;
    }

    private int one(final double far) {
        return (int) Math.floor(far / LowSquare.SIZE);
    }

    /** Where every patch of a square lies, by what it is and how it looks. No card is asked. */
    private Map<Guise, List<Mat4>> placed(final LowSquare square, final Relief relief, final Woods woods) {
        final Relief near = relief.near(square.box(relief));
        final Map<Guise, List<Mat4>> placed = new HashMap<>();
        for (final Grown one : woods.low(square.across(), square.along(), LowSquare.SIZE / 2, near::high)) {
            if (square.has(one.foot())) {
                placed.computeIfAbsent(one.guise(), guise -> new ArrayList<>()).add(formed.placed(one));
            }
        }
        return placed;
    }

    /** All the patches of one sort and look in a square, on the card. */
    private Copies copies(final Guise sort, final List<Mat4> placed) {
        wholes.computeIfAbsent(sort, made -> whole(new PlantMock(made.sheet()).far()));
        if (sort.plant().crop()) {
            fields.computeIfAbsent(sort, made -> whole(new PlantMock(made.sheet()).near()));
        }
        return card.copies(laid, placed.size()).filled(placed.stream().map(laid::copied).toList()).standing(false);
    }

    private Whole whole(final List<PlantMock.Part> parts) {
        return new Whole(card, laid, parts.stream().map(part -> new Whole.Piece(looks.of(new Surfaced().of(new Materials
                .Render())), part.tint(), part.mesh(), new Mat4())).toList());
    }

    /** What grows near enough to the eye, and before it, drawn. */
    void drawn(final Pass pass, final Camera camera) {
        final double reach = dial.value() * METRE;
        for (final LowSquare square : squares.values()) {
            final double away = square.away(camera.eye());
            if (away <= reach && square.before(camera)) {
                square.copies().forEach((guise, copies) -> {
                    final Growing sort = guise.plant();
                    if (sort != Growing.GRASS && sort != Growing.FLOWERS || away <= reach * SMALL) {
                        (sort.crop() && away <= PLANTS ? fields : wholes).get(guise).drawn(pass, camera, copies);
                    }
                });
            }
        }
    }

    @Override
    public void close() {
        worker.shutdownNow();
        squares.values().forEach(LowSquare::close);
        squares.clear();
        wholes.values().forEach(Whole::close);
        wholes.clear();
        fields.values().forEach(Whole::close);
        fields.clear();
        looks.close();
    }
}
