package melons.innocent.demos.resort;

/**
 * The resort's season, said to the run before anything of it is made: winter, and a snowfield's exposure, each only
 * where the run was not told otherwise. And no stand-in houses, unless {@code -Dland.houses=true}: they are a
 * village's cottages scattered over whatever the land-cover map calls built on, where the resort has hotels.
 */
record Season(String woods, String stops) {

    /** Winter, and 1.3 stops lighter than the meter reads. */
    Season() {
        this("winter", "1.3");
    }

    /** Says them, where nothing was said. */
    void said() {
        if (System.getProperty("land.growth.woods") == null) {
            System.setProperty("land.growth.woods", woods);
        }
        if (System.getProperty("land.houses") == null) {
            System.setProperty("land.houses", "false");
        }
        if (System.getProperty("bench.bright.stops") == null) {
            System.setProperty("bench.bright.stops", stops);
        }
    }
}
