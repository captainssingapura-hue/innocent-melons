package melons.innocent.ropeways.carriers;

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

import java.util.List;

/**
 * The great wheel at an end of a line and what turns it or keeps its rope taut, put together of parts: the wheel
 * lying level, the rope in its rim; its shaft, upright through its hub; and over it the drive, or the carriage that
 * is drawn back to keep the rope taut. Its own frame: the hub at the origin at the rope's height, the line leaving
 * ahead, in centimetres.
 *
 * @param gauge  how far apart the rope's two sides are: the wheel is as much across
 * @param drives whether the drive is on it, or the tension carriage
 */
public record GreatWheel(double gauge, boolean drives) {

    private static final int ROUND = 36;

    private Part wheel() {
        final Shapes shapes = new Shapes(ROUND);
        final double reach = gauge / 2;
        return new Part("bullwheel", Group.FRAME, false, List.of(new Point("hub", new Vec3(0, 0, 0)), new Point("rim",
                new Vec3(reach, 0, 0))), shapes.joined(List.of(shapes.drum(new Vec3(0, -4, 0), new Vec3(0, 4, 0), reach), shapes.drum(
                        new Vec3(0, -6, 0), new Vec3(0, 6, 0), reach * 0.22), shapes.box(new Vec3(0, 0, 0),
                                2 * reach - 10, 5, 12), shapes.box(new Vec3(0, 0, 0), 12, 5, 2 * reach - 10))),
                new Made(Material.STEEL, false)).as(new RopewayParts.Bullwheel());
    }

    private Part shaft() {
        return new Part("wheel shaft", Group.FRAME, false, List.of(new Point("wheel", new Vec3(0, 0, 0)), new Point(
                "top", new Vec3(0, 90, 0))), new Shapes(12).drum(new Vec3(0, -20, 0), new Vec3(0, 90, 0), 16),
                new Made(Material.STEEL, false)).as(new RopewayParts.Shaft());
    }

    private Part over() {
        final Shapes shapes = new Shapes(12);
        final Part unit = drives
                ? new Part("drive unit", Group.FRAME, false, List.of(new Point("shaft", new Vec3(0, 90, 0))),
                        shapes.joined(List.of(shapes.box(new Vec3(0, 140, 0), 150, 100, 150), shapes.drum(new Vec3(0,
                                140, 75), new Vec3(0, 140, 230), 42))), new Made(Material.IRON, false)).as(
                                        new RopewayParts.DriveUnit())
                : new Part("tension carriage", Group.FRAME, false, List.of(new Point("shaft", new Vec3(0, 90, 0))),
                        shapes.joined(List.of(shapes.box(new Vec3(0, 115, 0), 130, 50, 220), shapes.drum(new Vec3(0,
                                115, -110), new Vec3(0, 115, -330), 14))), new Made(Material.IRON, false)).as(
                                        new RopewayParts.TensionCarriage());
        return unit;
    }

    /** It, put together: the wheel carrying its shaft, the shaft what is over it. */
    public Platform platform() {
        final Part wheel = wheel();
        final Part shaft = shaft();
        return new Platform(drives ? "a drive wheel" : "a return wheel", wheel, List.of(new Connection(
                "shaft through the hub", wheel, "hub", shaft, "wheel", Joining.HINGE), new Connection(
                        "what is over the wheel, on its shaft", shaft, "top", over(), "shaft", Joining.BOLTED)));
    }
}
