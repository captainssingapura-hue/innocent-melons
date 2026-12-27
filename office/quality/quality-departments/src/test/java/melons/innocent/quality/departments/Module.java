package melons.innocent.quality.departments;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * One of our modules: what it is called, in short and in full, whose it is, and the full names of what it uses and of
 * whose child it is.
 */
record Module(String name, String fullName, Department department, List<String> uses, Optional<String> parent) {

    /** Says that this uses {@code other}, as the list of what is let off does. */
    String using(final Module other) {
        return department.called() + " " + name + " -> " + other.department.called() + " " + other.name;
    }

    /** Everything it cannot be built without, by full name: what it uses, and its parent. */
    Stream<String> needs() {
        return Stream.concat(uses.stream(), parent.stream());
    }
}
