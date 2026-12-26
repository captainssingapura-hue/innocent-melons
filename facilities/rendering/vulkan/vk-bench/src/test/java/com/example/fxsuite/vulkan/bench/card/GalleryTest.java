package com.example.fxsuite.vulkan.bench.card;

import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.form.Layers;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A place's baked pictures within one budget: the nearest of all that ask are granted room, whoever they are and
 * however large each is; what is no longer wanted stays while there is room, and goes for what is, the longest unwanted
 * first; and nothing is left on the card when it is closed.
 */
class GalleryTest {

    /** With its halved sizes, a third of a megabyte. */
    private final Layers small = new Layers(256, List.of(new int[256 * 256]));
    /** Four times as much. */
    private final Layers large = new Layers(256, 1_024, List.of(new int[256 * 1_024]));

    @Test
    void theNearestOfAllThatAskHaveRoomWhoeverTheyAre() {
        // for four small ones and a little over
        try (Card card = new Card(); Gallery gallery = new Gallery(card, 1.6)) {
            final List<Gallery.Room> woods = IntStream.range(0, 6).mapToObj(any -> gallery.room(256, 256, 1)).toList();
            final Gallery.Room roof = gallery.room(256, 1_024, 1);
            IntStream.range(0, 6).forEach(one -> woods.get(one).wanted(100 * (one + 1)));
            assertEquals(List.of(true, true, true, true, false, false), woods.stream().map(Gallery.Room::granted)
                    .toList(), "the four nearest");
            woods.subList(0, 4).forEach(room -> assertTrue(room.put(small)));
            assertFalse(woods.get(5).put(small), "not granted, and no room to spare");
            assertTrue(gallery.said().startsWith("4 baked pictures"), gallery.said());
            roof.wanted(50);
            assertTrue(roof.granted() && !woods.getFirst().granted(), "nearer than them all, and as much as four");
            assertTrue(woods.getFirst().print().isPresent(), "what is there stays till the room is had");
            assertTrue(roof.put(large));
            assertTrue(woods.stream().allMatch(room -> room.print().isEmpty()), "and then has gone for it");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
            gallery.left(roof);
            assertEquals(0, card.printed().pictures());
        }
    }

    @Test
    void whatIsNotWantedStaysWhileThereIsRoomAndTheLongestUnwantedGoesFirst() {
        try (Card card = new Card(); Gallery gallery = new Gallery(card, 1.2)) {
            final List<Gallery.Room> all = IntStream.range(0, 4).mapToObj(any -> gallery.room(256, 256, 1)).toList();
            for (final Gallery.Room room : all.subList(0, 3)) {
                room.wanted(10);
                assertTrue(room.put(small));
                room.unwanted();
            }
            assertEquals(3, card.printed().pictures(), "there is room, and they stay");
            all.getFirst().wanted(20);
            all.getFirst().unwanted();
            all.getLast().wanted(5);
            assertTrue(all.getLast().put(small));
            assertEquals(List.of(true, false, true, true), all.stream().map(room -> room.print().isPresent()).toList(),
                    "the second was wanted longest ago");
            final int place = all.getLast().print().orElseThrow().place();
            assertTrue(all.getLast().put(small), "put again, in its own room");
            assertEquals(place, all.getLast().print().orElseThrow().place());
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }
}
