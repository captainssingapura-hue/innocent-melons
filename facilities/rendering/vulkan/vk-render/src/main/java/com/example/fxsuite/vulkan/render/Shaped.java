package com.example.fxsuite.vulkan.render;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Part;
import com.example.fxsuite.vulkan.device.Sent;
import com.example.fxsuite.vulkan.form.Bending;
import com.example.fxsuite.vulkan.form.Levelled;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.form.Packed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.Optional;

/**
 * A form on the card, sent once, to be drawn with any look laid out the same way: so one shape is drawn in many
 * materials, and many materials need no copy of the shape each. Closed, it is gone from the card.
 */
public final class Shaped implements AutoCloseable {

    private final Sent sent;
    private final Optional<Bending> bending;

    /** {@code form}, on {@code card}, its points packed as {@code laid} says a point is. */
    public Shaped(final Card card, final Laid laid, final Mesh form) {
        this.sent = card.sent(new Packed(laid.point(), form));
        this.bending = Optional.empty();
    }

    /**
     * {@code bound} on {@code card} to bend, a form with what each of its points follows, packed as a look's points
     * are laid out: as it stands at rest until it is posed ({@link #bent}). Its shadow and what a mirror shows of it
     * bend with it.
     */
    public Shaped(final Card card, final Bending bound) {
        this.sent = card.sentBending(bound.rest());
        this.bending = Optional.of(bound);
    }

    /**
     * {@code bound} on {@code card} to be bent by the card itself, by {@code bender}: as above, but its points are
     * never worked out in Java nor handed over again. It is posed with others in one go ({@link Bender#bent}).
     */
    public Shaped(final Card card, final Bending bound, final Bender bender) {
        if (!bound.rest().layout().equals(bender.points())) {
            throw new IllegalArgumentException("a form is bent by a rule for points laid out as its own are");
        }
        this.sent = card.sentWorked(bound.rest(), bender.rule(), bound.followed(), bound.told());
        this.bending = Optional.of(bound);
    }

    /** {@code pose} as the card that bends it is told it. */
    ByteBuffer told(final List<Mat4> pose) {
        return bending.orElseThrow(() -> new IllegalStateException("a form sent once does not bend")).told(pose);
    }

    /**
     * Posed: every point where the bones it follows take it in {@code pose}, a matrix a bone, how the bone stands
     * now against how it stood when the form was bound. Between frames, never while one is drawn.
     */
    public void bent(final List<Mat4> pose) {
        sent.bent(bending.orElseThrow(() -> new IllegalStateException("a form sent once does not bend"))
                .bent(pose));
    }

    /**
     * {@code form} on {@code card}; where not {@code standing}, it stands in the way of no ray, and is spared what
     * that costs: for what is too far off for its shadow to matter.
     */
    public Shaped(final Card card, final Laid laid, final Mesh form, final boolean standing) {
        this.sent = standing ? card.sent(new Packed(laid.point(), form))
                : card.sentUnstanding(new Packed(laid.point(), form));
        this.bending = Optional.empty();
    }

    /**
     * {@code form} on {@code card}, standing for rays in {@code groups} of its corners, one after another and all of
     * them, which a ray that meets it tells apart: for a thing of several parts, each to answer a ray by itself.
     */
    public Shaped(final Card card, final Laid laid, final Mesh form, final List<Part> groups) {
        this.sent = card.sent(new Packed(laid.point(), form), groups);
        this.bending = Optional.empty();
    }

    /**
     * {@code form} on {@code card}, each of its points with the height it slides from: for a look whose points slide.
     * A ray meets it where its points are at their own heights, however far they have slid as it is drawn.
     */
    public Shaped(final Card card, final Laid laid, final Levelled form) {
        this.sent = card.sent(new Packed(laid.point(), form));
        this.bending = Optional.empty();
    }

    /** The form as the card has it, for a look to draw. */
    Sent sent() {
        return sent;
    }

    @Override
    public void close() {
        sent.close();
    }
}
