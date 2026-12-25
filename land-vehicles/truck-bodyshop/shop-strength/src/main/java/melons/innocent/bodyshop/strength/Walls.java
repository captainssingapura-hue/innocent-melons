package melons.innocent.bodyshop.strength;

import melons.innocent.bodyshop.spec.BoxSection;

/**
 * What a hollow bar's section does when it is pulled, bent or twisted, in centimetres; its corners taken as square.
 *
 * @param section its section outside
 * @param thick   how thick its walls are
 */
record Walls(BoxSection section, double thick) {

    /** How much metal there is in it. */
    double area() {
        return section.wide() * section.deep() - wideIn() * deepIn();
    }

    /** How it resists bending in the plane its width is in. */
    double acrossWide() {
        return second(section.deep(), section.wide()) - second(deepIn(), wideIn());
    }

    /** And in the plane its depth is in. */
    double acrossDeep() {
        return second(section.wide(), section.deep()) - second(wideIn(), deepIn());
    }

    /** How it resists twisting, as a thin-walled box does. */
    double twisting() {
        final double wide = section.wide() - thick;
        final double deep = section.deep() - thick;
        return 2 * thick * wide * wide * deep * deep / (wide + deep);
    }

    /** What it bears bent in the plane of its width once all of it gives, for each unit its metal does. */
    double givingWide() {
        return first(section.deep(), section.wide()) - first(deepIn(), wideIn());
    }

    /** The same in the plane of its depth. */
    double givingDeep() {
        return first(section.wide(), section.deep()) - first(wideIn(), deepIn());
    }

    private double wideIn() {
        return section.wide() - 2 * thick;
    }

    private double deepIn() {
        return section.deep() - 2 * thick;
    }

    private double second(final double across, final double high) {
        return across * high * high * high / 12;
    }

    private double first(final double across, final double high) {
        return across * high * high / 4;
    }
}
