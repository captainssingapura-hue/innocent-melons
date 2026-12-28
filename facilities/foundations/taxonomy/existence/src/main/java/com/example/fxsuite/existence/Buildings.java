package com.example.fxsuite.existence;

import com.example.fxsuite.taxonomy.Design;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;

/**
 * Buildings: the department of the made layer ({@link Made}) for what stands on the ground for people to be in or to go
 * through; it changes nothing of the ground. Its kinds are by how the engines handle each, and never by what it is for
 * nor by how it looks: a house, a tea house and a temple are one kind. What it is for is a use ({@link Uses}), and any
 * use goes with any building that has room for it.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code Buildings.md}.
 * Their tree is the made layer's, {@link Made#TREE}. After the kinds, the designs of them that more than one module
 * names; they are in no tree, and whoever builds one says in the catalogue what it is.
 */
public final class Buildings {

    private Buildings() {
    }

    /** The branch: a thing built to stand on the ground, for people to be in or to go through. */
    public record Building() implements L1<Made> { public Made parent() { return new Made(); } }

    // the kinds
    public record LowBuilding() implements Leaf<Building> { public Building parent() { return new Building(); } }
    public record TallBuilding() implements Leaf<Building> { public Building parent() { return new Building(); } }
    public record Shelter() implements Leaf<Building> { public Building parent() { return new Building(); } }
    public record Gateway() implements Leaf<Building> { public Building parent() { return new Building(); } }

    // designs of the low building
    public record House() implements Design<LowBuilding> { public LowBuilding kind() { return new LowBuilding(); } }
    public record Farmhouse() implements Design<LowBuilding> { public LowBuilding kind() { return new LowBuilding(); } }
    public record CourtyardHouse() implements Design<LowBuilding> {
        public LowBuilding kind() { return new LowBuilding(); }
    }
    public record ShopHouse() implements Design<LowBuilding> { public LowBuilding kind() { return new LowBuilding(); } }
    public record WineHouse() implements Design<LowBuilding> { public LowBuilding kind() { return new LowBuilding(); } }
    public record TeaHouse() implements Design<LowBuilding> { public LowBuilding kind() { return new LowBuilding(); } }
    public record Warehouse() implements Design<LowBuilding> { public LowBuilding kind() { return new LowBuilding(); } }
    public record Temple() implements Design<LowBuilding> { public LowBuilding kind() { return new LowBuilding(); } }
    public record Church() implements Design<LowBuilding> { public LowBuilding kind() { return new LowBuilding(); } }
    public record Courthouse() implements Design<LowBuilding> {
        public LowBuilding kind() { return new LowBuilding(); }
    }

    // designs of the tall one
    public record SlabBlock() implements Design<TallBuilding> {
        public TallBuilding kind() { return new TallBuilding(); }
    }
    public record PointBlock() implements Design<TallBuilding> {
        public TallBuilding kind() { return new TallBuilding(); }
    }
    public record HomesTower() implements Design<TallBuilding> {
        public TallBuilding kind() { return new TallBuilding(); }
    }
    public record OfficeTower() implements Design<TallBuilding> {
        public TallBuilding kind() { return new TallBuilding(); }
    }
    public record HotelTower() implements Design<TallBuilding> {
        public TallBuilding kind() { return new TallBuilding(); }
    }
    public record MixedTower() implements Design<TallBuilding> {
        public TallBuilding kind() { return new TallBuilding(); }
    }
    public record RepublicPlaza() implements Design<TallBuilding> {
        public TallBuilding kind() { return new TallBuilding(); }
    }

    // designs of the shelter, and of the gateway
    public record Stall() implements Design<Shelter> { public Shelter kind() { return new Shelter(); } }
    public record Pavilion() implements Design<Shelter> { public Shelter kind() { return new Shelter(); } }
    public record FestiveGateway() implements Design<Gateway> { public Gateway kind() { return new Gateway(); } }
    public record GateTower() implements Design<Gateway> { public Gateway kind() { return new Gateway(); } }
}
