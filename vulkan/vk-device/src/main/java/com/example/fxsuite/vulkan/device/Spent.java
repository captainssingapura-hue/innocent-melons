package com.example.fxsuite.vulkan.device;

/**
 * Where the card's thread's time went in what it asked of the card, between two askings of the card
 * ({@link Card#spent()}), in thousandths of a second: so that slow drawing is told from a slow card and from a
 * screen that is waited on. Every sending counts, the sun's picture and the gathering for rays as well as the frame,
 * and a mesh put on the card too.
 *
 * @param gotten   getting a window's picture from the screen, which waits while the screen still shows them all
 * @param recorded writing the commands, and whatever whoever draws did meanwhile
 * @param done     the card doing them, from their being sent till every one was done
 * @param shown    handing a window's picture to the screen
 * @param sent     how many sendings there were
 */
public record Spent(double gotten, double recorded, double done, double shown, int sent) {

    /** The screen's part: getting its picture and handing it back. */
    public double screen() {
        return gotten + shown;
    }
}
