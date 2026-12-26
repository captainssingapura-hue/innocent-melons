package com.example.fxsuite.vulkan.device;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Where many pictures stand in the card's memory. A card may give memory out only some four thousand times, and a
 * picture may be a few thousandths of what it is worth asking for; so it is asked for in large fields, and each is
 * parted into plots, a picture to each. A plot given back joins what is free beside it and is given out again. A
 * field is a quarter as large as all there are already, between a least and a most, so that little of what is held
 * stands empty whether there are a few pictures or thousands; a picture larger than that has a field of its own size.
 * A field with nothing on it is let go, but for one kept so that a picture coming and going does not have it asked
 * for anew each time, until whoever has the pictures says there are no more to come ({@link #cleared}).
 */
final class Plots {

    private static final long LEAST = 2L << 20;
    private static final long MOST = 64L << 20;

    /** One field: its memory, how large it is, and what of it is free, by where each free stretch begins. */
    private record Field(Kept<Of.Memory> memory, long size, TreeMap<Long, Long> free) {

        private boolean empty() {
            return free.size() == 1 && free.firstEntry().getValue() == size;
        }

        /** Each place a plot of {@code wanted} bytes set at a multiple of {@code apart} would fit. */
        private Stream<Room> rooms(final long wanted, final long apart) {
            return free.entrySet().stream().map(stretch -> new Room(this, (stretch.getKey() + apart - 1) / apart
                    * apart, stretch.getKey() + stretch.getValue(), stretch.getValue())).filter(room -> room.begins()
                            + wanted <= room.ends());
        }

        private Plot parted(final long begins, final long wanted) {
            final Map.Entry<Long, Long> stretch = free.floorEntry(begins);
            final long end = stretch.getKey() + stretch.getValue();
            free.remove(stretch.getKey());
            if (begins > stretch.getKey()) {
                free.put(stretch.getKey(), begins - stretch.getKey());
            }
            if (end > begins + wanted) {
                free.put(begins + wanted, end - begins - wanted);
            }
            return new Plot(this, begins, wanted);
        }

        private void joined(final long from, final long many) {
            long begins = from;
            long bytes = many;
            final Map.Entry<Long, Long> before = free.lowerEntry(from);
            if (before != null && before.getKey() + before.getValue() == from) {
                begins = before.getKey();
                bytes += before.getValue();
            }
            final Long after = free.remove(from + many);
            free.put(begins, bytes + (after == null ? 0 : after));
        }
    }

    /** A place a plot would fit: where it would begin, where what is free there ends, and how much of it there is. */
    private record Room(Field field, long begins, long ends, long free) {
    }

    /** So many bytes of a field, from {@code at} on. */
    record Plot(Field field, long at, long bytes) {

        Kept<Of.Memory> memory() {
            return field.memory();
        }
    }

    private final Stored stored;
    private final List<Field> fields = new ArrayList<>();
    private long used;

    Plots(final Reach reach) {
        this.stored = new Stored(reach);
    }

    /** A plot of {@code bytes} bytes set at a multiple of {@code apart}, of a kind of memory {@code allowed} has. */
    Plot given(final long bytes, final long apart, final int allowed) {
        used += bytes;
        // where it leaves the least over, so that large stretches stay whole for large pictures
        final Optional<Room> tightest = fields.stream().flatMap(field -> field.rooms(bytes, apart)).min(Comparator
                .comparingLong(Room::free));
        if (tightest.isPresent()) {
            return tightest.get().field().parted(tightest.get().begins(), bytes);
        }
        final long size = Math.max(bytes, Math.clamp(held() / 4, LEAST, MOST));
        final Field field = new Field(stored.field("where pictures stand", size, allowed), size, new TreeMap<>());
        field.free().put(0L, size);
        fields.add(field);
        return field.parted(0, bytes);
    }

    /** {@code plot} given back, nothing standing on it any more. */
    void back(final Plot plot) {
        plot.field().joined(plot.at(), plot.bytes());
        used -= plot.bytes();
        // one with nothing on it is kept, but not one made for a single large picture
        fields.stream().filter(field -> field.empty() && field.size() <= MOST).skip(1).toList().forEach(this::let);
        fields.stream().filter(field -> field.empty() && field.size() > MOST).toList().forEach(this::let);
    }

    /** Every field with nothing on it let go. */
    void cleared() {
        fields.stream().filter(Field::empty).toList().forEach(this::let);
    }

    private void let(final Field field) {
        field.memory().close();
        fields.remove(field);
    }

    /** How many bytes stand on plots, of all that is held in fields. */
    long used() {
        return used;
    }

    /** How many bytes of the card's are held, in all the fields. */
    long held() {
        return fields.stream().mapToLong(Field::size).sum();
    }

    /** How many fields there are. */
    int fields() {
        return fields.size();
    }
}
