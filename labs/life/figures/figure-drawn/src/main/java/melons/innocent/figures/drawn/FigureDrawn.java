package melons.innocent.figures.drawn;

import com.example.fxsuite.life.body.Paint;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.life.body.hand.HandRig;
import com.example.fxsuite.life.body.hand.Segment;
import com.example.fxsuite.life.body.vulkan.lineup.Avatar;
import com.example.fxsuite.life.body.vulkan.lineup.HandMoves;
import com.example.fxsuite.life.body.vulkan.lineup.Paintwork;
import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Life figures on the card, each drawn holding whatever pose it is told: each of a figure's pieces moved as its part
 * has moved from as the body was bound to as the rig holds it, then put where the figure is; its fingers closed as
 * its hands were said to be held when it was put on the card; what it wears besides moving with its part. Each
 * figure's pieces sent once, when it is added; each material a piece may be drawn in its look built once, so the
 * figures' suit may be changed at any picture with nothing built again. Closed, all of it is gone from the card.
 */
public final class FigureDrawn implements AutoCloseable {

    private final Card card;
    private final Laid laid;
    private final Map<Material, Looked> looks = new LinkedHashMap<>();
    private final List<List<Sent>> figures = new ArrayList<>();
    private final List<Rig> bound = new ArrayList<>();
    private final List<Map<Part, Map<Segment, Mat4>>> fingered = new ArrayList<>();
    private final List<Wearing> worn = new ArrayList<>();
    /** Of each figure, the kinds of its own pieces it is drawn without. */
    private final List<Set<Hidden>> hidden = new ArrayList<>();
    private final List<Runnable> closing = new ArrayList<>();
    private Suit paint = new Suit(new Paintwork());

    /** A piece sent to the card. */
    private record Sent(Avatar.Piece piece, Optional<Segment> segment, Shaped shaped) {
    }

    /** Something worn, sent to the card, by one figure or, where that is less than nothing, by every one. */
    private record Wearing(int figure, Worn worn, Shaped sent) {
    }

    /** A kind of piece on a part. */
    private record Hidden(Part part, Paint paint) {
    }

    /** Nobody on {@code card} yet, its layouts as {@code laid} says: every look a piece may be drawn in built. */
    public FigureDrawn(final Card card, final Laid laid) {
        this.card = card;
        this.laid = laid;
        final Shades shades = new Shades();
        try {
            for (final Material m : paint.body().offered()) {
                final Looked look = new Looked(card, new Look(laid, shades.of(m)));
                closing.add(look::close);
                looks.put(m, look);
            }
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /**
     * {@code avatar}'s pieces sent to the card, the next of its figures; its fingers' each with its segment, moved
     * as {@code hands} hold the hands. Which figure it is: how many were added before it.
     */
    public int add(final Avatar avatar, final HandRig hands) {
        final List<Sent> sent = new ArrayList<>();
        for (final Avatar.Piece p : avatar.pieces()) {
            sent.add(new Sent(p, Optional.empty(), sent(p.mesh())));
        }
        for (final Avatar.Finger f : avatar.fingers()) {
            sent.add(new Sent(new Avatar.Piece(f.hand(), f.paint(), f.mesh()), Optional.of(f.segment()),
                    sent(f.mesh())));
        }
        figures.add(sent);
        bound.add(avatar.bound());
        fingered.add(fingers(avatar.bound(), hands));
        hidden.add(new HashSet<>());
        return figures.size() - 1;
    }

    /** {@code also} worn by every figure, from now on, besides its own pieces; sent to the card now. */
    public void wearing(final Worn also) {
        worn.add(new Wearing(-1, also, sent(also.mesh())));
    }

    /** {@code also} worn by figure {@code figure} alone, from now on, besides its own pieces; sent to the card now. */
    public void wearing(final int figure, final Worn also) {
        worn.add(new Wearing(figure, also, sent(also.mesh())));
    }

    /** Figure {@code figure} drawn from now on without its own pieces of {@code paint} on {@code part}. */
    public void without(final int figure, final Part part, final Paint paint) {
        hidden.get(figure).add(new Hidden(part, paint));
    }

    /** Its figures drawn in {@code suit} from now on: their bodies one way and their limbs, it may be, another. */
    public void painted(final Suit suit) {
        this.paint = suit;
    }

    /** {@code mesh} sent to the card, to be let go when it is closed. */
    private Shaped sent(final Mesh mesh) {
        final Shaped shaped = new Shaped(card, laid, mesh);
        closing.add(shaped::close);
        return shaped;
    }

    /** How many of its figures are on the card. */
    public int count() {
        return figures.size();
    }

    /**
     * Figure {@code figure} drawn by {@code pass} as {@code camera} sees it, holding as {@code rig} holds the body,
     * its own frame put where {@code at} says; the pieces of whatever of it {@code left} names left out.
     */
    public void drawn(final Pass pass, final Camera camera, final int figure, final Rig rig, final Mat4 at,
                      final Set<Part> left) {
        final Map<Part, Mat4> moved = moves(rig, bound.get(figure), at);
        final Map<Part, Map<Segment, Mat4>> fingers = fingered.get(figure);
        for (final Sent s : figures.get(figure)) {
            if (!left.contains(s.piece().part())
                    && !hidden.get(figure).contains(new Hidden(s.piece().part(), s.piece().paint()))) {
                final Paintwork.Coat coat = paint.of(s.piece().part(), s.piece().paint());
                final Mat4 part = moved.get(s.piece().part());
                final Mat4 there = s.segment().map(g -> part.times(fingers.get(s.piece().part()).get(g)))
                        .orElse(part);
                looks.get(coat.material()).drawn(pass, s.shaped(), there, camera, 1, coat.colour());
            }
        }
        for (final Wearing w : worn) {
            if ((w.figure() < 0 || w.figure() == figure) && !left.contains(w.worn().part())) {
                final Paintwork.Coat coat = w.worn().coated().apply(paint.body());
                looks.get(coat.material()).drawn(pass, w.sent(), moved.get(w.worn().part()), camera, 1,
                        coat.colour());
            }
        }
    }

    /** How each segment of each hand of the body {@code bound} holds moves, the hands held as {@code hands} say. */
    private Map<Part, Map<Segment, Mat4>> fingers(final Rig bound, final HandRig hands) {
        final Map<Part, Map<Segment, Mat4>> moves = new EnumMap<>(Part.class);
        for (final Part hand : List.of(Part.RIGHT_HAND, Part.LEFT_HAND)) {
            moves.put(hand, new HandMoves().of(bound, hand, hands));
        }
        return moves;
    }

    /** How each part has moved from as {@code then} holds the body to as {@code rig} holds it, then {@code at}. */
    private Map<Part, Mat4> moves(final Rig rig, final Rig then, final Mat4 at) {
        final Map<Part, Mat4> moved = new EnumMap<>(Part.class);
        for (final Part p : Part.values()) {
            final Rig.Frame now = rig.frame(p);
            final Rig.Frame was = then.frame(p);
            final V3 o = now.place(was.local(V3.ZERO));
            final V3 x = now.place(was.local(new V3(1, 0, 0))).minus(o);
            final V3 y = now.place(was.local(new V3(0, 1, 0))).minus(o);
            final V3 z = now.place(was.local(new V3(0, 0, 1))).minus(o);
            moved.put(p, at.times(new Mat4(new double[] {x.x(), y.x(), z.x(), o.x(), x.y(), y.y(), z.y(), o.y(),
                x.z(), y.z(), z.z(), o.z(), 0, 0, 0, 1})));
        }
        return moved;
    }

    /** How many figures it has, and how many triangles they have in all. */
    public String said() {
        final long triangles = figures.stream().flatMap(List::stream)
                .mapToLong(s -> s.piece().mesh().corners().size() / 3).sum();
        return String.format(Locale.ROOT, "%d figures, %,d triangles", figures.size(), triangles);
    }

    @Override
    public void close() {
        closing.reversed().forEach(Runnable::run);
        closing.clear();
    }
}
