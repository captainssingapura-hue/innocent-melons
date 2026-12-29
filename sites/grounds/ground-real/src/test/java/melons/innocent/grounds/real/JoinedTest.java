package melons.innocent.grounds.real;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JoinedTest {

    private final MappedWaters.At a = new MappedWaters.At(1, 1);
    private final MappedWaters.At b = new MappedWaters.At(1, 2);
    private final MappedWaters.At c = new MappedWaters.At(2, 2);
    private final MappedWaters.At d = new MappedWaters.At(2, 1);
    private final MappedWaters.At far = new MappedWaters.At(9, 9);

    @Test
    void theLinesOfAShoreAreOneInWhateverOrderAndWhicheverWayRoundTheyAreDrawn() {
        final List<List<MappedWaters.At>> all = new Joined(List.of(List.of(a, b), List.of(d, c), List.of(a, d), List.of(
                b, c))).all();
        assertEquals(1, all.size());
        assertEquals(5, all.getFirst().size());
        assertEquals(all.getFirst().getFirst(), all.getFirst().getLast(), "closed");
    }

    @Test
    void whatIsNotJoinedStaysByItself() {
        assertEquals(List.of(List.of(a, b, c), List.of(d, far)), new Joined(List.of(List.of(b, c), List.of(d, far), List
                .of(a, b))).all());
    }
}
