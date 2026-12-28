package com.example.fxsuite.vulkan.render;

import com.example.fxsuite.vulkan.device.Behind;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.visibility.InView;
import melons.innocent.core.visibility.Lying;

import java.util.Optional;

/**
 * What has to be drawn for one picture: what is in its view and not known to be hidden there. What is not is left out
 * of the picture alone: it stays on the card, it casts its shadow and it shows in mirrors, so what is gathered for
 * rays, and what is drawn as the sun sees it, has everything. So does a picture where a run says
 * {@code -Drender.unseen=drawn}, for telling whether anything is missed.
 *
 * @param view the picture's view, where only what is in it has to be drawn; or nothing, and everything has to be
 * @param behind what is known to be hidden in it
 */
public record Seeing(Optional<InView> view, Behind behind) {

    /** For {@code pass}, seen by {@code camera} where it draws a picture. */
    public Seeing(final Pass pass, final Camera camera) {
        this("drawn".equals(System.getProperty("render.unseen")) ? Optional.empty() : pass.aspect().map(
                new Taken(camera)::view), pass::hides);
    }

    /** For a picture {@code aspect} times as wide as it is tall. */
    Seeing(final Camera camera, final double aspect) {
        this(Optional.of(new Taken(camera).view(aspect)), (least, most) -> false);
    }

    /** Whether what lies within {@code box} has to be drawn. */
    public boolean has(final Bounds box) {
        return view.isEmpty() || view.get().lying(box) != Lying.OUT && !hidden(box);
    }

    /** Whether what lies within {@code box}, in view, is known to be behind something else. */
    boolean hidden(final Bounds box) {
        return behind.hides(vector(box.least()), vector(box.most()));
    }

    private Vec3 vector(final Spot at) {
        return new Vec3(at.across(), at.up(), at.along());
    }

    /** A picture taken by a camera. */
    private record Taken(Camera camera) {

        private InView view(final double aspect) {
            final double above = Math.tan(Math.toRadians(camera.fieldOfView()) / 2);
            return new InView(spot(camera.eye()), spot(camera.right()), spot(camera.up()), spot(camera.ahead()),
                    above * aspect, above);
        }

        private Spot spot(final Vec3 at) {
            return new Spot(at.x(), at.y(), at.z());
        }
    }
}
