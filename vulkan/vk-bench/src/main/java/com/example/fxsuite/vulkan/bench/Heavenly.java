package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.List;

/**
 * The sun and the moon in the sky, on the card: each a disc of its own light, far off the way it stands and
 * turned to face the eye, as large as it truly looks, half a degree across, times {@code -Dbench.sky.size=} where
 * that is said. Drawn before everything else of a picture, so whatever is nearer hides it as it sets. The moon
 * shows its phase: the half of its face toward the sun, and beside it a half drawn in by how much is lit, of its
 * own light where more than half is, of the sky's colour laid over the lit half where less. They stand in the way
 * of no ray and are in no shadow's picture: whoever draws for those leaves them out.
 */
public final class Heavenly implements AutoCloseable {

    private static final int STEPS = 24;

    private final Looked light;
    private final Shaped half;
    private final Phased phased = new Phased(Double.parseDouble(System.getProperty("bench.sky.size", "1")));

    public Heavenly(final Card card, final Laid laid) {
        this.light = new Looked(card, new Look(laid, new Surface(new Colour(0, 0, 0), List.of(), new Colour(0, 0,
                0), 1).glowing(new Tint().colour(), 1).asLight()));
        this.half = new Shaped(card, laid, halved(), false);
    }

    /** Half a disc one across, flat, its straight side upright through the middle: seen from either side. */
    private Mesh halved() {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        final Vec3 facing = new Vec3(0, 0, -1);
        final int middle = forming.point(new Vec3(0, 0, 0), facing);
        int before = forming.point(new Vec3(0, -1, 0), facing);
        for (int step = 1; step <= STEPS; step++) {
            final double round = Math.PI * step / STEPS - Math.PI / 2;
            final int here = forming.point(new Vec3(Math.cos(round), Math.sin(round), 0), facing);
            forming.triangle(middle, before, here);
            forming.triangle(middle, here, before);
            before = here;
        }
        return forming.formed();
    }

    /** {@code orbs} drawn in {@code pass} as {@code camera} sees them, the sky behind them being {@code sky}. */
    public void drawn(final Pass pass, final Camera camera, final List<Orb> orbs, final Vec3 sky) {
        for (final Orb orb : orbs) {
            for (final Phased.Half one : phased.halves(orb, sky)) {
                light.drawn(pass, half, phased.placed(camera.eye(), orb.toward(), one), camera, 1, one.colour());
            }
        }
    }

    @Override
    public void close() {
        half.close();
        light.close();
    }
}
