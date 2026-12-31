package com.example.fxsuite.vulkan.bench;

import java.util.List;

/**
 * Where a walk is told of and set from, while it goes: a JavaFX window of its own, unless whoever runs it has a console
 * open already and has the walk told in that ({@link Walk#told}). Told from the card's thread. Closed when the walk
 * ends, whichever way it does.
 */
public interface Console extends AutoCloseable {

    /** Told how it goes. */
    void told(Told told);

    /** Told the moment the sky's clock has come to and where the sun and the moon stand. */
    void sky(String said);

    @Override
    void close();

    /** One opened for a walk, once its place is on the card and just before its first picture. */
    interface Opening {

        /** Of {@code subject}, on the card's thread. */
        Console opened(Subject subject);
    }

    /**
     * What there is to tell of a walk and to set of it.
     *
     * @param asked    what it is asked through: its light, and to stop
     * @param card     what the card is called
     * @param keys     what the keys and the mouse do, line by line
     * @param dials    the place's figures that may be set while it goes
     * @param panel    what whoever moves in it offers of itself
     * @param arranged how its windows are arranged over the screens
     * @param deck     what it is stopped by, recorded and played again
     */
    record Subject(Asked asked, String card, List<String> keys, List<Dial> dials, Panel panel,
                   Arranged arranged, Deck deck) {

        public Subject {
            keys = List.copyOf(keys);
            dials = List.copyOf(dials);
        }
    }
}
