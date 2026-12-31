package com.example.fxsuite.vulkan.bench;

import java.util.Optional;

/** Whoever has films made, told how they go. On the thread they are made on. */
public interface Making {

    /** Told what is being done of {@code film}, {@code doing}, now and then: whether to go on with it. */
    boolean goes(Filmed film, String doing);

    /** {@code film} is made; or it is not, and why. */
    void over(Filmed film, Optional<String> why);
}
