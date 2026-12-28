package com.example.fxsuite.catalogue;

import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.StringTokenizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Things catalogued by their designs: found under a design, a kind or a branch; each giving what it has, made only when
 * asked for, and nothing else; what is missing, and everything wrong, told.
 */
class CatalogueTest {

    private final Taxonomy seats = new Trees().seats();
    private final Entry stool = new Entry("a stool", new Trees.Stool(), "Three legs.").giving(Gives.SHEET,
            Integer.class, () -> 45);
    private final Entry armchair = new Entry("an armchair", new Trees.Armchair(), "Deep.");
    private final Catalogue catalogue = new Catalogue(List.of(stool, armchair));

    @Test
    void aThingIsFoundUnderItsDesignItsKindAndWhateverIsOverThat() {
        assertEquals(List.of(stool), catalogue.under(new Trees.Stool()));
        assertEquals(List.of(stool, armchair), catalogue.under(new Trees.Chair()));
        assertEquals(List.of(stool, armchair), catalogue.under(new Trees.Seat()));
        assertEquals("Deep.", catalogue.said(new Trees.Armchair()));
        assertEquals("", catalogue.said(new Trees.Swing()));
    }

    @Test
    void aThingGivesWhatItHasAsWhatItIsAndNothingElse() {
        assertEquals(Optional.of(45), stool.given(Gives.SHEET, Number.class));
        assertEquals(Optional.empty(), stool.given(Gives.SHEET, String.class));
        assertEquals(Optional.empty(), stool.given(Gives.PARTS, Integer.class));
        assertEquals(Set.of(Gives.PARTS, Gives.MOCK, Gives.LEVELS, Gives.IMPOSTOR, Gives.SOLID,
                Gives.STATES), stool.gaps());
        assertThrows(IllegalArgumentException.class, () -> stool.giving(Gives.SHEET, Integer.class, () -> 46));
    }

    @Test
    void nothingIsMadeBeforeItIsAskedFor() {
        final Entry dear = armchair.giving(Gives.PARTS, String.class, () -> {
            throw new IllegalStateException("made");
        });
        assertEquals(6, dear.gaps().size());
        assertThrows(IllegalStateException.class, () -> dear.given(Gives.PARTS, String.class));
    }

    @Test
    void everythingWrongIsTold() {
        assertEquals(List.of(), catalogue.problems(List.of(seats)));
        final Catalogue wrong = new Catalogue(List.of(stool, armchair, new Entry("a stool", new Trees.Stool(),
                " "), new Entry("a net", new Named<>(new Trees.Hammock(), "Rope Net"), "Knotted.")));
        assertEquals(List.of("two things called a stool", "a stool: nothing is said of it",
                "a net: Hammock is a kind in no tree"), wrong.problems(List.of(seats)));
    }

    @Test
    void whatIsMissingIsReadFromItAThingToALine() {
        final List<String> lines = new Gaps(catalogue, List.of(new Gaps.From(seats, new Trees.Seat())))
                .lines();
        assertEquals(List.of("sheet", "parts", "mock", "levels", "impostor", "solid", "states"), words(lines.get(0)));
        assertEquals("chair", lines.get(1));
        assertEquals(List.of("a", "stool", "yes", "-", "-", "-", "-", "-", "-"), words(lines.get(2)));
        assertEquals(List.of("an", "armchair", "-", "-", "-", "-", "-", "-", "-"), words(lines.get(3)));
        assertEquals("nothing yet: swing", lines.get(4));
    }

    @Test
    void aDesignKnownByItsNameAloneIsOfItsKindAndLikeNoOtherOfIt() {
        final Named<Trees.Chair> rocking = new Named<>(new Trees.Chair(), "Rocking chair");
        assertEquals("rocking-chair", rocking.name());
        assertEquals(List.of(rocking, new Trees.Chair(), new Trees.Seat()), rocking.lineage());
        assertNotEquals(rocking, new Named<>(new Trees.Chair(), "Deck chair"));
    }

    @Test
    void whatADesignDoesNotSayIsAsIsUsualOfItsKindWhichIsNoDesign() {
        final Entry usual = new Entry("usual chair", new Usual<>(new Trees.Chair()), "Four legs.").giving(Gives.SHEET,
                Integer.class, () -> 42);
        final Entry swing = new Entry("usual swing", new Usual<>(new Trees.Swing()), "Two ropes.");
        final Catalogue with = new Catalogue(List.of(stool, armchair), List.of(usual, swing));
        assertEquals(45, with.given(stool, Gives.SHEET).orElseThrow().had());
        assertEquals(42, with.given(armchair, Gives.SHEET).orElseThrow().had());
        assertEquals(Optional.empty(), with.given(armchair, Gives.PARTS));
        assertEquals(List.of(new Trees.Swing()), new Gaps(with, List.of(new Gaps.From(seats, new Trees.Seat())))
                .empty(), "nothing has been made of it, whatever is usual");
        assertEquals(List.of(), with.problems(List.of(seats)));
        assertEquals(List.of("what is usual of Chair is said twice", "a stool is a design, and is said to be usual"),
                new Catalogue(List.of(armchair), List.of(usual, stool)).problems(List.of(seats)));
    }

    private List<String> words(final String line) {
        return Collections.list(new StringTokenizer(line)).stream().map(String.class::cast).toList();
    }
}
