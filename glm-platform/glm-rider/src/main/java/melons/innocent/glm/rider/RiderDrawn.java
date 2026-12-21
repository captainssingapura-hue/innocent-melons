package melons.innocent.glm.rider;

import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.life.body.hand.HandPose;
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
import melons.innocent.glm.bench.OnShow;
import melons.innocent.glm.bench.PlatformDrawn;
import melons.innocent.glm.core.Assembled;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * The motorcycle and its rider on the card, drawn by whatever pass is drawing: the motorcycle as the GLM bench draws
 * it, carried and its parts moved as the ride says; and on it its rider, each of the rider's pieces moved as its part
 * has moved from as the body was bound to as it sits, then put where it sits on the motorcycle, as large as it stands,
 * carried with it; its fingers closed round the grips; what it wears besides moving with its part. Each figure's
 * pieces sent once, when it is made; each material a piece may be drawn in its look built once, so the figure's
 * paintwork may be changed at any frame with nothing built again. Closed, all of it is gone from the card.
 */
public final class RiderDrawn implements AutoCloseable {

    private final Card card;
    private final Laid laid;
    private final PlatformDrawn bike;
    private final OnShow finished = new OnShow();
    private final Map<Material, Looked> looks = new LinkedHashMap<>();
    private final List<List<Sent>> figures = new ArrayList<>();
    private final List<Rig> bound = new ArrayList<>();
    private final List<Map<Part, Map<Segment, Mat4>>> gripped = new ArrayList<>();
    private final List<Worn> worn = new ArrayList<>();
    private final List<Shaped> wornSent = new ArrayList<>();
    private final List<Runnable> closing = new ArrayList<>();
    /** How the riders' hands are held: closed round the grips. */
    private final HandRig gripping = new HandRig(new HandPose().gripping());
    private Suit paint = new Suit(new Paintwork());

    /** A piece sent to the card. */
    private record Sent(Avatar.Piece piece, Optional<Segment> segment, Shaped shaped) {
    }

    /** The motorcycle {@code built}, on {@code card}, its layouts as {@code laid} says; nobody riding it yet. */
    public RiderDrawn(final Card card, final Laid laid, final Assembled built) {
        this.card = card;
        this.laid = laid;
        final Shades shades = new Shades();
        try {
            this.bike = new PlatformDrawn(card, laid, built);
            closing.add(bike::close);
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
     * {@code avatar}'s pieces sent to the card, to ride from now on, the next of its figures; its fingers' each with
     * its segment, to be moved as the hand is held, closed round the grips.
     */
    public void add(final Avatar avatar) {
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
        gripped.add(fingers(avatar.bound()));
    }

    /** {@code also} worn by whoever rides, from now on, besides its own pieces; sent to the card now. */
    public void wearing(final Worn also) {
        worn.add(also);
        wornSent.add(sent(also.mesh()));
    }

    /** Its riders drawn in {@code work} from now on: what each kind of piece is of, and its colour. */
    public void painted(final Paintwork work) {
        this.paint = new Suit(work);
    }

    /** Its riders drawn in {@code suit} from now on: its body one way and its limbs, it may be, another. */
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
     * What of the motorcycle is solid, by {@code pass} as {@code camera} sees it, as {@code ride} has it; and its
     * rider, if that figure is on the card.
     */
    public void drawn(final Pass pass, final Camera camera, final Ride ride) {
        bike.drawn(pass, camera, finished, ride.leaned(), ride.steered());
        if (ride.figure() >= 0 && ride.figure() < figures.size()) {
            final Mat4 at = ride.leaned().times(ride.placed());
            final Map<Part, Mat4> moved = moves(ride.rig(), bound.get(ride.figure()), at);
            sat(pass, figures.get(ride.figure()), moved, gripped.get(ride.figure()), camera);
            for (int w = 0; w < worn.size(); w++) {
                final Paintwork.Coat coat = worn.get(w).coated().apply(paint.body());
                looks.get(coat.material()).drawn(pass, wornSent.get(w), moved.get(worn.get(w).part()), camera, 1,
                        coat.colour());
            }
        }
    }

    /** What of the motorcycle is seen through, drawn the same way: after everything else. */
    public void seenThrough(final Pass pass, final Camera camera, final Ride ride) {
        bike.seenThrough(pass, camera, finished, ride.leaned(), ride.steered());
    }

    /**
     * {@code figure}'s pieces drawn by {@code pass}, each moved as its part has, {@code moved}, as built; a finger's
     * first moved as its segment is on its hand, {@code fingers}.
     */
    private void sat(final Pass pass, final List<Sent> figure, final Map<Part, Mat4> moved,
                     final Map<Part, Map<Segment, Mat4>> fingers, final Camera camera) {
        for (final Sent s : figure) {
            final Paintwork.Coat coat = paint.of(s.piece().part(), s.piece().paint());
            final Mat4 part = moved.get(s.piece().part());
            final Mat4 at = s.segment().map(g -> part.times(fingers.get(s.piece().part()).get(g))).orElse(part);
            looks.get(coat.material()).drawn(pass, s.shaped(), at, camera, 1, coat.colour());
        }
    }

    /** How each segment of each hand of the body {@code bound} holds moves, the hands closed round the grips. */
    private Map<Part, Map<Segment, Mat4>> fingers(final Rig bound) {
        final Map<Part, Map<Segment, Mat4>> moves = new EnumMap<>(Part.class);
        for (final Part hand : List.of(Part.RIGHT_HAND, Part.LEFT_HAND)) {
            moves.put(hand, new HandMoves().of(bound, hand, gripping));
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
