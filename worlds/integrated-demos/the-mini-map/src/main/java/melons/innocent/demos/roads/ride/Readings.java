package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Pictured;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Motion;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * What pictures read of a run of several as values their steps after do not change. A machine that nobody is on and
 * that stands still is read once and its reading kept while it stands so. To be used on the card's thread.
 */
final class Readings implements AutoCloseable {

    /** After how many pictures what stands still is read again. */
    private static final int REREAD = 30;
    private static final double LETTER = 0.045;
    private static final double LOW = -0.62;
    private static final double ROUND = 0.03;

    /** A machine as it was last read, where it was then, and how it is drawn with nobody on it. */
    private record Known(Pictured reading, Vec3 at) {
    }

    /** How a machine nobody is on is drawn by a pass as a camera sees it, as it was read. */
    private interface Left {
        void drawn(Pass pass, Camera camera, Pictured reading);
    }

    private final Together all;
    private final Optional<Glm> bike;
    private final List<GlmCar> cars;
    private final Known[] known;
    private final List<Joined> joined = new ArrayList<>();
    private final List<Left> left = new ArrayList<>();
    private int asked;

    /** Those of {@code all}, the first of them on {@code bike} where that is there, the rest in {@code cars}. */
    Readings(final Together all, final Optional<Glm> bike, final List<GlmCar> cars) {
        this.all = all;
        this.bike = bike;
        this.cars = cars;
        this.known = new Known[all.mounts().size()];
    }

    /** The machines put on {@code card} as they are drawn with nobody on them. */
    void carded(final Card card, final Laid laid) {
        bike.ifPresent(there -> carded(there, card, laid));
        for (final GlmCar car : cars) {
            final CarPlacing seat = new CarPlacing(car);
            final Joined body = new Joined(card, laid, car.built(), car.shown(), new Poses().car(seat));
            joined.add(body);
            left.add((pass, camera, reading) -> {
                final CarShown it = ((CarPicture) reading).it();
                body.drawn(pass, camera, seat.carried(it), part -> seat.moved(part, it));
            });
        }
    }

    private void carded(final Glm there, final Card card, final Laid laid) {
        final Placing placing = new Placing(there);
        final Joined whole = new Joined(card, laid, there.built(), new melons.innocent.glm.bench.OnShow(), new Poses()
                .bike(placing));
        joined.add(whole);
        left.add((pass, camera, reading) -> {
            final Shown it = ((RiddenPicture) reading).it();
            whole.drawn(pass, camera, placing.carried(it), part -> placing.moved(part, it));
        });
    }

    /**
     * What a picture reads of them all: seen from whatever is in hand, the figure where nobody is on a machine.
     * Nothing, where any of them hands over no value.
     */
    Optional<Pictured> read(final double blend) {
        asked++;
        final String in = all.inHand();
        final List<Mount> mounts = all.mounts();
        Optional<Pictured> hand = Optional.empty();
        final List<Drawing> drawn = new ArrayList<>();
        for (int each = 0; each < mounts.size(); each++) {
            final Mount mount = mounts.get(each);
            final boolean held = mount.name().equals(in);
            final Optional<Pictured> read = read(each, mount, held, blend);
            if (read.isEmpty()) {
                return Optional.empty();
            }
            hand = held ? read : hand;
            final Pictured reading = read.get();
            // drawn with somebody on it as the rides draw it, and a car as it is with nobody: none is seen in it
            final boolean ridden = held && each == 0 && bike.isPresent();
            final Left whole = left.isEmpty() || ridden ? (pass, camera, it) -> it.drawn(pass, camera) : left.get(each);
            drawn.add((pass, camera) -> whole.drawn(pass, camera, reading));
        }
        if (hand.isEmpty()) {
            hand = all.figure().flown().pictured(blend);
            hand.ifPresent(figure -> drawn.addFirst(figure::drawn));
        }
        final String hint = all.hint();
        return hand.map(seen -> new Read(seen, List.copyOf(drawn), hint));
    }

    private Optional<Pictured> read(final int each, final Mount mount, final boolean held, final double blend) {
        final Known was = known[each];
        if (was != null && !held && asked % REREAD != 0 && was.at().equals(mount.at())) {
            return Optional.of(was.reading());
        }
        final Optional<Pictured> read = mount.roaming().pictured(held || mount.speed() > Together.SLOW ? blend : 1);
        known[each] = held ? null : read.map(reading -> new Known(reading, mount.at())).orElse(null);
        return read;
    }

    @Override
    public void close() {
        joined.forEach(Joined::close);
        joined.clear();
        left.clear();
    }

    /** One of them drawn by a pass as a camera sees it. */
    private interface Drawing {
        void drawn(Pass pass, Camera camera);
    }

    /** All of it, read: seen from {@code hand}, every one drawn in turn, and the hint written over it. */
    private record Read(Pictured hand, List<Drawing> all, String hint) implements Pictured {

        @Override
        public Camera camera() {
            return hand.camera();
        }

        @Override
        public Vec3 foot() {
            return hand.foot();
        }

        @Override
        public List<Courier.Placed> figures() {
            return hand.figures();
        }

        @Override
        public List<Courier.Placed> seen() {
            return hand.seen();
        }

        @Override
        public Optional<Motion> motion() {
            return hand.motion();
        }

        @Override
        public void drawn(final Pass pass, final Camera camera) {
            all.forEach(one -> one.drawn(pass, camera));
        }

        @Override
        public void overlaid(final Pass pass, final Overlay.Over over) {
            hand.overlaid(pass, over);
            if (!hint.isEmpty()) {
                final double wide = over.wide(hint, LETTER);
                over.shade(pass, -wide / 2 - ROUND, LOW, wide / 2 + ROUND, LOW + LETTER + 0.04);
                over.text(pass, hint, -wide / 2, LOW + 0.02, LETTER, new Vec3(1, 0.85, 0.35));
            }
        }
    }
}
