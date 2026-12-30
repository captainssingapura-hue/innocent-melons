package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.bench.play.Replayed;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.play.Turned;
import com.example.fxsuite.vulkan.bench.play.Where;

import java.util.List;
import java.util.Optional;

/**
 * A kept run told again, the place's dials turned as they were then, each before the same step; and, once it is over,
 * put back as they stood.
 */
final class Turning implements Source {

    private final Replayed kept;
    private final boolean finely;
    private List<Dial> dials = List.of();
    private List<Double> stood = List.of();
    /** The last step it has told: read by whoever says how far it is. */
    private volatile long told;

    /** Of {@code kept}. */
    Turning(final Replayed kept) {
        this(kept, false);
    }

    /** Of {@code kept}; the dials of how finely things are drawn left as they stand, where {@code finely}. */
    Turning(final Replayed kept, final boolean finely) {
        this.kept = kept;
        this.finely = finely;
    }

    /** Turning {@code dials}, once there is a place to have them. */
    void dials(final List<Dial> dials) {
        this.dials = List.copyOf(dials);
        this.stood = dials.stream().map(Dial::value).toList();
    }

    /** Those the run says nothing of as it begins, there having been none, as they then were. */
    private void older(final List<Turned> says) {
        for (int at = 0; at < dials.size(); at++) {
            final int which = at;
            if (says.stream().noneMatch(turned -> turned.dial() == which)) {
                dials.get(at).before().ifPresent(dials.get(at)::set);
            }
        }
    }

    /** The last step it has told. */
    long told() {
        return told;
    }

    @Override
    public Step step(final long step, final int left) {
        if (step == 1) {
            older(kept.turned(step));
        }
        for (final Turned turned : kept.turned(step)) {
            if (turned.dial() < dials.size() && dials.get(turned.dial()).asking() == turned.asked()
                    && !(finely && dials.get(turned.dial()).fineness())) {
                final Dial dial = dials.get(turned.dial());
                if (turned.asked()) {
                    dial.chosen((int) Math.round(turned.value()));
                } else {
                    dial.set(turned.value());
                }
            }
        }
        told = step;
        return kept.step(step, left);
    }

    /** The dials as they stood before. */
    void back() {
        for (int at = 0; at < dials.size(); at++) {
            if (!dials.get(at).asking()) {
                dials.get(at).set(stood.get(at));
            }
        }
    }

    @Override
    public boolean over(final long steps) {
        return kept.over(steps);
    }

    @Override
    public long length() {
        return kept.length();
    }

    @Override
    public boolean ends() {
        return true;
    }

    @Override
    public Optional<Where> check(final long step) {
        return kept.check(step);
    }
}
