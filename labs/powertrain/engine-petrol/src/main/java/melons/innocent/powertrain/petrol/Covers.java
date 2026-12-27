package melons.innocent.powertrain.petrol;

import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * What closes an engine in, as it is with the bonnet up: a cover bolted on each head over its camshafts, the coils
 * through it onto the plugs, the timing cover across the front over the chain, and over it all the trim cover, but on
 * a boxer, whose heads lie out either side and have nothing over them to hide. A twin wears its cam covers, its coils
 * and the timing cover over its cam chains, the clutch cover over its primary drive and its clutch outside that, and
 * the alternator cover at the crankcase's other end, but no trim. A pushrod engine wears its rocker covers, its coils
 * on them, its timing cover and, in its V where the trim would be, its inlet manifold. Made once, its parts kept;
 * joined to the engine only when it is asked to be covered.
 */
final class Covers {

    private final List<Part> heads = new ArrayList<>();
    private final List<Part> coils = new ArrayList<>();
    private final Optional<Part> timing;
    private final Optional<Part> manifold;
    private final Optional<Part> trim;
    private final Optional<Part> clutch;
    private final Optional<Part> alternator;

    /** Its parts, made to {@code figures}. */
    Covers(final EngineFigures figures) {
        final Optional<PushrodHead> pushrod = figures.pushrod().map(p -> new PushrodHead(figures, p));
        for (int b = 0; b < figures.banks(); b++) {
            final int bank = b;
            heads.add(pushrod.map(head -> new RockerCover(head, bank).part())
                    .orElseGet(() -> new HeadCover(figures, bank).part()));
            coils.add(pushrod.map(head -> new PlugCoils(head, bank).part())
                    .orElseGet(() -> new CoilPacks(figures, bank).part()));
        }
        this.manifold = pushrod.map(head -> new InletManifold(head).part());
        this.timing = Optional.of(new TimingCover(figures).part());
        this.trim = figures.boxer() || figures.inward() ? Optional.empty() : Optional.of(new TrimCover(figures).part());
        this.clutch = figures.twin() ? Optional.of(new ClutchCover(figures).part()) : Optional.empty();
        this.alternator = figures.twin() ? Optional.of(new AlternatorCover(figures).part()) : Optional.empty();
    }

    /** How they are joined to {@code block} and its heads {@code on}, one to a bank, in the order they are walked. */
    List<Connection> joined(final Part block, final List<Part> on) {
        final List<Connection> joined = new ArrayList<>();
        for (int b = 0; b < heads.size(); b++) {
            joined.add(new Connection(heads.get(b).name() + " on its head", on.get(b), "top", heads.get(b), "head",
                    Joining.BOLTED));
            joined.add(new Connection(coils.get(b).name() + " in their cover", heads.get(b), "top", coils.get(b),
                    "cover", Joining.SEATED));
        }
        timing.ifPresent(cover -> joined.add(new Connection(cover.name() + " on the block", block, "crank, front",
                cover, "crank", Joining.BOLTED)));
        trim.ifPresent(cover -> joined.add(new Connection(cover.name() + " clipped on", heads.getFirst(), "top",
                cover, "clip", Joining.SEATED)));
        manifold.ifPresent(part -> {
            for (int b = 0; b < on.size(); b++) {
                joined.add(new Connection(part.name() + " on bank " + (b + 1), on.get(b), "inlet port", part,
                        "bank " + (b + 1), Joining.BOLTED));
            }
        });
        clutch.ifPresent(cover -> joined.add(new Connection(cover.name() + " on the crankcase", block, "crank, front",
                cover, "crank", Joining.BOLTED)));
        alternator.ifPresent(cover -> joined.add(new Connection(cover.name() + " on the crankcase", block,
                "crank, rear", cover, "crank", Joining.BOLTED)));
        return joined;
    }

    /** Whether {@code part} is one of them. */
    boolean has(final Part part) {
        return heads.contains(part) || coils.contains(part) || timing.filter(t -> t == part).isPresent()
                || manifold.filter(m -> m == part).isPresent() || trim.filter(t -> t == part).isPresent()
                || clutch.filter(c -> c == part).isPresent()
                || alternator.filter(a -> a == part).isPresent();
    }

    /** How many there are. */
    int count() {
        return heads.size() + coils.size() + (timing.isPresent() ? 1 : 0) + (trim.isPresent() ? 1 : 0)
                + (manifold.isPresent() ? 1 : 0)
                + (clutch.isPresent() ? 1 : 0) + (alternator.isPresent() ? 1 : 0);
    }
}
