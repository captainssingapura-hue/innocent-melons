package melons.innocent.lifts.dispatch;

import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Which of a bank's cars comes to somebody who calls at a landing: one that is to stop there already, or else the one
 * that is soonest free to come, as far as that can be told of where each is going and what else it has been asked.
 */
public record Nearest() {

    /** How many landings' way a stop takes, about. */
    private static final int STOP = 4;

    /**
     * A car, as whoever chooses sees it.
     *
     * @param toward   the landing it stands at, or is on its way to
     * @param requests what it has been asked
     */
    public record Car(int toward, Requests requests) {
    }

    /** Which of {@code cars} comes to {@code landing}: the first of those that are alike. */
    public int of(final List<Car> cars, final int landing) {
        return IntStream.range(0, cars.size()).boxed().min(Comparator.comparingInt(at -> cost(cars.get(at), landing)))
                .orElseThrow();
    }

    private int cost(final Car car, final int landing) {
        return car.requests().landings().contains(landing) ? -1
                : Math.abs(car.toward() - landing) + STOP * car.requests().landings().size();
    }
}
