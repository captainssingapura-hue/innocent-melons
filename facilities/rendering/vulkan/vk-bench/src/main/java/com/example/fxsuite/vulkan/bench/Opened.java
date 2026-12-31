package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Desk;
import com.example.fxsuite.vulkan.device.Window;
import com.example.fxsuite.vulkan.shade.Laid;

/**
 * What a walk in its windows has open for as long as it lasts, whichever run is gone through in it.
 *
 * @param desk     the desk its window stands on
 * @param card     the card
 * @param window   its window
 * @param laid     the layouts of every look
 * @param staged   what a frame is drawn of
 * @param asked    what it is asked
 * @param shaded   how wide the ground the sun's picture covers round the lead is, in centimetres
 * @param console  where it is told of
 * @param arranged how its windows are arranged
 * @param deck     what a run is stopped by, recorded and played again
 */
record Opened(Desk desk, Card card, Window window, Laid laid, Staged staged, Asked asked, double shaded,
              Console console, Arranged arranged, Deck deck) {

    /** How a frame is drawn of it, under {@code skies}, {@code captions} laid over it. */
    Picturing picturing(final Skies skies, final Captions captions) {
        return new Picturing(staged, skies, asked, laid, shaded, captions);
    }

    /** Whether it goes on: nobody has closed its window or asked it to stop. */
    boolean goes() {
        return window.open() && !asked.stopped();
    }
}
