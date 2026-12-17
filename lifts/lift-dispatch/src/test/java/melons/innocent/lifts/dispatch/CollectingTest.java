package melons.innocent.lifts.dispatch;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Where a car goes next of what it has been asked: on the way it is going first, and everybody in the end. */
class CollectingTest {

    @Test
    void itGoesOnTheWayItIsGoingAndThenTheOther() {
        Requests requests = new Requests().with(2).with(9).with(6).with(1).with(6);
        final List<Integer> went = new ArrayList<>();
        int at = 5;
        int way = 1;
        Optional<Dispatch.Next> next = new Collecting().next(requests, at, way);
        while (next.isPresent()) {
            at = next.get().to();
            way = next.get().way();
            went.add(at);
            requests = requests.without(at);
            next = new Collecting().next(requests, at, way);
        }
        assertEquals(List.of(6, 9, 2, 1), went);
        assertEquals(Optional.empty(), new Collecting().next(new Requests().with(3), 3, 0), "it is there already");
    }
}
