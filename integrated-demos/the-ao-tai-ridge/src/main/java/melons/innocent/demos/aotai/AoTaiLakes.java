package melons.innocent.demos.aotai;

import melons.innocent.grounds.real.Lake;

import java.util.List;

/**
 * The lakes of the ridge whose beds are known, the cirque lakes under 拔仙台: each where the satellite map has it, its
 * water as high as the elevation data has it there, its size as the satellite map shows it, roughly. 大爷海, to the
 * summit's north-west, is as deep as it is told; 二爷海 under the cliffs to its south, and 玉皇池 below that in a
 * broad hollow, are as deep as such lakes might be, which is chosen.
 */
public record AoTaiLakes() {

    public List<Lake> all() {
        return List.of(new Lake("大爷海", 33.957287557606854, 107.7605670475116, 95, 70, 90, 3_594, 23),
                new Lake("二爷海", 33.94870374738662, 107.76834155591058, 185, 94, 73, 3_479, 15),
                new Lake("玉皇池", 33.94532179110123, 107.76734036248328, 195, 134, 120, 3_354, 8));
    }
}
