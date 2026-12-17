package melons.innocent.core.attributes;

import java.lang.reflect.RecordComponent;
import java.util.List;
import java.util.Optional;

/**
 * Whether an identity is among what somebody was told. An existence is reached by the identities in the values that
 * are reached before it, and by nothing else: one that is made up is not reached. A value is gone through as a
 * record's parts are, and a collection as it lets itself be gone through; one that does not keeps to itself whatever
 * is in it.
 */
record Reach(Told told) {

    /** Whether {@code id} is in anything that was told. */
    boolean has(final Id id) {
        return has(told.stages(), id);
    }

    private boolean has(final Object value, final Id id) {
        return switch (value) {
            case null -> false;
            case Id one -> one.equals(id);
            case Optional<?> one -> one.isPresent() && has(one.get(), id);
            case Iterable<?> many -> {
                for (final Object one : many) {
                    if (has(one, id)) {
                        yield true;
                    }
                }
                yield false;
            }
            case Record parts -> List.of(parts.getClass().getRecordComponents()).stream().filter(part ->
                    !part.getType().isPrimitive()).anyMatch(part -> has(had(parts, part), id));
            default -> false;
        };
    }

    private Object had(final Record whole, final RecordComponent part) {
        try {
            part.getAccessor().setAccessible(true);
            return part.getAccessor().invoke(whole);
        } catch (final ReflectiveOperationException refused) {
            throw new IllegalStateException(whole.getClass() + " does not say its " + part.getName(), refused);
        }
    }
}
