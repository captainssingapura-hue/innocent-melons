package com.example.fxsuite.vulkan.device;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import static org.lwjgl.vulkan.VK13.VK_BUFFER_USAGE_STORAGE_BUFFER_BIT;

/**
 * Lights kept on the card for the looks that are lit by them, as numbers: whatever {@link #filled} was last handed,
 * which the kit only keeps and does not read. A look reads them where its layouts say they are bound. Made with
 * nothing in it, every number nothing; room is made as more is handed it, and what is handed again in as much room
 * is written over what was there.
 */
public final class Lamps implements AutoCloseable {

    /** How many numbers there is room for to begin with. */
    private static final int FIRST = 64;
    private static final int NUMBER = Float.BYTES;

    private final Reach reach;
    private Bytes bytes;
    private int room;

    Lamps(final Reach reach) {
        this.reach = reach;
        this.room = FIRST;
        this.bytes = new Bytes(reach, "lights", NUMBER * FIRST, VK_BUFFER_USAGE_STORAGE_BUFFER_BIT);
        filled(new float[0]);
    }

    /**
     * Its numbers made {@code numbers}, the rest of its room nothing, for the frames drawn from now on. Drawn
     * frames are waited for before another is drawn, so what one was drawn with is never written over under it.
     */
    public Lamps filled(final float[] numbers) {
        if (numbers.length > room) {
            bytes.close();
            room = Math.max(numbers.length, 2 * room);
            bytes = new Bytes(reach, "lights", NUMBER * room, VK_BUFFER_USAGE_STORAGE_BUFFER_BIT);
        }
        final ByteBuffer written = ByteBuffer.allocate(NUMBER * room).order(ByteOrder.LITTLE_ENDIAN);
        written.asFloatBuffer().put(numbers);
        bytes.filled(written);
        return this;
    }

    /** Where they are kept now, as a look is set to read them: other bytes, once there has been more room to make. */
    Bytes bytes() {
        return bytes;
    }

    @Override
    public void close() {
        bytes.close();
    }
}
