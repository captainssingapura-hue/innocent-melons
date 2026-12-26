package melons.innocent.quality.departments;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;

/** Whose a module is: the folder at the top it is in, and if that is the labs', which {@code lab}; else nothing. */
record Department(Folder folder, String lab) {

    /** Whose the module is that is {@code at} this place, from the top. */
    Department(final Path at) {
        this(Arrays.stream(Folder.values()).filter(one -> at.startsWith(one.name().toLowerCase(Locale.ROOT)))
                .findFirst().orElseThrow(() -> new IllegalStateException(at + " is in no department's folder")),
                at.startsWith("labs") ? at.getName(1).toString() : "");
    }

    /** Its own; what is in a folder before its own, so no lab another; and the office, which checks it all, anything. */
    boolean mayUse(final Department other) {
        return equals(other) || folder == Folder.OFFICE || other.folder.compareTo(folder) < 0;
    }

    /** What it is called: its folder, from the top. */
    String called() {
        final String top = folder.name().toLowerCase(Locale.ROOT);
        return lab.isEmpty() ? top : top + "/" + lab;
    }
}
