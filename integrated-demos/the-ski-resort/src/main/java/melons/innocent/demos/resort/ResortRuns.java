package melons.innocent.demos.resort;

import melons.innocent.road.runs.Lift;
import melons.innocent.road.runs.Run;
import melons.innocent.road.runs.Sketch;
import melons.innocent.road.runs.SkiArea;
import melons.innocent.road.standard.ski.SkiRun;

import java.util.ArrayList;
import java.util.List;

/**
 * The resort's ski area as it is designed, read from its operator's own diagram of what is open, before any of it is
 * laid on land: each run by the name and the code its signs carry and the class it is marked as there (black advanced,
 * blue intermediate, green easy, orange a park), as a path over stretches; the three beginners' fields; and its six
 * lifts and three carpets. The third general's run is not on that diagram's signs and is taken as advanced, as its
 * neighbours are. The reading is ours, to be checked against the ground and corrected here.
 */
public record ResortRuns() {

    private static final SkiRun BLACK = new SkiRun.Piste(SkiRun.Grade.ADVANCED);
    private static final SkiRun BLUE = new SkiRun.Piste(SkiRun.Grade.INTERMEDIATE);
    private static final SkiRun GREEN = new SkiRun.Piste(SkiRun.Grade.EASY);
    private static final SkiRun FIELD = new SkiRun.Piste(SkiRun.Grade.NOVICE);
    private static final SkiRun PARK = new SkiRun.Park();

    /** The ski area. */
    public SkiArea area() {
        return new SkiArea("the resort's ski area", new ResortJoints().joints(), new ResortStretches().stretches(),
                runs(), lifts());
    }

    /** Where its joints are put on a sheet, as the operator's diagram has them. */
    public Sketch sketch() {
        return new ResortJoints().sketch();
    }

    private List<Run> runs() {
        final List<Run> runs = new ArrayList<>();
        runs.add(new Run("黑龙", "L1", BLACK, List.of("黑龙")));
        runs.add(new Run("青龙", "L2", BLACK, List.of("青龙上", "青龙下")));
        runs.add(new Run("白龙", "L3", BLACK, List.of("白龙")));
        runs.add(new Run("小龙", "L4", BLACK, List.of("小龙")));
        runs.add(new Run("大将军", "G1", BLACK, List.of("大将军顶", "大将军上", "大将军中", "大将军下")));
        runs.add(new Run("二将军", "G2", BLACK, List.of("大将军顶", "大将军上", "二将军", "将军下段")));
        runs.add(new Run("三将军", "G3", BLACK, List.of("三将军上", "三将军公园段", "将军下段")));
        runs.add(new Run("小将军", "G5", BLUE, List.of("大将军顶", "小将军上", "小将军下")));
        runs.add(new Run("三将军树林道", "", BLUE, List.of("三将军树林道")));
        runs.add(new Run("小帅", "S6", BLUE, List.of("小帅")));
        runs.add(new Run("淑女", "M1", BLUE, List.of("淑女首", "淑女中", "淑女下")));
        runs.add(new Run("绅士至淑女", "", BLUE, List.of("绅士至淑女")));
        runs.add(new Run("隧道至淑女", "", BLUE, List.of("隧道至淑女")));
        runs.add(new Run("隧道", "E3", BLUE, List.of("隧道上", "隧道")));
        runs.add(new Run("隧道至绅士", "", BLUE, List.of("隧道至绅士")));
        runs.add(new Run("小白虎", "E2", BLUE, List.of("小白虎上", "小白虎下")));
        runs.add(new Run("绅士", "F1", BLUE, List.of("绅士")));
        runs.add(new Run("白虎", "E1", BLACK, List.of("白虎上", "白虎下")));
        runs.add(new Run("小绅士", "F2", GREEN, List.of("小绅士")));
        runs.add(new Run("MOMO树林道", "", GREEN, List.of("MOMO树林")));
        runs.add(new Run("三将军趣味公园", "", PARK, List.of("三将军公园段")));
        runs.add(new Run("U型池趣味道", "", PARK, List.of("U型池")));
        runs.add(new Run("将帅野雪公园", "", PARK, List.of("将帅野雪")));
        runs.add(new Run("小白虎趣味道", "", PARK, List.of("小白虎趣味")));
        runs.add(new Run("果松初级区", "", FIELD, List.of("果松初级区")));
        runs.add(new Run("小镇初级区", "", FIELD, List.of("小镇初级区")));
        runs.add(new Run("凯柏初级区", "", FIELD, List.of("凯柏初级区")));
        return List.copyOf(runs);
    }

    private List<Lift> lifts() {
        return List.of(new Lift("龙索", "L", Lift.Kind.CHAIR, "果松", "主峰"),
                new Lift("将军索", "G", Lift.Kind.GONDOLA, "小镇", "主峰"),
                new Lift("帅索", "S", Lift.Kind.GONDOLA, "帅索站", "主峰"),
                new Lift("淑女索", "SN", Lift.Kind.CHAIR, "帅索站", "淑女索顶"),
                new Lift("绅士索", "F", Lift.Kind.CHAIR, "绅士索底", "绅士顶"),
                new Lift("白虎索", "E", Lift.Kind.CHAIR, "凯柏", "白虎索顶"),
                new Lift("果松魔毯", "", Lift.Kind.CARPET, "果松", "果松初级顶"),
                new Lift("小镇魔毯", "", Lift.Kind.CARPET, "小镇", "小镇初级顶"),
                new Lift("凯柏魔毯", "", Lift.Kind.CARPET, "凯柏", "凯柏初级顶"));
    }
}
