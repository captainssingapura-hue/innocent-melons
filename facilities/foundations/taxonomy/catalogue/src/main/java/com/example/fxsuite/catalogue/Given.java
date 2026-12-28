package com.example.fxsuite.catalogue;

import java.util.function.Supplier;

/**
 * Something a design gives: what it is handed over as, and how it is had. It is made when it is asked for and not
 * before, since a catalogue is read through far more often than anything in it is looked at.
 *
 * @param as   what it is handed over as
 * @param made how it is had
 * @param <T>  what it is handed over as
 */
public record Given<T>(Class<T> as, Supplier<? extends T> made) {

    /** It, made. */
    public T had() {
        return as.cast(made.get());
    }
}
