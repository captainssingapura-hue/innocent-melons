package com.example.fxsuite.vulkan.device;

/**
 * Where the card's thread's time goes in what it asks of the card, added up as it is spent and taken whole: getting
 * a window's picture from the screen, writing the commands that draw it (and whatever whoever draws does meanwhile),
 * the card doing them till it is done, and handing the picture to the screen. Of the card's thread alone, as
 * everything of the card is.
 */
final class Spending {

    private static final double MILLION = 1e6;

    private long gotten;
    private long recorded;
    private long done;
    private long shown;
    private int sent;

    /** So many thousand-millionths of a second spent getting a picture from the screen. */
    void gotten(final long nanos) {
        gotten += nanos;
    }

    /** So many spent writing one sending's commands. */
    void recorded(final long nanos) {
        recorded += nanos;
        sent++;
    }

    /** So many spent while the card did one sending's commands, till it was done. */
    void done(final long nanos) {
        done += nanos;
    }

    /** So many spent handing a picture to the screen. */
    void shown(final long nanos) {
        shown += nanos;
    }

    /** All that was spent since this was last taken, and the count begun again. */
    Spent taken() {
        final Spent spent = new Spent(gotten / MILLION, recorded / MILLION, done / MILLION, shown / MILLION, sent);
        gotten = 0;
        recorded = 0;
        done = 0;
        shown = 0;
        sent = 0;
        return spent;
    }
}
