package melons.innocent.demos.aotai;

import melons.innocent.grounds.real.Lake;

import java.util.List;

/**
 * The lakes of the ridge whose beds are known. 大爷海, the cirque lake under 拔仙台 to its north-west: where it
 * is as the satellite map has it, as high as the elevation data has its water, its size rough and its depth as it
 * is told.
 */
public record AoTaiLakes() {

    public List<Lake> all() {
        return List.of(new Lake("大爷海", 33.957287557606854, 107.7605670475116, 95, 70, 90, 3_594, 23));
    }
}
