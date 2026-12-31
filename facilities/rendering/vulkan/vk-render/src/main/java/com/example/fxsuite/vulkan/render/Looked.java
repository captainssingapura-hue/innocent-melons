package com.example.fxsuite.vulkan.render;

import com.example.fxsuite.vulkan.device.Answered;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Drawing;
import com.example.fxsuite.vulkan.device.Part;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Tracing;
import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.shade.Sliding;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Reckoning;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Sunward;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.term.Worn;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.List;
import java.util.Optional;

/**
 * A look on the card, built once, to draw any form with: so one material is drawn on many shapes, and many shapes
 * need no look of their own each. A form is drawn with it standing wherever it is said to stand. A look whose
 * surface is seen through is built to be mixed with what is already drawn. A look whose surface reads a picture reads
 * it from the card's list of them, and is told with each form, or with each copy, the place of the one it wears; so
 * forms of any number of pictures are drawn with the one look. Closed, it is gone from the card.
 */
public final class Looked implements AutoCloseable {

    private static final String PLACED = "placed";
    private static final String COARSENED = "coarsened";
    private static final String TINT = "tint";
    private static final String WEARS = "wears";
    private static final int WHITE = 0xffffffff;
    private static final int PLACES = 8;
    /** How much a pixel covers, centimetres, where a look is taken to be seen from afar. */
    private static final double AFAR = 500;

    private final Laid laid;
    private final Drawing drawing;
    /** What draws its things into the sun's own picture, for a look whose points slide. */
    private final Optional<Tracing> outline;
    /** Its glow from afar on a white thing, as it is said, how bright that is, and whether it is said as light. */
    private final Vec3 glows;
    private final double nits;
    private final boolean asLight;
    /** The screen curve's inverse: how dark is taken straight, its slope there, its lift and its power. */
    private static final double DARK = 0.04045;
    private static final double LINE = 12.92;
    private static final double LIFT = 0.055;
    private static final double CURVE = 2.4;

    /** {@code look}, on {@code card}. */
    public Looked(final Card card, final Look look) {
        this(card, look, new Layers(1, List.of(new int[] {WHITE})));
    }

    /**
     * The same, {@code worn} being what the picture its surface reads comes to from afar, that of any one thing it is
     * to draw: what a ray that meets such a thing is answered by, scaled by the thing's own colour ({@link #afar}).
     */
    public Looked(final Card card, final Look look, final Layers worn) {
        this.laid = look.laid();
        this.drawing = look.mixed() ? card.mixing(laid, look.vertex(), look.fragment())
                : card.drawing(laid, look.vertex(), look.fragment());
        this.outline = look.outline().map(shader -> card.tracing(laid, shader));
        outline.ifPresent(drawing::outlinedBy);
        // what is seen through, or a card turned to the eye, stands for no ray, so none asks its colour; which may go
        // by where it is seen from
        final Vec3 afar = look.mixed() || laid.turns() ? new Vec3(1, 1, 1) : afar(look.surface().colour(), worn);
        drawing.answering(afar.x(), afar.y(), afar.z());
        this.glows = look.surface().glows() ? afar(look.surface().glow(), worn) : new Vec3(0, 0, 0);
        this.nits = look.surface().nits();
        this.asLight = look.surface().light();
        drawing.glowing(glows.x(), glows.y(), glows.z(), look.surface().nits());
    }

    /**
     * How bright the look's glow is from afar, red, green and blue apart, in candelas a square metre, on a thing of
     * the colour {@code tint}: its glow's colour scaled by the tint, as the share of light it stands for, as many
     * times as bright as its surface says; as a frame of true brightness shows it. Nothing, for a look that does not
     * glow.
     */
    public Vec3 glowing(final Vec3 tint) {
        final double[] said = {glows.x() * tint.x(), glows.y() * tint.y(), glows.z() * tint.z()};
        final double[] light = new double[said.length];
        for (int one = 0; one < said.length; one++) {
            final double share = Math.max(said[one], 0);
            light[one] = (asLight ? share : share <= DARK ? share / LINE : Math.pow((share + LIFT) / (1 + LIFT),
                    CURVE)) * nits;
        }
        return new Vec3(light[0], light[1], light[2]);
    }

    /**
     * One of the look's colours from afar, a white thing wearing it: its surface's own colour, or its glow, where a
     * pixel covers some metres, so every pattern in it has come to its average, taken over a few places. It is what
     * a thing drawn with the look answers a ray that meets it, scaled by the thing's own colour: the first lit as the
     * thing is where it is met, the glow as it is, lit by nothing. What picture each thing will wear is not known
     * here: it is taken to be {@code worn}, and white where nothing was said of it.
     */
    private Vec3 afar(final Colour of, final Layers worn) {
        final Reckoning colour = new Reckoning(of.node());
        Vec3 sum = new Vec3(0, 0, 0);
        for (int place = 0; place < PLACES; place++) {
            final double[] there = colour.at(new Worn().given(new Tint().given(new Sunward().unlit(new Seen()
                    .sample(new Vec3(37.0 * place, 53.0 * place, 71.0 * place), AFAR)), 1, 1, 1), worn));
            sum = sum.plus(new Vec3(there[0], there[1], there[2]));
        }
        return sum.times(1.0 / PLACES);
    }

    /**
     * Whether what is drawn with it is seen through. Such things are drawn after everything that is not, and of
     * several, the furthest from the eye first: what draws refuses them in any other order than after the rest.
     * They leave nothing in the sun's picture, so they cast no shadow.
     */
    public boolean seenThrough() {
        return drawing.mixes();
    }

    /** The layouts it was built from: what a form drawn with it has to be laid out by. */
    public Laid laid() {
        return laid;
    }

    /**
     * {@code form} drawn with this look by {@code pass}, standing as {@code stands} says: turned, stretched and
     * moved from its own frame into the world by the one matrix; seen by {@code camera}; and looking as it would
     * from {@code coarsened} times as far off, no smaller, but each pixel on it counted as covering that many times
     * as much of its surface. Where it is as the camera sees it is worked out here in doubles, so a thing far from
     * the world's middle is drawn as steadily as one at it.
     */
    public void drawn(final Pass pass, final Shaped form, final Mat4 stands, final Camera camera,
                      final double coarsened) {
        drawn(pass, form, stands, camera, coarsened, new Vec3(1, 1, 1));
    }

    /**
     * The same, the thing drawn being of the colour {@code tint}, as much red, green and blue as it has: for a look
     * whose surface takes its colour from the thing, as paint does. A look that takes none is not changed by it.
     */
    public void drawn(final Pass pass, final Shaped form, final Mat4 stands, final Camera camera,
                      final double coarsened, final Vec3 tint) {
        drawn(pass, form, stands, camera, coarsened, tint, 0);
    }

    /**
     * The same, the thing drawn wearing the picture whose place in the card's list is {@code wears} ({@link
     * com.example.fxsuite.vulkan.device.Print#place}): for a look whose surface reads one. A look that reads none is
     * not changed by it.
     */
    public void drawn(final Pass pass, final Shaped form, final Mat4 stands, final Camera camera,
                      final double coarsened, final Vec3 tint, final int wears) {
        pass.draw(drawing, form.sent(), told(stands, camera, coarsened, tint, wears));
    }

    /**
     * {@code form} drawn as every one of {@code copies} in one draw, each where its copy takes it from its own frame,
     * the whole standing as {@code stands} says, otherwise as above. Copies placed relative to a point near them, and
     * that point said by {@code stands}, are drawn as steadily far from the world's middle as near it.
     */
    public void drawn(final Pass pass, final Shaped form, final Mat4 stands, final Camera camera,
                      final double coarsened, final Vec3 tint, final Copies copies) {
        pass.draw(drawing, form.sent(), told(stands, camera, coarsened, tint), copies);
    }

    /**
     * What a thing drawn with this look is told, standing as {@code stands} says and seen by {@code camera}, to be
     * handed to {@link #drawn(Pass, Shaped, Filling, Copies)}: worked out once for however many forms are then
     * drawn standing alike, with this look or any other laid out as it is.
     */
    public Filling told(final Mat4 stands, final Camera camera, final double coarsened, final Vec3 tint) {
        return told(stands, camera, coarsened, tint, 0);
    }

    /** The same, of a thing wearing the picture whose place in the card's list is {@code wears}. */
    public Filling told(final Mat4 stands, final Camera camera, final double coarsened, final Vec3 tint,
                        final int wears) {
        return blank().with(PLACED, camera.placed(new Vec3(0, 0, 0)).times(stands).columns())
                .with(COARSENED, coarsened)
                .with(TINT, tint.x(), tint.y(), tint.z())
                .with(WEARS, wears);
    }

    /**
     * What a thing drawn with this look, whose points slide, is told: the same, standing where its mesh has it, in the
     * world's own frame, and its points sliding as {@code by} says.
     */
    public Filling told(final Camera camera, final int wears, final Sliding.Told by) {
        return laid.slid(told(new Mat4(), camera, 1, new Vec3(1, 1, 1), wears), by);
    }

    /** What a thing is told, nothing of it said yet but, where points slide, that none does. */
    private Filling blank() {
        final Vec3 none = new Vec3(0, 0, 0);
        final Filling telling = new Filling(laid.draw());
        return laid.slides() ? laid.slid(telling, new Sliding.Told(none, 0, 0)) : telling;
    }

    /**
     * How a group of a thing's triangles drawn with this look in the colour {@code tint} answers a ray that meets
     * it: as this look does, scaled by that colour.
     */
    public Answered answered(final Vec3 tint) {
        return new Answered(drawing, blank().with(PLACED, new Mat4().columns()).with(COARSENED, 1)
                .with(TINT, tint.x(), tint.y(), tint.z()).with(WEARS, 0));
    }

    /** {@code form} drawn once, told what {@code told} says. */
    public void drawn(final Pass pass, final Shaped form, final Filling told) {
        pass.draw(drawing, form.sent(), told);
    }

    /** {@code form} drawn as every one of {@code copies} in one draw, told what {@code told} says. */
    public void drawn(final Pass pass, final Shaped form, final Filling told, final Copies copies) {
        pass.draw(drawing, form.sent(), told, copies);
    }

    /** {@code part} of {@code form} drawn as every one of {@code copies} in one draw, told what {@code told} says. */
    public void drawn(final Pass pass, final Shaped form, final Part part, final Filling told, final Copies copies) {
        pass.draw(drawing, form.sent(), part, told, copies);
    }

    @Override
    public void close() {
        drawing.close();
        outline.ifPresent(Tracing::close);
    }
}
