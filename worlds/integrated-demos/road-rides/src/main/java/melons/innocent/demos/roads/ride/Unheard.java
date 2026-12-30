package melons.innocent.demos.roads.ride;

import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Rate;
import melons.innocent.sound.core.Sounded;
import melons.innocent.sound.core.Voice;
import melons.innocent.sound.voices.EngineFacts;

/** The voice of an engine there is no voice of yet: nothing. */
record Unheard() implements Voice<EngineFacts, Unheard> {

    @Override
    public Unheard rest() {
        return this;
    }

    @Override
    public Sounded<Unheard> sounded(final Unheard before, final EngineFacts was, final EngineFacts now,
                                    final Tick tick) {
        return new Sounded<>(this, new Block(new Rate().perStep()));
    }
}
