package melons.innocent.quality.departments;

import java.util.List;

/** One of our modules: what it is called, in short and in full, whose it is, and the full names of what it uses. */
record Module(String name, String fullName, Department department, List<String> uses) {

    /** Says that this uses {@code other}, as the list of what is let off does. */
    String using(final Module other) {
        return department.called() + " " + name + " -> " + other.department.called() + " " + other.name;
    }
}
