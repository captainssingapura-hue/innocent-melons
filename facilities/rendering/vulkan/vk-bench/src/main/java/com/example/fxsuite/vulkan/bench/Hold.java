package com.example.fxsuite.vulkan.bench;

import java.util.concurrent.locks.ReentrantLock;

/**
 * What holds a run still while one thread reads it and another would step it: the lock round everything a run
 * keeps, and every place's readying. The simulation's thread holds it for each tick, while the run steps (a tick
 * takes some tenths of a thousandth of a second); the card's thread holds it while a picture reads the run and its
 * place: from handing the keys over until the last command of that picture that reads the run is written down, which
 * is before the card is waited for or the picture shown; or, for a run that hands over a value, only until the
 * value is taken and the place readied, where the place is drawn apart from the run ({@link Place#apart}). It is fair,
 * so a tick waiting for it has it the moment a picture lets it go.
 */
final class Hold implements Held {

    private final ReentrantLock lock = new ReentrantLock(true);

    @Override
    public void held() {
        if (!lock.isHeldByCurrentThread()) {
            lock.lock();
        }
    }

    @Override
    public void let() {
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }

    /** Whether this thread holds it. */
    boolean mine() {
        return lock.isHeldByCurrentThread();
    }
}
