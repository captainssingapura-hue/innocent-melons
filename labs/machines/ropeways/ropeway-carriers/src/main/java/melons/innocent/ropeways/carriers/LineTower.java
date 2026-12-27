package melons.innocent.ropeways.carriers;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.core.Point;
import melons.innocent.ropeways.existences.RopewayParts;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.List;

/**
 * A tower of a line, put together of parts as a carrier is: a round shaft, a cross arm on its head, and at each end
 * of the arm a beam along the rope carrying a train of sheaves the rope runs over. Its own frame: its foot on the
 * ground at the origin, the line running ahead, in centimetres; the rope lies on its sheaves as high as it is tall.
 *
 * @param tall  how high over its foot it holds the rope
 * @param gauge how far apart the rope's two sides are
 */
public record LineTower(double tall, double gauge) {

    private static final int ROUND = 12;
    private static final double SHEAVE = 18;
    private static final double BEAM = 360;
    private static final int TRAIN = 4;

    public LineTower {
        if (!(tall >= 200) || !(gauge >= 250)) {
            throw new IllegalArgumentException("a tower stands two metres and more, its ropes 250 cm apart and more");
        }
    }

    /** How thick its shaft is at its foot: thicker the taller. */
    public double thick() {
        return Math.max(28, Math.min(70, tall / 28));
    }

    private double arm() {
        return tall + 34;
    }

    private Part shaft() {
        final Shapes shapes = new Shapes(ROUND);
        final double thick = thick();
        return new Part("shaft", Group.FRAME, false, List.of(new Point("foot", new Vec3(0, 0, 0)), new Point("head",
                new Vec3(0, arm(), 0))), shapes.joined(List.of(shapes.drum(new Vec3(0, -100, 0), new Vec3(0,
                        tall * 0.5, 0), thick), shapes.drum(new Vec3(0, tall * 0.5, 0), new Vec3(0, arm() + 14, 0),
                                thick * 0.8), shapes.drum(new Vec3(0, -100, 0), new Vec3(0, 12, 0), thick * 1.6))),
                new Made(Material.STEEL, false)).as(new RopewayParts.Shaft());
    }

    private Part crossArm() {
        final double half = gauge / 2;
        return new Part("cross arm", Group.FRAME, false, List.of(new Point("shaft", new Vec3(0, arm(), 0)), new Point(
                "left", new Vec3(-half, arm(), 0)), new Point("right", new Vec3(half, arm(), 0))), new Shapes(ROUND)
                        .box(new Vec3(0, arm(), 0), gauge + 60, 26, 22), new Made(Material.STEEL, false)).as(
                                new RopewayParts.CrossArm());
    }

    private Part beam(final String side, final double at) {
        final Shapes shapes = new Shapes(ROUND);
        final double high = tall - SHEAVE;
        return new Part(side + " sheave beam", Group.FRAME, false, List.of(new Point("arm", new Vec3(at, arm(), 0)),
                new Point("sheaves", new Vec3(at, high, 0))), shapes.joined(List.of(shapes.box(new Vec3(at + 14, high,
                        0), 8, 16, BEAM), shapes.box(new Vec3(at + 14, (arm() + high) / 2, 0), 10, arm() - high,
                                14))), new Made(Material.STEEL, false)).as(new RopewayParts.SheaveBeam());
    }

    private Part sheaves(final String side, final double at) {
        final Shapes shapes = new Shapes(ROUND);
        final double high = tall - SHEAVE;
        final List<Mesh> train = new ArrayList<>();
        for (int wheel = 0; wheel < TRAIN; wheel++) {
            final double along = -BEAM / 2 + BEAM * (wheel + 0.5) / TRAIN;
            train.add(shapes.drum(new Vec3(at - 5, high, along), new Vec3(at + 9, high, along), SHEAVE));
        }
        return new Part(side + " sheaves", Group.FRAME, false, List.of(new Point("beam", new Vec3(at, high, 0)),
                new Point("rope", new Vec3(at, tall, 0))), shapes.joined(train), new Made(Material.RUBBER, false)).as(
                        new RopewayParts.Sheave());
    }

    /** It, put together: the shaft carrying the arm, the arm a beam at each end, each beam its sheaves. */
    public Platform platform() {
        final Part shaft = shaft();
        final Part arm = crossArm();
        final List<Connection> joined = new ArrayList<>(List.of(new Connection("arm on the shaft's head", shaft,
                "head", arm, "shaft", Joining.BOLTED)));
        for (final String side : List.of("left", "right")) {
            final Part beam = beam(side, side.equals("left") ? -gauge / 2 : gauge / 2);
            joined.add(new Connection(side + " beam under the arm", arm, side, beam, "arm", Joining.HINGE));
            joined.add(new Connection(side + " sheaves on their beam", beam, "sheaves", sheaves(side, side.equals(
                    "left") ? -gauge / 2 : gauge / 2), "beam", Joining.BOLTED));
        }
        return new Platform("a line tower " + Math.round(tall / 100) + " m tall", shaft, joined);
    }
}
