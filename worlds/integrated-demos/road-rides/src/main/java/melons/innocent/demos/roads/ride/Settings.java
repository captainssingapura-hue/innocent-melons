package melons.innocent.demos.roads.ride;

import java.util.OptionalDouble;
import java.util.Set;

import melons.innocent.core.onboard.Held;

/**
 * What an aeroplane's autopilot is set to in the console, as a step holds it: each only once it has been moved from
 * where its dial begins, and from then on.
 *
 * @param held what the step holds
 */
record Settings(Set<String> held) {

    /** What a step holds for each, the figure after it: degrees, metres over where it was begun, kilometres an hour. */
    static final String HEADING = "SET-HEADING-";
    static final String HEIGHT = "SET-HEIGHT-";
    static final String SPEED = "SET-SPEED-";
    private static final double KMH = 3.6;

    Settings {
        held = Set.copyOf(held);
    }

    private OptionalDouble of(final String what) {
        return held.stream().filter(one -> one.startsWith(what)).mapToDouble(one ->
                Double.parseDouble(one.substring(what .length()))).findFirst();
    }

    /** Whether anything is set otherwise than {@code before} it, or first. */
    boolean moved(final Settings before) {
        return moved(before, HEADING) || moved(before, HEIGHT) || moved(before, SPEED);
    }

    private boolean moved(final Settings before, final String what) {
        return of(what).isPresent() && !of(what).equals(before.of(what));
    }

    /** {@code now} with what of it is set otherwise than before, begun over what lies so high. */
    Held set(final Held now, final Settings before, final double ground) {
        return new Held(moved(before, HEADING) ? Math.toRadians(of(HEADING).orElseThrow()) : now.heading(),
                moved(before, HEIGHT) ? ground + of(HEIGHT).orElseThrow() : now.high(), moved(before, SPEED) ?
                        of(SPEED).orElseThrow() / KMH : now.speed());
    }
}
