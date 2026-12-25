package melons.innocent.demos.resort;

import melons.innocent.road.runs.Joint;
import melons.innocent.road.runs.Sketch;

import java.util.ArrayList;
import java.util.List;

/**
 * The joints of the resort's ski area, read from its operator's own diagram of what is open: the main peak; its feet,
 * at the pine base, at the marshal's lift to the north-west, which is the lowest of all, and in the town in three
 * places, one to each lift there; the top
 * of each beginners' field; and every place between where runs part or come together. Where each is put on a sheet is
 * where that diagram has it, which is to no scale. Which way is down between two joints the diagram does not say: that is from our own land's heights at the lifts'
 * stations. The reading is ours.
 */
record ResortJoints() {

    /** The diagram's own size, in its points, which every place below is said in. */
    private static final double WIDE = 2000;
    private static final double HIGH = 1058;

    /** A joint and where the diagram has it. */
    private record Put(String name, Joint.Kind kind, double across, double down) {
    }

    private List<Put> put() {
        final List<Put> put = new ArrayList<>();
        put.add(new Put("主峰", Joint.Kind.TOP, 885, 195));
        put.add(new Put("龙岔", Joint.Kind.MEETING, 790, 262));
        put.add(new Put("青龙岔", Joint.Kind.MEETING, 800, 330));
        put.add(new Put("白龙口", Joint.Kind.MEETING, 675, 435));
        put.add(new Put("果松", Joint.Kind.FOOT, 360, 612));
        put.add(new Put("果松初级顶", Joint.Kind.TOP, 455, 655));
        put.add(new Put("将军岔", Joint.Kind.MEETING, 937, 240));
        put.add(new Put("二将军岔", Joint.Kind.MEETING, 910, 300));
        put.add(new Put("U型池口", Joint.Kind.MEETING, 992, 462));
        put.add(new Put("公园口", Joint.Kind.MEETING, 755, 455));
        put.add(new Put("二三汇", Joint.Kind.MEETING, 855, 555));
        put.add(new Put("小镇", Joint.Kind.FOOT, 1225, 815));
        put.add(new Put("小镇初级顶", Joint.Kind.TOP, 990, 650));
        put.add(new Put("野雪口", Joint.Kind.MEETING, 1200, 300));
        put.add(new Put("野雪汇", Joint.Kind.MEETING, 1385, 305));
        put.add(new Put("绅士顶", Joint.Kind.MEETING, 1287, 400));
        put.add(new Put("帅索站", Joint.Kind.FOOT, 1470, 220));
        put.add(new Put("淑女口", Joint.Kind.MEETING, 1395, 345));
        put.add(new Put("淑女索顶", Joint.Kind.MEETING, 1427, 380));
        put.add(new Put("隧道口", Joint.Kind.MEETING, 1450, 410));
        put.add(new Put("小白虎岔", Joint.Kind.MEETING, 1560, 450));
        put.add(new Put("白虎索顶", Joint.Kind.TOP, 1625, 470));
        put.add(new Put("趣味口", Joint.Kind.MEETING, 1385, 592));
        put.add(new Put("白虎汇", Joint.Kind.MEETING, 1450, 680));
        put.add(new Put("MOMO口", Joint.Kind.MEETING, 1335, 692));
        put.add(new Put("绅士索底", Joint.Kind.FOOT, 1290, 812));
        put.add(new Put("凯柏", Joint.Kind.FOOT, 1338, 835));
        put.add(new Put("凯柏初级顶", Joint.Kind.TOP, 1425, 715));
        return put;
    }

    /** The joints. */
    List<Joint> joints() {
        return put().stream().map(one -> new Joint(one.name(), one.kind())).toList();
    }

    /** Where each is put on a sheet. */
    Sketch sketch() {
        return new Sketch(put().stream().map(one -> new Sketch.Placed(one.name(), one.across() / WIDE,
                one.down() / HIGH)).toList());
    }
}
