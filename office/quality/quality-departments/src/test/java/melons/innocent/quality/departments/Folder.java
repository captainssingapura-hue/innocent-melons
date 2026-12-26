package melons.innocent.quality.departments;

/**
 * The folders at the top, in the order they are built on each other: a module may use what is in a folder before its
 * own. What is old is last, so nothing may use it, and it may use anything.
 */
enum Folder {
    FACILITIES, LABS, SITES, WORLDS, OFFICE, OLD
}
