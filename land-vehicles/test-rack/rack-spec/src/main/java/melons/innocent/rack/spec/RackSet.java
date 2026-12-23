package melons.innocent.rack.spec;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * A rack set for a vehicle: a post slid under each of its wheels, a stand under each place it may be held, the posts up
 * or down, and the stands holding it or let down.
 *
 * @param rack    the rack's figures
 * @param stance  where the vehicle stands and may be held
 * @param heights how far up each post is
 * @param held    whether the stands hold it
 */
public record RackSet(RackFigures rack, Stance stance, Heights heights, boolean held) {

    public RackSet {
        if (heights.left().size() != stance.feet().size()) {
            throw new IllegalArgumentException("a height for every wheel: " + heights.left().size() + " axles for "
                    + stance.feet().size());
        }
    }

    /** For {@code stance}, every post half way up and the vehicle free. */
    public RackSet(final RackFigures rack, final Stance stance) {
        this(rack, stance, new Heights(stance.feet().size()), false);
    }

    /** The same, its posts at {@code other}. */
    public RackSet at(final Heights other) {
        return new RackSet(rack, stance, other, held);
    }

    /** The same, the vehicle held or let go. */
    public RackSet holding(final boolean now) {
        return new RackSet(rack, stance, heights, now);
    }

    /** Why the vehicle cannot stand on this rack so, each reason once; none where it can. */
    public List<String> problems() {
        final List<String> wrong = new ArrayList<>();
        final Post post = rack.post();
        for (final Foot foot : stance.feet()) {
            final String its = foot.name() + " wheels: ";
            if (!post.pan().takes(foot.radius(), foot.wide())) {
                wrong.add(its + "the tyre does not fit in the pan");
            }
            placed(its, foot.out(), foot.along(), post.saddle(), wrong);
        }
        for (final Hold hold : stance.holds()) {
            final String its = hold.name() + " stands: ";
            if (hold.up() < rack.stand().least() || hold.up() > rack.stand().most()) {
                wrong.add(its + said("%.1f cm up, and they go from %.0f to %.0f", hold.up(), rack.stand().least(),
                        rack.stand().most()));
            }
            placed(its, hold.out(), hold.along(), rack.stand().saddle(), wrong);
        }
        crowded(wrong);
        Stream.concat(heights.left().stream(), heights.right().stream()).filter(h -> Math.abs(h) > post.reach())
                .forEach(h -> wrong.add(said("a post %.1f cm from half way, and they go %.0f", h, post.reach())));
        return wrong;
    }

    /** Whether something on {@code saddle} can be bolted down where it is. */
    private void placed(final String its, final double out, final double along, final Saddle saddle,
                        final List<String> wrong) {
        if (rack.bed().under(out, saddle.wide()).size() < 2) {
            wrong.add(its + "not over two of the bed's slots");
        }
        if (out < saddle.wide() / 2) {
            wrong.add(its + "the left one and the right one meet in the middle");
        }
        if (Math.abs(along - stance.middle()) + saddle.length() / 2 > rack.bed().length() / 2) {
            wrong.add(its + "off the bed's end");
        }
    }

    /** Which saddles are where others are. */
    private void crowded(final List<String> wrong) {
        record Stood(String name, double out, double along, Saddle saddle) {
        }
        final List<Stood> all = Stream.concat(
                stance.feet().stream().map(f -> new Stood(f.name() + " post", f.out(), f.along(),
                        rack.post().saddle())),
                stance.holds().stream().map(h -> new Stood(h.name() + " stand", h.out(), h.along(),
                        rack.stand().saddle()))).toList();
        for (int i = 0; i < all.size(); i++) {
            for (int j = i + 1; j < all.size(); j++) {
                final Stood a = all.get(i);
                final Stood b = all.get(j);
                if (Math.abs(a.along() - b.along()) < (a.saddle().length() + b.saddle().length()) / 2
                        && Math.abs(a.out() - b.out()) < (a.saddle().wide() + b.saddle().wide()) / 2) {
                    wrong.add(a.name() + " and " + b.name() + " are in each other's way");
                }
            }
        }
    }

    private String said(final String form, final Object... figures) {
        return String.format(Locale.ROOT, form, figures);
    }
}
