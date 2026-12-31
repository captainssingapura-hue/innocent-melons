package melons.innocent.demos.leaves;

import melons.innocent.demos.aotai.AoTaiBase;
import melons.innocent.demos.aotai.ValleyBase;
import melons.innocent.demos.everest.EverestLand;
import melons.innocent.demos.pragser.PragserWildsee;
import melons.innocent.demos.resort.ResortBase;
import melons.innocent.demos.sepang.SepangLand;
import melons.innocent.demos.silverstone.SilverstoneLand;
import melons.innocent.demos.tai.MountTai;
import melons.innocent.grounds.leaves.LandLeaves;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Every real land there is, by a short name, with how its leaves are gathered. A new land is written here once. */
record RealLands() {

    Map<String, Supplier<LandLeaves>> all() {
        final Map<String, Supplier<LandLeaves>> all = new LinkedHashMap<>();
        all.put("everest", new EverestLand()::leaves);
        all.put("ao-tai", new AoTaiBase()::leaves);
        all.put("valley", new ValleyBase()::leaves);
        all.put("resort", new ResortBase()::leaves);
        all.put("tai", new MountTai()::leaves);
        all.put("pragser", new PragserWildsee()::leaves);
        all.put("sepang", new SepangLand()::leaves);
        all.put("silverstone", new SilverstoneLand()::leaves);
        all.replaceAll((name, gathered) -> () -> new Globed(gathered.get()).leaves());
        return all;
    }
}
