package com.example.fxsuite.vulkan.device;

import java.nio.ByteBuffer;

/** How a matrix told to the card a column at a time is read back as rows, four numbers to a row. */
record Rows() {

    private static final int ACROSS = 4;

    /** The matrix told from {@code at} on in {@code told}. */
    double[] of(final ByteBuffer told, final int at) {
        final double[] rows = new double[ACROSS * ACROSS];
        for (int row = 0; row < ACROSS; row++) {
            for (int across = 0; across < ACROSS; across++) {
                rows[row * ACROSS + across] = told.getFloat(at + Float.BYTES * (across * ACROSS + row));
            }
        }
        return rows;
    }
}
