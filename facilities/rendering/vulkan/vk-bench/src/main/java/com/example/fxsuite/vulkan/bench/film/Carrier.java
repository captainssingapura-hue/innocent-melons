package com.example.fxsuite.vulkan.bench.film;

import java.util.Locale;
import java.util.Optional;

/** What a film's camera is carried by, from one cut to the next. */
public enum Carrier {

    /** The game's own camera, as whoever played it had it. */
    PLAYED("As it was played", false) {
        @Override
        String shot(final double away) {
            return "as played";
        }
    },
    /** Standing where it is put, turning after what the film is of. */
    TRIPOD("On a tripod", false) {
        @Override
        String shot(final double away) {
            return "fixed";
        }
    },
    /** Level with it, to its right. */
    BESIDE("Beside it", true) {
        @Override
        String shot(final double away) {
            return offset(away, away / 8, away / 5);
        }
    },
    /** Looked back at from ahead of it. */
    AHEAD("From ahead, looking back", true) {
        @Override
        String shot(final double away) {
            return offset(away / 3, away / 5, away);
        }
    },
    /** Slowly round it. */
    ROUND("Slowly round it", true) {
        @Override
        String shot(final double away) {
            return String.format(Locale.ROOT, "orbit distance=%.2f height=%.2f speed=12", away, away / 4);
        }
    },
    /** By a drone as film crews fly: nimble, and no match for what is fast. */
    DRONE("By a drone", false) {
        @Override
        String shot(final double away) {
            return flown(away);
        }

        @Override
        public Optional<Weight> weight() {
            return Optional.of(new Weight(25, 7, 6, 1.5, 0.25, 3, 0));
        }
    },
    /** By a helicopter: fast, in wide slow curves, best with a long lens. */
    HELICOPTER("By a helicopter", false) {
        @Override
        String shot(final double away) {
            return flown(away);
        }

        @Override
        public Optional<Weight> weight() {
            return Optional.of(new Weight(75, 9, 4, 0.75, 0.6, 15, 0.0016));
        }
    };

    private final String called;
    private final boolean follows;

    Carrier(final String called, final boolean follows) {
        this.called = called;
        this.follows = follows;
    }

    /** Whether it goes where what the film is of goes, so many metres from it. */
    public boolean follows() {
        return follows;
    }

    /** What it can do, where it is flown: nothing, where it is not. */
    public Optional<Weight> weight() {
        return Optional.empty();
    }

    /** Whether it is flown. */
    public boolean flies() {
        return weight().isPresent();
    }

    String flown(final double away) {
        return String.format(Locale.ROOT, "flown by=%s away=%.2f", name(), away);
    }

    /** Its shot, as a list of shots has it, but for where a tripod stands; {@code away} metres off. */
    abstract String shot(double away);

    String offset(final double right, final double up, final double ahead) {
        return String.format(Locale.ROOT, "beside offset=%.2f,%.2f,%.2f", right, up, ahead);
    }

    /** What it is called. */
    @Override
    public String toString() {
        return called;
    }
}
