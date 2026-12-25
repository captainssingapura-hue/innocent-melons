package melons.innocent.demos.resort;

import melons.innocent.road.runs.Stretch;

import java.util.ArrayList;
import java.util.List;

/**
 * The stretches of run between the resort's joints, each skied down from the first joint to the second, read from its
 * operator's diagram: the dragons' side, down to the pine base; the generals' side, down to the town; and the eastern
 * side, the marshals', the gentlemen's and the tigers', down to the town's other two lifts. The reading is ours.
 */
record ResortStretches() {

    List<Stretch> stretches() {
        final List<Stretch> all = new ArrayList<>();
        dragons(all);
        generals(all);
        eastern(all);
        fields(all);
        return List.copyOf(all);
    }

    private void dragons(final List<Stretch> all) {
        all.add(new Stretch("黑龙", "主峰", "龙岔"));
        all.add(new Stretch("小龙", "龙岔", "果松"));
        all.add(new Stretch("青龙上", "龙岔", "青龙岔"));
        all.add(new Stretch("青龙下", "青龙岔", "白龙口"));
        all.add(new Stretch("白龙", "白龙口", "果松"));
    }

    private void generals(final List<Stretch> all) {
        all.add(new Stretch("大将军顶", "主峰", "将军岔"));
        all.add(new Stretch("大将军上", "将军岔", "二将军岔"));
        all.add(new Stretch("大将军中", "二将军岔", "U型池口"));
        all.add(new Stretch("大将军下", "U型池口", "小镇"));
        all.add(new Stretch("二将军", "二将军岔", "二三汇"));
        all.add(new Stretch("三将军上", "青龙岔", "公园口"));
        all.add(new Stretch("三将军公园段", "公园口", "二三汇"));
        all.add(new Stretch("将军下段", "二三汇", "小镇"));
        all.add(new Stretch("三将军树林道", "公园口", "小镇"));
        all.add(new Stretch("U型池", "U型池口", "小镇"));
        all.add(new Stretch("小将军上", "将军岔", "野雪口"));
        all.add(new Stretch("小将军下", "野雪口", "绅士顶"));
        all.add(new Stretch("将帅野雪", "野雪口", "野雪汇"));
    }

    private void eastern(final List<Stretch> all) {
        all.add(new Stretch("小帅", "主峰", "帅索站"));
        all.add(new Stretch("淑女上", "帅索站", "野雪汇"));
        all.add(new Stretch("淑女下", "野雪汇", "淑女口"));
        all.add(new Stretch("淑女至绅士", "淑女口", "绅士顶"));
        all.add(new Stretch("淑女末", "淑女口", "淑女索底"));
        all.add(new Stretch("隧道引", "淑女索底", "隧道口"));
        all.add(new Stretch("绅士至隧道", "绅士顶", "隧道口"));
        all.add(new Stretch("隧道", "隧道口", "小白虎岔"));
        all.add(new Stretch("隧道末", "小白虎岔", "白虎索顶"));
        all.add(new Stretch("小白虎上", "小白虎岔", "趣味口"));
        all.add(new Stretch("小白虎下", "趣味口", "绅士索底"));
        all.add(new Stretch("小白虎趣味", "趣味口", "白虎汇"));
        all.add(new Stretch("白虎上", "白虎索顶", "白虎汇"));
        all.add(new Stretch("白虎下", "白虎汇", "凯柏"));
        all.add(new Stretch("绅士", "绅士顶", "绅士索底"));
        all.add(new Stretch("小绅士", "绅士顶", "MOMO口"));
        all.add(new Stretch("MOMO树林", "MOMO口", "凯柏"));
    }

    private void fields(final List<Stretch> all) {
        all.add(new Stretch("果松初级区", "果松初级顶", "果松"));
        all.add(new Stretch("小镇初级区", "小镇初级顶", "小镇"));
        all.add(new Stretch("凯柏初级区", "凯柏初级顶", "凯柏"));
    }
}
