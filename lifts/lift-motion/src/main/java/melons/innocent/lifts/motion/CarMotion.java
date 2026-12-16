package melons.innocent.lifts.motion;

import melons.innocent.core.mechanism.Carriage;
import melons.innocent.core.mechanism.Confined;
import melons.innocent.core.mechanism.Drive;

import java.util.List;

/**
 * The engine of one car, a flight confined to a shaft: it knows the car's length and weight, what hangs against it and
 * what drives it, where its landings are and how long its doors take, and no more. It is safe whatever it is told: it
 * goes only with its doors shut, and opens them only level with a landing. With more in it than it may carry it keeps
 * them open.
 *
 * @param body     the car as a body: its length along the shaft and its weight
 * @param drive    what drives it
 * @param eases    how quickly its gathering of speed changes
 * @param room     how long the shaft is
 * @param landings how far each landing is over the lowest, in order
 * @param rated    how much may be in it
 * @param opens    how long its doors take to open, and to shut, in seconds
 * @param waits    how long they stand open
 */
public record CarMotion(Carriage body, Drive drive, double eases, double room, List<Double> landings, double rated,
                        double opens, double waits) {

    public CarMotion {
        landings = List.copyOf(landings);
        if (new Confined(body, drive, room, 1).most() < landings.getLast() - 1e-6) {
            throw new IllegalArgumentException("a shaft " + room + " long lets the car no higher than its top landing");
        }
    }

    /** How far over the lowest landing the car is. */
    public double far(final Going now, final double seconds) {
        return switch (now) {
            case Going.Standing standing -> landings.get(standing.at());
            case Going.Running running -> running.run().at(running.gone() * seconds);
            case Going.Stopped stopped -> stopped.far();
        };
    }

    /** {@code now} a tick of so many {@code seconds} on. */
    public Going stepped(final Going now, final Wanted told, final double seconds) {
        return switch (now) {
            case Going.Standing standing -> stood(standing, told, seconds);
            case Going.Running running -> {
                if (told.held()) {
                    yield new Going.Stopped(far(now, seconds), running.to());
                }
                final long gone = running.gone() + 1;
                yield gone * seconds >= running.run().seconds() ? new Going.Standing(running.to(), 0, false, 0)
                        : new Going.Running(running.run(), running.to(), gone);
            }
            case Going.Stopped stopped -> told.held() ? stopped
                    : new Going.Running(run(stopped.far(), stopped.to(), told.load()), stopped.to(), 1);
        };
    }

    private Going stood(final Going.Standing now, final Wanted told, final double seconds) {
        final boolean opened = told.opens() || told.blocked() && now.shuts() || told.load() > rated;
        final boolean shuts = !opened && now.shuts();
        final double step = seconds / opens;
        if (!shuts) {
            // something in the way of a door that opens holds it where it is
            final double open = told.blocked() && !now.shuts() ? now.open() : Math.min(1, now.open() + step);
            final long stood = open < 1 || opened ? 0 : now.stood() + 1;
            return new Going.Standing(now.at(), open, stood * seconds >= waits, stood);
        }
        if (now.open() > 0) {
            return new Going.Standing(now.at(), Math.max(0, now.open() - step), true, 0);
        }
        if (told.to().isPresent() && told.to().getAsInt() != now.at() && !told.held()) {
            return new Going.Running(run(landings.get(now.at()), told.to().getAsInt(), told.load()),
                    told.to().getAsInt(), 1);
        }
        return now.equals(new Going.Standing(now.at())) ? now : new Going.Standing(now.at());
    }

    /** The way there, gathering speed as quickly as it can both ways with so much in it, and no more than is easy. */
    private Run run(final double from, final int to, final double load) {
        final Confined confined = new Confined(body, drive, room, 1);
        return new Run(from, landings.get(to), drive.fastest(),
                Math.min(confined.gathers(1, load), confined.gathers(-1, load)), eases);
    }
}
