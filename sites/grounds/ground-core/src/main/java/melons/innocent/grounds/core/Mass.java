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
            final Spot at = along.left().get(k);
            final Spot way = along.left().get(next).minus(at);
            final Frame frame = new Frame(at, Math.toDegrees(Math.atan2(way.across(), way.along())));
            final Several form = new Several(casts.subList(k, next).stream().flatMap(List::stream).map(cast ->
                    new Faceted(cast.faces().stream().map(face -> face.stream().map(frame::inward)
                            .toList()).toList())).toList());
            made.add(new Umbrella.Fitted(frame, new Plain(form.bounds(), form)));
        }
        return made;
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
