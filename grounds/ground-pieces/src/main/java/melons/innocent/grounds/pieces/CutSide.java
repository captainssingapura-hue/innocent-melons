package melons.innocent.grounds.pieces;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.render.Formed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.core.Relief;

import java.util.List;

/**
 * What hides the cut sides of a piece that stands by itself, for whoever counts how much of a picture it covers: they
 * are only where it was cut out, and where its land goes on there are none. A strip in the colour of the sky it is
 * counted before, a hand's breadth outside each side, from the land's own edge down to the piece's foot.
 */
public final class CutSide implements AutoCloseable {

    private static final double STEP = 200;
    private static final double OUT = 20;

    private final Formed strip;

    public CutSide(final Card card, final Laid laid, final Relief land) {
        this.strip = new Formed(card, new Look(laid, new Surface(new Colour(0, 0, 0), List.of(), new Colour(0, 0, 0), 1)
                .glowing(new Colour(1, 0, 1))), mesh(land));
    }

    private Mesh mesh(final Relief land) {
        final double half = land.side() / 2;
        final double foot = land.foot().orElseThrow() - OUT;
        final Forming forming = new Forming(new Vec3(0, foot, 0));
        for (int side = 0; side < 4; side++) {
            final double way = side * Math.PI / 2;
            final Vec3 out = new Vec3(Math.round(Math.sin(way)), 0, Math.round(Math.cos(way)));
            final Vec3 along = new Vec3(out.z(), 0, -out.x());
            for (double at = -half; at < half - 1e-6; at += STEP) {
                final int first = forming.point(top(land, out, along, at), out);
                forming.point(top(land, out, along, Math.min(half, at + STEP)), out);
                forming.point(low(top(land, out, along, Math.min(half, at + STEP)), foot), out);
                forming.point(low(top(land, out, along, at), foot), out);
                forming.faced(first, first + 1, first + 2);
                forming.faced(first, first + 2, first + 3);
            }
        }
        return forming.formed();
    }

    private Vec3 top(final Relief land, final Vec3 out, final Vec3 along, final double at) {
        final Vec3 edge = out.times(land.side() / 2).plus(along.times(at));
        return new Vec3(edge.x(), land.high(edge.x(), edge.z()), edge.z()).plus(out.times(OUT));
    }

    private Vec3 low(final Vec3 of, final double foot) {
        return new Vec3(of.x(), foot, of.z());
    }

    void drawn(final Pass pass, final Camera camera) {
        strip.drawn(pass, new Mat4(), camera, 1);
    }

    @Override
    public void close() {
        strip.close();
    }
}
