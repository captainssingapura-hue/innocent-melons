package com.example.fxsuite.vulkan.layout;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * A block's bytes being filled, a field at a time by name, each set where the layout says it goes. A field the layout
 * has not, a field given the wrong number of numbers, and a block handed over with a field never set are each
 * refused: what reaches the card is whole, and where the shader will look for it.
 */
public final class Filling {

    private final Layout layout;
    private final ByteBuffer bytes;
    private long set;

    /** {@code layout}'s block, nothing of it set yet. */
    public Filling(final Layout layout) {
        this.layout = layout;
        this.bytes = ByteBuffer.allocate(layout.blockBytes()).order(ByteOrder.LITTLE_ENDIAN);
    }

    /** The layout whose block this is. */
    public Layout layout() {
        return layout;
    }

    /** The field called {@code name} set to {@code numbers}, each made single; this, to set the next. */
    public Filling with(final String name, final double... numbers) {
        final int place = layout.place(name);
        final Field field = layout.fields().get(place);
        if (numbers.length != field.kind().numbers()) {
            throw new IllegalArgumentException(layout.name() + "." + name + " is " + field.kind().numbers()
                    + " numbers, not " + numbers.length);
        }
        final int at = layout.blockAt(name);
        for (int k = 0; k < numbers.length; k++) {
            bytes.putFloat(at + Float.BYTES * k, (float) numbers[k]);
        }
        set |= 1L << place;
        return this;
    }

    /** What the field called {@code name} was set to, as the block keeps it, single. */
    public double[] numbers(final String name) {
        final int place = layout.place(name);
        if ((set & 1L << place) == 0) {
            throw new IllegalStateException(layout.name() + "." + name + " was never set");
        }
        final double[] numbers = new double[layout.fields().get(place).kind().numbers()];
        final int at = layout.blockAt(name);
        for (int k = 0; k < numbers.length; k++) {
            numbers[k] = bytes.getFloat(at + Float.BYTES * k);
        }
        return numbers;
    }

    /** The block, whole: its bytes, from the first, not to be written to. */
    public ByteBuffer filled() {
        for (int place = 0; place < layout.fields().size(); place++) {
            if ((set & 1L << place) == 0) {
                throw new IllegalStateException(layout.name() + "." + layout.fields().get(place).name()
                        + " was never set");
            }
        }
        return bytes.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN).rewind();
    }
}
