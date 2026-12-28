package melons.innocent.quality.departments;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/** Whose a module is: the folder at the top it is in, and if that is the labs', which {@code lab}; else none. */
record Department(Folder folder, Optional<Lab> lab) {

    /** Whose the module is that is {@code at} this place, from the top. */
    Department(final Path at) {
        this(Arrays.stream(Folder.values()).filter(one -> at.startsWith(one.name().toLowerCase(Locale.ROOT)))
                .findFirst().orElseThrow(() -> new IllegalStateException(at + " is in no department's folder")),
                Arrays.stream(Lab.values()).filter(one -> one.holds(at)).findFirst());
    }

    Department {
        if (folder == Folder.LABS && lab.isEmpty()) {
            throw new IllegalStateException("a module is in a lab that has no step yet: give it one, in Lab");
        }
    }

    /**
     * Its own; what is in a folder before its own; of the labs, those on a step before its own; and the office, which
     * checks it all, anything.
     */
    boolean mayUse(final Department other) {
        return equals(other) || folder == Folder.OFFICE || other.folder.compareTo(folder) < 0 || lab.isPresent()
                && other.lab.isPresent() && lab.get().isAfter(other.lab.get());
    }

    /** What it is called: its folder, from the top. */
    String called() {
        final String top = folder.name().toLowerCase(Locale.ROOT);
        return lab.map(one -> top + "/" + one.called()).orElse(top);
    }
}
