package melons.innocent.grounds.kept;

/**
 * Where the bytes of grids are kept. Each is known by its fingerprint alone, so what is had is what was put, and a text
 * that speaks of a grid cannot speak of any other file.
 */
interface Grids {

    /** Keeps some bytes, and has their fingerprint. */
    String put(byte[] bytes);

    /** The {@code length} bytes that have this fingerprint; refused, where they are not there or are others. */
    byte[] of(String fingerprint, int length);
}
