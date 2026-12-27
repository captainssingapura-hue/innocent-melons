package melons.innocent.workspace.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** A workspace's rules: whatever is moved, split, torn off or closed, each tab is in one pane and no pane is idle. */
class LayoutTest {

    private static final double HALF = 0.5;

    /** Launch, Place and Light on the left; Timing over Keys on the right. */
    private final Layout usual = new Layout(new Split(true, 0.6, new Pane("Launch", "Place", "Light"), new Split(false,
            0.7, new Pane("Timing"), new Pane("Keys"))));
    private final Stand stand = new Stand(100, 80, 400, 300);

    @Test
    void aTabMovedIsShownWhereItComesAndTheOneBesideItWhereItWas() {
        final Layout moved = usual.showing("Light").moved("Light", new Where(0, 1));

        assertEquals(new Pane("Launch", "Place").showing("Place"), moved.pane(new Where(0, 0)));
        assertEquals(new Pane("Timing", "Light").showing("Light"), moved.pane(new Where(0, 1)));
    }

    @Test
    void aPaneLeftEmptyGivesItsRoomToTheOneBesideIt() {
        final Layout moved = usual.moved("Keys", new Where(0, 1));

        assertEquals(new Split(true, 0.6, new Pane("Launch", "Place", "Light"), new Pane("Timing", "Keys").showing(
                "Keys")), moved.windows().getFirst().room());
    }

    @Test
    void aTabMovedToWhereItIsIsOnlyShown() {
        assertEquals(usual.showing("Place"), usual.moved("Place", new Where(0, 0)));
    }

    @Test
    void aPaneIsSplitInHalvesTheTabInTheNewOne() {
        final Layout split = usual.split("Light", false);

        assertEquals(new Split(true, 0.6, new Split(false, HALF, new Pane("Launch", "Place"), new Pane("Light")),
                new Split(false, 0.7, new Pane("Timing"), new Pane("Keys"))), split.windows().getFirst().room());
        assertEquals(usual, usual.split("Keys", true), "a pane of one tab has nothing to split off");
    }

    @Test
    void aTabHasAWindowOfItsOwnAndGoesBackWhenThatCloses() {
        final Layout apart = usual.apart("Timing", stand);

        assertEquals(List.of(new Split(true, 0.6, new Pane("Launch", "Place", "Light"), new Pane("Keys")), new Pane(
                "Timing")), apart.windows().stream().map(Framed::room).toList());
        assertEquals(Optional.of(stand), apart.windows().get(1).stand());
        assertEquals(apart, apart.apart("Timing", new Stand(0, 0, 10, 10)), "it has one to itself already");

        final Layout back = apart.closed(1);
        assertEquals(1, back.windows().size());
        assertEquals(new Pane("Launch", "Place", "Light", "Timing"), back.pane(new Where(0, 0)));
    }

    @Test
    void aWindowLeftEmptyClosesButTheMainOneStays() {
        final Layout apart = new Layout(new Pane("Keys")).apart("Keys", stand);
        assertEquals(List.of(new Pane(), new Pane("Keys")), apart.windows().stream().map(Framed::room).toList());

        assertEquals(new Layout(new Pane("Keys")), apart.moved("Keys", new Where(0, 0)));
    }

    @Test
    void theBarNumberedInItsOrderIsTheOneMoved() {
        final Room moved = usual.shared(0, 1, 0.25).windows().getFirst().room();

        assertEquals(new Split(true, 0.6, new Pane("Launch", "Place", "Light"), new Split(false, 0.25, new Pane(
                "Timing"), new Pane("Keys"))), moved);
        assertEquals(Split.LEAST, ((Split) usual.shared(0, 0, 0).windows().getFirst().room()).share(),
                "neither part is lost behind the bar");
    }

    @Test
    void aLayoutKeptIsFittedToTheWidgetsThereAre() {
        final Layout kept = new Layout(new Split(true, HALF, new Pane("Launch", "Gone", "Place"), new Pane("Timing")))
                .apart("Place", stand);

        final Layout fitted = kept.fitted(List.of("Launch", "Place", "Light", "Timing", "Keys"), usual);

        assertEquals(new Pane("Launch", "Light", "Keys"), fitted.pane(new Where(0, 0)),
                "Light by Launch as usual; Keys, by itself as usual, in the first pane; the one that is gone, gone");
        assertEquals(new Pane("Timing"), fitted.pane(new Where(0, 1)));
        assertEquals(new Pane("Place"), fitted.pane(new Where(1, 0)));
    }

    @Test
    void aTabIsNeverInTwoPanes() {
        assertThrows(IllegalArgumentException.class, () -> new Layout(new Split(true, HALF, new Pane("Keys"), new Pane(
                "Keys"))));
    }
}
