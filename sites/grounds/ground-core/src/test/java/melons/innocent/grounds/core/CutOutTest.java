package melons.innocent.grounds.core;

import melons.innocent.building.mocks.Housing;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A piece cut out of a land's heights: the same land said from its own middle, with what is within it and no more. */
class CutOutTest {

    /** A land with a house, a tree and a sheet of water at each of three spots along a line. */
    private record Three() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return across / 10 + along / 100;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }

        @Override
        public Ground cover(final double across, final double along, final double high, final double upward) {
            return across > 900 ? Ground.SOIL : Ground.GRASS;
        }

        private List<Spot> spots(final DoubleBinaryOperator high) {
            return List.of(-3_000.0, 0.0, 1_000.0).stream().map(x -> new Spot(x, high.applyAsDouble(x, 200), 200))
                    .toList();
        }

        @Override
        public List<Housed> houses(final DoubleBinaryOperator high) {
            return spots(high).stream().map(spot -> new Housed(spot, 10, 1, Housing.COTTAGE)).toList();
        }

        @Override
        public List<Grown> grown(final DoubleBinaryOperator high) {
            return spots(high).stream().map(spot -> new Grown(spot, new Spot(0, 1, 0), 0, 1, Growing.CONIFER)).toList();
        }

        @Override
        public List<Still.Lying> waters(final DoubleBinaryOperator high) {
            return List.of(new Still.Lying(new Spot(0, 0, 0), spots(high).stream().map(spot -> new Still.Wet(List.of(
                    spot, spot.plus(new Spot(10, 0, 0)), spot.plus(new Spot(0, 0, 10))), List.of(1.0, 2.0, 3.0)))
                    .toList()));
        }
    }

    @Test
    void whatIsAtASpotOfThePieceIsWhatIsAtThatSpotOfTheWhole() {
        final Heights piece = new CutOut(new Three(), 1_000, 100, 2_400, 800);
        assertEquals(new Three().high(1_250, 150), piece.high(250, 50));
        assertEquals(Ground.SOIL, piece.cover(0, 0, 0, 1));
        assertEquals(Ground.GRASS, piece.cover(-200, 0, 0, 1));
        assertEquals(List.of(new Spot(-1_000, 2, 100), new Spot(0, 102, 100)), piece.houses(piece::high).stream().map(
                Housed::foot).toList(), "the two within it, said from its middle and as high as it says");
        assertEquals(2, piece.grown(piece::high).size());
        final List<Still.Lying> waters = piece.waters(piece::high);
        assertEquals(1, waters.size());
        assertEquals(2, waters.getFirst().pieces().size());
        assertEquals(List.of(1.0, 2.0, 3.0), waters.getFirst().pieces().getFirst().deep());
    }

    @Test
    void aPieceOfAPieceIsAPieceOfTheWhole() {
        final Heights twice = new CutOut(new CutOut(new Three(), 1_000, 100, 2_400, 800), -900, 50, 400, 400);
        final Heights once = new CutOut(new Three(), 100, 150, 400, 400);
        assertEquals(once.high(30, 40), twice.high(30, 40), 1e-9);
        assertEquals(once.houses(once::high).size(), twice.houses(twice::high).size());
        assertEquals(once.houses(once::high).getFirst().foot().across(), twice.houses(twice::high).getFirst().foot()
                .across(), 1e-9);
    }
}
