package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.flight.Barred;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;

/**
 * A figure on its jets kept out of a setting's sub-worlds: a step is taken one way at a time, across, then up, then
 * along, and each way is taken only if there is then room for the figure's box. Whether there is room is asked of
 * the setting, which answers by the pair of kinds: of a block of flats by its own walls, floors and columns,
 * so the figure goes through any opening it fits and stops against a wall and slides along it; of the elevated
 * road by its plain metre blocks. One with no room where it already is goes where it will, so that it can come out.
 * Streets keep nothing out.
 *
 * @param setting what it flies in
 */
public record KeptOut(Setting setting) implements Barred {

    @Override
    public Vec3 allowed(final Vec3 from, final Vec3 to) {
        if (!free(from)) {
            return to;
        }
        Vec3 at = from;
        final Vec3 across = new Vec3(to.x(), at.y(), at.z());
        at = free(across) ? across : at;
        final Vec3 up = new Vec3(at.x(), to.y(), at.z());
        at = free(up) ? up : at;
        final Vec3 along = new Vec3(at.x(), at.y(), to.z());
        return free(along) ? along : at;
    }

    @Override
    public double clear(final Vec3 from, final Vec3 to) {
        return setting.clear(new Spot(from.x(), from.y(), from.z()), new Spot(to.x(), to.y(), to.z()));
    }

    private boolean free(final Vec3 feet) {
        return setting.barring(setting.figure(new Spot(feet.x(), feet.y(), feet.z()))).isEmpty();
    }
}
