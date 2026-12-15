package com.example.fxsuite.vulkan.bench.subject;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * A sword, as it is held in a hand: a straight blade of steel on a bronze guard, a dark grip and a bronze pommel.
 * It is placed by its grip, where the hand closes, and held upright leaning a little ahead, as one carries a
 * sword at the ready while walking. Every size of it is for a figure 1.88 m tall.
 *
 * @param times how many times that size the figure holding it is
 */
public record Sword(double times) {

    /** How far ahead of upright it is held, degrees. */
    private static final double READY = 24;

    /** Its parts, its grip at {@code palm} in the frame of the figure holding it. */
    public List<Courier.Placed> at(final Vec3 palm) {
        final Mat4 held = new Mat4(palm).times(new Turned(new Vec3(1, 0, 0), READY).matrix())
                .times(new Sized(times).matrix());
        return List.of(part(held, Tone.JOINT, 3, 14, 3, 0),
                part(held, Tone.BRONZE, 4.6, 3, 4.6, -8.5),
                part(held, Tone.BRONZE, 17, 2.4, 4.2, 8.2),
                part(held, Tone.STEEL, 4.4, 84, 1.1, 51.4));
    }

    /** One box of it, so big, its middle so far up the sword from the grip. */
    private Courier.Placed part(final Mat4 held, final Tone tone, final double across, final double up,
                                final double along, final double above) {
        return new Courier.Placed(tone, held.times(new Mat4(new Vec3(0, above, 0)))
                .times(new Sized(across, up, along).matrix()));
    }
}
