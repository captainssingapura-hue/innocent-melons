package melons.innocent.core.offroad;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A vehicle and all it draws while a tick of them is worked out: each pushed and hastened by itself, and then, before
 * any goes on, all struck by what joins them and by what their bodywork is on, over and over. By one thread.
 */
final class Together {

    /** How often all that strikes them is gone over in a step, each putting right what the others did. */
    private static final int OVER = 8;
    private final List<Working> all;
    private final List<Coupled> joined = new ArrayList<>();
    private final List<Coupling> by;

    /** The foremost first, each drawing the next by one of {@code by}. */
    Together(final List<Working> all, final List<Coupling> by) {
        this.all = List.copyOf(all);
        this.by = List.copyOf(by);
        for (int k = 0; k < by.size(); k++) {
            joined.add(new Coupled(all.get(k).body(), all.get(k + 1).body(), by.get(k)));
        }
    }

    Working one(final int which) {
        return all.get(which);
    }

    void step(final double seconds, final List<Double> masses) {
        for (int k = 0; k < all.size(); k++) {
            all.get(k).hastened(drawn(k, masses), seconds);
        }
        joined.forEach(Coupled::begun);
        all.forEach(one -> one.scraping().begun(one.body()));
        for (int time = 0; time < OVER; time++) {
            joined.forEach(one -> one.struck(seconds));
            all.forEach(one -> one.scraping().struck(one.body(), seconds));
        }
        all.forEach(one -> one.scraping().ended(seconds));
        final boolean touches = all.stream().anyMatch(Working::touches);
        all.forEach(one -> one.moved(touches, seconds));
    }

    /** All that is behind the one numbered {@code which}, as what drives that feels it. */
    private Driving.Drags drawn(final int which, final List<Double> masses) {
        double mass = 0;
        double rolls = 0;
        for (int k = which + 1; k < all.size(); k++) {
            mass += masses.get(k);
            rolls += all.get(k).rolls();
        }
        return new Driving.Drags(mass, rolls);
    }

    /** At how many places at once any of their bodywork met anything, at the most, and how hard, in newtons. */
    int met() {
        return all.stream().mapToInt(one -> one.scraping().met()).sum();
    }

    double hardest() {
        return all.stream().mapToDouble(one -> one.scraping().hardest()).max().orElse(0);
    }

    /** The foremost with all it draws, as they are now; still for so many ticks {@code before}. */
    Rough done(final int before) {
        final int still = all.stream().allMatch(Working::still) ? before + 1 : 0;
        Optional<Behind> behind = Optional.empty();
        for (int k = all.size() - 1; k > 0; k--) {
            behind = Optional.of(new Behind(all.get(k).done(still, behind), by.get(k - 1)));
        }
        return all.getFirst().done(still, behind);
    }
}
