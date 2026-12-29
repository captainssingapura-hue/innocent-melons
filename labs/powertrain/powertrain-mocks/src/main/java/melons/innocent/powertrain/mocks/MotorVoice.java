package melons.innocent.powertrain.mocks;

import melons.innocent.powertrain.alone.Pipes;
import melons.innocent.powertrain.alone.Plumbing;
import melons.innocent.sound.voices.Cylinder;
import melons.innocent.sound.voices.Diesel;
import melons.innocent.sound.voices.Gust;
import melons.innocent.sound.voices.Knock;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.Turbine;
import melons.innocent.sound.voices.Voicing;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * What an engine sounds like, as far as its sheet says: how many cylinders fire, how they take turns, and how long and
 * how wide the pipes of one so large are. A V of two, its cylinders at right angles, fires unevenly; every other engine
 * evenly.
 *
 * <p>Claude's estimates, all of it: a silencer with some eight litres of room to each litre the engine sweeps, and a
 * pipe out of it whose width goes up with that; and a diesel's gusts and its knock, as those of the truck's made diesel
 * come to.
 *
 * @param sheet the engine
 */
record MotorVoice(MotorSheet sheet) {

    private static final double CYCLE = 720;
    /** How far on the second cylinder of a V of two fires. */
    private static final double UNEVEN = 270;
    /** How strongly the second bank fires, beside the first. */
    private static final double SECOND = 0.97;
    private static final double PORT = 12;
    private static final double ROOM = 0.008;
    private static final double LEAST_ROOM = 0.002;
    private static final double ACROSS = 4.2;
    private static final double WIDENS = 0.35;
    /** How much of its way out is before its silencer's own pipe, and over what note a diesel's soaks up the rest. */
    private static final double AFTER = 0.3;
    private static final double DULLS = 350;
    private static final double BLOWDOWN = 60;
    private static final double DIESEL_BLOWDOWN = 90;
    private static final double BREATHES = 360;

    /** Its spec. */
    PistonSpec spec() {
        final double across = ACROSS * Math.pow(sheet.litres(), WIDENS);
        final Pipes pipes = new Pipes(PORT, PORT, PORT, sheet.out(), LEAST_ROOM + ROOM * sheet.litres(), across, AFTER
                * sheet.out(), PORT + 2 * across);
        final Plumbing plumbing = new Plumbing(pipes);
        return new PistonSpec(sheet.title(), CYCLE, cylinders(plumbing), plumbing.silencer(sheet.diesel() ? DULLS
                : Double.POSITIVE_INFINITY), plumbing.tail(), plumbing.intake(), sheet.idle(), sheet.limit(), sheet
                .diesel() ? DIESEL_BLOWDOWN : BLOWDOWN, BREATHES, sheet.blown() ? new Turbine(0.35) : new Turbine(),
                voicing(), sheet.diesel() ? Optional.of(diesel()) : Optional.empty());
    }

    private List<Cylinder> cylinders(final Plumbing plumbing) {
        final List<Cylinder> all = new ArrayList<>();
        for (int turn = 0; turn < sheet.cylinders(); turn++) {
            final boolean second = sheet.laid() != Laid.IN_LINE && turn % 2 == 1;
            final double middle = (sheet.along() - 1) / 2.0;
            final double way = 2 * PORT + Math.abs(place(turn) - middle) * sheet.spacing();
            all.add(new Cylinder(fires(turn), plumbing.hot(way), second ? SECOND : 1));
        }
        return all;
    }

    /** How far through its cycle the one that fires in place {@code turn} does. */
    private double fires(final int turn) {
        return sheet.laid() == Laid.VEE && sheet.cylinders() == 2 ? turn * UNEVEN : turn * CYCLE / sheet.cylinders();
    }

    /**
     * How far along its bank the one that fires in place {@code turn} is: as they do in fours and sixes in line, and
     * else one after another.
     */
    private int place(final int turn) {
        if (sheet.laid() != Laid.IN_LINE) {
            return turn / 2;
        }
        return switch (sheet.cylinders()) {
            case 4 -> List.of(0, 2, 3, 1).get(turn);
            case 6 -> List.of(0, 4, 2, 5, 1, 3).get(turn);
            default -> turn;
        };
    }

    /** One or two cylinders as the twin is; more as a car's, or a truck's. */
    private Voicing voicing() {
        if (sheet.diesel()) {
            return new Voicing(20, 0.1, 0.12, 65);
        }
        return sheet.cylinders() <= 2 ? new Voicing() : sheet.blown() ? new Voicing(3, 0.3, 0.3, 60) : new Voicing(4.5,
                0.3, 0.55, 60);
    }

    private Diesel diesel() {
        return new Diesel(new Gust(164, 90, 0.54, 1.16), 0.154, List.of(new Gust(664, 86, 0.2, 1.17), new Gust(175, 62,
                -0.23, -0.87)), new Knock(0.35, 0.7, 0.35, 0.08, List.of(new Knock.Note(900, 1.2, 0.9), new Knock.Note(
                        2_000, 1.6, 0.8), new Knock.Note(3_600, 2, 0.25))));
    }
}
