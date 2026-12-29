package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Faceted;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Massed;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * The shape of something long, in short lengths one after another: each a solid with a box of its own, turned as that
 * length goes, so that what is far along it is never looked at. Where one length goes on into the next is nobody's to
 * know.
 *
 * @param lengths its lengths
 * @param barring those of what stands up along it and bars the way, which is a thing of its own
 */
public record Mass(List<Umbrella.Fitted> lengths, List<Umbrella.Fitted> barring) implements Massed, Scalar {

    /** How many pieces of its strip make a length. */
    private static final int MANY = 4;

    public Mass {
        lengths = List.copyOf(lengths);
        barring = List.copyOf(barring);
    }

    /** With nothing standing up along it. */
    public Mass(final List<Umbrella.Fitted> lengths) {
        this(lengths, List.of());
    }

    /** It, and {@code barriers} along it. */
    public Mass barred(final Mass barriers) {
        return new Mass(lengths, Stream.concat(barring.stream(), barriers.lengths.stream()).toList());
    }

    /** All that is under the pieces of {@code tops} for so far straight down, {@code along} being the way it goes. */
    public Mass(final Strip along, final List<List<Flat>> tops, final double thick) {
        this(along, tops.stream().map(some -> some.stream().map(top -> new Cast(top, thick)).toList()).toList());
    }

    /** All of some pieces, those of each piece of {@code along} together. */
    public Mass(final Strip along, final List<? extends List<? extends Faced>> casts) {
        this(new Mass(List.of()).made(along, casts));
    }

    /**
     * What is {@code paved}, its top truly {@code curving} however flat its pieces are, and what lies {@code beside}
     * that, those of each piece of {@code along} together.
     */
    public Mass(final Strip along, final List<? extends List<? extends Faced>> paved,
                final List<? extends List<? extends Faced>> beside, final Curved.Along curving) {
        this(new Mass(List.of()).curved(along, paved, beside, curving));
    }

    /** All of some pieces that go along nothing, those together that are beside each other, a few to a box. */
    public Mass of(final List<? extends List<? extends Faced>> casts) {
        final List<Umbrella.Fitted> made = new ArrayList<>();
        for (int k = 0; k < casts.size(); k += MANY) {
            final Several form = new Several(casts.subList(k, Math.min(casts.size(), k + MANY)).stream().flatMap(
                    List::stream).map(cast -> new Faceted(cast.faces())).toList());
            made.add(new Umbrella.Fitted(new Frame(), new Plain(form.bounds(), form)));
        }
        return new Mass(made);
    }

    private List<Umbrella.Fitted> made(final Strip along, final List<? extends List<? extends Faced>> casts) {
        final List<Umbrella.Fitted> made = new ArrayList<>();
        for (int k = 0; k < casts.size(); k += MANY) {
            final int next = Math.min(casts.size(), k + MANY);
            final Frame frame = frame(along, k, next);
            final Several form = several(casts.subList(k, next), frame);
            made.add(new Umbrella.Fitted(frame, new Plain(form.bounds(), form)));
        }
        return made;
    }

    private List<Umbrella.Fitted> curved(final Strip along, final List<? extends List<? extends Faced>> paved,
                                         final List<? extends List<? extends Faced>> beside,
                                         final Curved.Along curving) {
        final List<Umbrella.Fitted> made = new ArrayList<>();
        for (int k = 0; k < paved.size(); k += MANY) {
            final int next = Math.min(paved.size(), k + MANY);
            final Frame frame = frame(along, k, next);
            final Topped form = new Topped(several(paved.subList(k, next), frame), several(beside.subList(k, next),
                    frame), curving.between(k, next), frame);
            made.add(new Umbrella.Fitted(frame, new Plain(form.bounds(), form)));
        }
        return made;
    }

    /** How a length lies that goes from one place along something to another. */
    private Frame frame(final Strip along, final int from, final int to) {
        final Spot at = along.left().get(from);
        final Spot way = along.left().get(to).minus(at);
        return new Frame(at, Math.toDegrees(Math.atan2(way.across(), way.along())));
    }

    private Several several(final List<? extends List<? extends Faced>> casts, final Frame frame) {
        return new Several(casts.stream().flatMap(List::stream).map(cast -> new Faceted(cast.faces().stream().map(
                face -> face.stream().map(frame::inward).toList()).toList())).toList());
    }

    /** The boxes round its lengths and what stands along it, upright in its own frame. */
    public List<Bounds> boxes() {
        return Stream.concat(lengths.stream(), barring.stream()).map(Umbrella.Fitted::round).toList();
    }

    @Override
    public List<Umbrella> solids() {
        return lengths.stream().<Umbrella>map(one -> new Plain(one.round(), spot -> {
            final Form.Off off = one.umbrella().form().orElseThrow().off(one.stands().inward(spot));
            return new Form.Off(off.far(), one.stands().turned().turned(off.out()));
        })).toList();
    }
}
