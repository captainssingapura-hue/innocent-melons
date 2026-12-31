package com.example.fxsuite.vulkan.term;

import java.util.List;

/**
 * What lies behind a surface that is seen through, as the frame has it: for a surface that shows what is behind it by
 * reading it, as water does, and not only by being laid over it. Read at the pixel, or so far aside of it across the
 * picture and down it, as shares of the picture: a surface that bends what is seen through it reads aside.
 *
 * <p>Only a look laid out to read what is behind it has any of this ({@code Laid.reading}); and only a frame drawn on
 * a wide picture keeps it ({@link #kept}). Where none is kept there is no colour behind and no end to how deep.
 *
 * @param across how far aside across the picture
 * @param down   how far aside down it
 */
public record Beyond(Real across, Real down) {

    /** What is behind the very pixel. */
    public Beyond() {
        this(new Real(0), new Real(0));
    }

    /**
     * What is behind a surface that faces {@code faces} where it is read bent: aside by {@code most} of the picture
     * where the surface faces level, less as it faces up, and not at all where what would be read lies nearer than
     * the surface or less than {@code shallow} centimetres behind it, coming to all of it at that.
     */
    public Beyond bent(final Direction faces, final double most, final double shallow) {
        final Three way = new Three(faces.node());
        final Real aside = way.picked(Shaped.FIRST).times(most);
        final Real below = way.picked(Shaped.THIRD).times(most);
        final Real far = new Beyond(aside, below).deep().over(shallow).held(0, 1);
        return new Beyond(aside.times(far), below.times(far));
    }

    /** The colours behind, as light. */
    public Colour colour() {
        return new Colour(new Applied(Past.COLOURED, List.of(across.node(), down.node())));
    }

    /** How far behind the surface it lies, centimetres along the eye's line; less than nothing, nearer than it. */
    public Real deep() {
        return new Real(new Applied(Past.DEEP, List.of(across.node(), down.node())));
    }

    /** One where the frame keeps what was drawn before, else nothing. */
    public Real kept() {
        return new Real(new Applied(Past.KEPT, List.of()));
    }
}
