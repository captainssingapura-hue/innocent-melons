package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.bake.Difference;
import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.bench.Viewing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.pieces.Piece;
import melons.innocent.grounds.pieces.Techniques;
import melons.innocent.grounds.works.Opened;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.DoubleFunction;

/**
 * One piece on the card for tests that stroll across it: its land by each way of going from level to level, all of them
 * going by one setting, seen by one light.
 */
final class Strolled implements AutoCloseable {

    /**
     * What a stroll came to. The steps are how far one picture is from the same picture with the land at the levels it
     * had a picture before, so nothing in them is of the eye's going; the differences are from the land as fine as it
     * is made, a picture of every so many.
     */
    record Came(double step, double worst, int most, double over, double worstOver, double apart, double evened,
                double lighter) {

        String said() {
            return String.format(Locale.ENGLISH, "a step %.3f of 255 on the mean, %.3f at the worst, one pixel %d at the"
                    + " most; %.0f pixels over 8 on the mean, %.0f at the worst; from the finest %.2f (%.2f evened,"
                    + " %+.1f%%)", step, worst, most, over, worstOver, apart, evened, lighter);
        }
    }

    private final Card card;
    private final Laid laid;
    private final Opened opened;
    private final Setting setting;
    private final Viewing viewing;
    private final Map<Change, Place> places = new HashMap<>();

    Strolled(final Card card, final Piece piece, final Setting setting, final Asked asked) {
        this.card = card;
        this.laid = new Laid().asking(card.rays());
        this.opened = piece.walk().opened();
        this.setting = setting;
        this.viewing = new Viewing(card, laid, asked, 300);
    }

    Relief land() {
        return opened.composed().sited().relief();
    }

    Viewing viewing() {
        return viewing;
    }

    Place by(final Change change) {
        return places.computeIfAbsent(change, one -> new Techniques(setting).named(one.title()).place(opened, card,
                laid));
    }

    Picture taken(final Canvas canvas, final Change change, final Camera seen) {
        viewing.eased(setting.easing());
        return viewing.taken(canvas, by(change), seen);
    }

    /** The same picture with the land at the levels it has from {@code from}. */
    Picture taken(final Canvas canvas, final Change change, final Camera seen, final Camera from) {
        setting.held(Optional.of(from));
        try {
            return taken(canvas, change, seen);
        } finally {
            setting.held(Optional.empty());
        }
    }

    /** What going as {@code going} has it, by the second, comes to over so many seconds of so many pictures each. */
    Came strolled(final Canvas canvas, final Change change, final DoubleFunction<Camera> going, final double from,
                  final double lasts, final double rate) {
        final int open = viewing.open(canvas);
        final int frames = (int) Math.round(lasts * rate);
        final double[] sums = new double[5];
        double worst = 0;
        double worstOver = 0;
        int most = 0;
        int held = 0;
        for (int frame = 1; frame <= frames; frame++) {
            final Camera seen = going.apply(from + frame / rate);
            final Picture now = taken(canvas, change, seen);
            final Difference step = new Difference(taken(canvas, change, seen, going.apply(from + (frame - 1)
                    / rate)), now, open);
            final Difference.Apart apart = step.apart();
            final int over = step.over(8);
            sums[0] += apart.mean();
            sums[1] += over;
            worst = Math.max(worst, apart.mean());
            worstOver = Math.max(worstOver, over);
            most = Math.max(most, apart.most());
            if (frame % 60 == 1) {
                final Difference.Apart whole = new Difference(taken(canvas, Change.NEVER, seen), now, open).apart();
                sums[2] += whole.mean();
                sums[3] += whole.evened();
                sums[4] += whole.percent();
                held++;
            }
        }
        return new Came(sums[0] / frames, worst, most, sums[1] / frames, worstOver, sums[2] / held, sums[3] / held,
                sums[4] / held);
    }

    @Override
    public void close() {
        places.values().forEach(Place::close);
        places.clear();
        viewing.close();
    }
}
