package melons.innocent.quality;

import com.homing_labs.cq.core.principle.def.Principle;

/**
 * What is known when code is written is said in its types, or made once, and is not found out again as it runs: what
 * a text is made of is read piece by piece by whatever knows how it was written, and is then no text any more.
 */
public record KnownWhenWritten() implements Principle {
}
