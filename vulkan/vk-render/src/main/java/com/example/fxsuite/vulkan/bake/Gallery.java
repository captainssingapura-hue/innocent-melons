package com.example.fxsuite.vulkan.bake;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Print;
import com.example.fxsuite.vulkan.form.Layers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * The bakes a place has on the card, all of them, within so many megabytes: one to a place, asked by everything in it
 * that wears any and knowing none of them. Whoever may wear a bake asks for room for it once ({@link #room}) and says,
 * whenever the view changes, how much it is needed ({@link Room#wanted}): the nearer the thing, the more. Of all that
 * are wanted the most needed are granted room, as many as there are megabytes for; whoever is granted puts its picture
 * there when it has it, and whoever is not does without. What is no longer wanted stays while there is room, and goes
 * for what is: the longest unwanted first, and then what is wanted but not granted. A picture that has gone is made or
 * found again by whoever wants it again: so each time it has said what it wants, it looks whether it still has it.
 *
 * <p>How many megabytes is {@code -Dbaked.budget=}, 512 unless said: of what the pictures themselves stand in, their
 * halved sizes and all, and not of the sheets that wear them. Asked of the card's thread alone, between frames.
 */
public final class Gallery implements AutoCloseable {

    private static final double USUAL = 512;
    /** A picture with its halved sizes takes a third again; a point, four bytes. */
    private static final double HALVED = 4.0 / 3;
    private static final double MEGABYTE = 1024.0 * 1024;

    private final Card card;
    private final double budget;
    private final List<Room> rooms = new ArrayList<>();
    /** How many megabytes the pictures stand in now. */
    private double used;
    /** Counted up each time anything is asked anew. */
    private long asked;
    private boolean settled = true;

    /** One on {@code card}, of as many megabytes as the run says. */
    public Gallery(final Card card) {
        this(card, Double.parseDouble(System.getProperty("baked.budget", Double.toString(USUAL))));
    }

    /** One of {@code budget} megabytes. */
    public Gallery(final Card card, final double budget) {
        this.card = card;
        this.budget = budget;
    }

    /** Room for one picture, asked for by whoever may wear it: nothing in it, and not wanted yet. */
    public final class Room implements AutoCloseable {

        /** What it is reckoned to be for; and once a picture has been in it, what that stood in. */
        private double megabytes;
        private Optional<Print> print = Optional.empty();
        private double need;
        private boolean wanted;
        private boolean granted;
        private long since;

        private Room(final double megabytes) {
            this.megabytes = megabytes;
        }

        /** How many megabytes it is for, more or less. */
        public double megabytes() {
            return megabytes;
        }

        /** It is wanted, as much as {@code far} is little: how far off what would wear it is, in centimetres. */
        public void wanted(final double far) {
            settled &= wanted && far == need;
            wanted = true;
            need = far;
            since = ++asked;
        }

        /** It is not wanted, for now. */
        public void unwanted() {
            settled &= !wanted;
            wanted = false;
        }

        /** Whether it is wanted, and among the most needed of all that there is room for. */
        public boolean granted() {
            settle();
            return granted;
        }

        /** The picture in it, where there is one: gone, where something else has needed the room more. */
        public Optional<Print> print() {
            return print;
        }

        /**
         * {@code picture} put on the card in it, others let go where there is need: whether it could be. It could not,
         * where it is not granted and there is no room to spare.
         */
        public boolean put(final Layers picture) {
            close();
            final double more = weight(picture.width(), picture.height(), picture.count());
            if (!granted() && more > spare()) {
                return false;
            }
            for (final Room other : leastNeeded()) {
                if (more > spare()) {
                    other.close();
                }
            }
            final Print hung = card.print(picture);
            used += hung.megabytes();
            settled &= megabytes == hung.megabytes();
            megabytes = hung.megabytes();
            print = Optional.of(hung);
            return true;
        }

        /** The picture in it let go, if there is one; the room still asked for. */
        @Override
        public void close() {
            print.ifPresent(hung -> {
                used -= hung.megabytes();
                hung.close();
            });
            print = Optional.empty();
        }
    }

    /** Every room that has a picture and is not granted one: what is not wanted first, the longest so before others. */
    private List<Room> leastNeeded() {
        return rooms.stream().filter(room -> room.print.isPresent() && !room.granted).sorted(Comparator.comparing(
                (Room room) -> room.wanted).thenComparingDouble(room -> room.wanted ? -room.need : room.since))
                .toList();
    }

    private double weight(final int width, final int height, final int layers) {
        return 4.0 * width * height * layers * HALVED / MEGABYTE;
    }

    /** Room asked for a picture of so many points across and down, of so many layers. */
    public Room room(final int width, final int height, final int layers) {
        final Room room = new Room(weight(width, height, layers));
        rooms.add(room);
        settled = false;
        return room;
    }

    /** Room no longer asked for, and what is in it let go. */
    public void left(final Room room) {
        room.close();
        rooms.remove(room);
        settled = false;
    }

    /** Who is granted, worked out anew where anything has been asked since. */
    private void settle() {
        if (settled) {
            return;
        }
        double left = budget;
        for (final Room room : rooms.stream().sorted(Comparator.comparingDouble(room -> room.need)).toList()) {
            room.granted = room.wanted && room.megabytes <= left;
            left -= room.granted ? room.megabytes : 0;
        }
        settled = true;
    }

    /** How many megabytes are not in use. */
    public double spare() {
        return budget - used;
    }

    /** How many pictures there are, in how much of how much. */
    public String said() {
        return String.format(Locale.ENGLISH, "%d baked pictures on the card, in %.0f MB of the %.0f there are for them",
                rooms.stream().filter(room -> room.print.isPresent()).count(), used, budget);
    }

    @Override
    public void close() {
        rooms.forEach(Room::close);
        rooms.clear();
    }
}
