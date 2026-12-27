package melons.innocent.earth.heights;

import java.util.ArrayList;
import java.util.List;

/**
 * As much of an HDF5 file as is needed to read a grid out of it, HDF5 being what netCDF-4 files are inside: its
 * beginning and the headers of what it holds. Anything it might be that is not read here is said, never guessed.
 *
 * @param bytes the file's bytes
 */
record Hdf(Bytes bytes) {

    private static final String BEGINS = "HDF\r\n";
    private static final int LINK = 6;
    private static final int GOES_ON = 16;

    Hdf {
        bytes.expect(1, BEGINS);
        final int version = bytes.one(8);
        if (version != 2 && version != 3 || bytes.one(9) != 8 || bytes.one(10) != 8) {
            throw new IllegalStateException("an HDF5 file that begins in a way not read here: " + version);
        }
        if (bytes.eight(28) != bytes.all().byteSize()) {
            throw new IllegalStateException("the file is not whole: it is " + bytes.all().byteSize()
                    + " bytes long and says it is " + bytes.eight(28));
        }
    }

    /**
     * A thing said in a header.
     *
     * @param kind the number of its kind
     * @param at   where it begins
     * @param size how many bytes it is
     */
    record Message(int kind, long at, int size) {
    }

    /** All that is said in the header of the thing of that name in the file. */
    List<Message> named(final String name) {
        return header(bytes.eight(36)).stream().filter(message -> message.kind() == LINK).filter(link -> name.equals(
                called(link.at()))).findFirst().map(link -> header(target(link.at()))).orElseThrow(() ->
                new IllegalStateException("the file has nothing called " + name));
    }

    /** Where a link's name's length is: after its version, its flags, and what of kind, order and letters it says. */
    private long length(final long link) {
        final int flags = bytes.one(link + 1);
        if ((flags & 8) != 0 && bytes.one(link + 2) != 0) {
            throw new IllegalStateException("a link that is not to a place in the file");
        }
        return link + 2 + ((flags & 8) != 0 ? 1 : 0) + ((flags & 4) != 0 ? 8 : 0) + ((flags & 16) != 0 ? 1 : 0);
    }

    private int size(final long link) {
        return 1 << (bytes.one(link + 1) & 3);
    }

    private String called(final long link) {
        final long at = length(link);
        return bytes.words(at + size(link), (int) bytes.number(at, size(link)));
    }

    private long target(final long link) {
        final long at = length(link);
        return bytes.eight(at + size(link) + bytes.number(at, size(link)));
    }

    /** All that is said in the header that begins there, and in what it goes on in. */
    private List<Message> header(final long at) {
        bytes.expect(at, "OHDR");
        final int flags = bytes.one(at + 5);
        final long size = at + 6 + ((flags & 32) != 0 ? 16 : 0) + ((flags & 16) != 0 ? 4 : 0);
        final int wide = 1 << (flags & 3);
        final int before = (flags & 4) != 0 ? 6 : 4;
        final List<Message> all = new ArrayList<>();
        read(size + wide, size + wide + bytes.number(size, wide), before, all);
        for (int next = 0; next < all.size(); next++) {
            final Message one = all.get(next);
            if (one.kind() == GOES_ON) {
                final long there = bytes.eight(one.at());
                bytes.expect(there, "OCHK");
                read(there + 4, there + bytes.eight(one.at() + 8) - 4, before, all);
            }
        }
        return all;
    }

    private void read(final long from, final long to, final int before, final List<Message> all) {
        for (long at = from; at + before <= to; ) {
            final Message one = new Message(bytes.one(at), at + before, bytes.two(at + 1));
            all.add(one);
            at = one.at() + one.size();
        }
    }
}
