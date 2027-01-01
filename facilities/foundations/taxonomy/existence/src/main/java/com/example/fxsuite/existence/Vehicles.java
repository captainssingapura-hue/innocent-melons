package com.example.fxsuite.existence;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.L2;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Vehicles: what carries people or goods about, and is driven, sailed, flown or drawn. Its kinds are by how an engine
 * has to handle each: by what holds it up and moves it, and, where those are the same, by whether what is right for one
 * would be wrong for the other. A make or a model is a design of one of them, and so is what drives it: an electric car
 * is of the kind the same car with an engine is. What there is none of yet is here too, for an engine to be made for.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code Vehicles.md}.
 */
public final class Vehicles {

    private Vehicles() {
    }

    /** The tree, read once from its leaves. */
    public static final Taxonomy TREE = new Taxonomy("vehicles", new Vehicle(), List.of(new RoadCar(),
            new OffRoadCar(), new MicroVan(), new Truck(), new Bus(), new FarmTractor(), new Quad(), new Trike(),
            new SidecarOutfit(), new Trailer(), new Motorcycle(), new Tracked(), new Boat(), new TiltRotor(), new
                    Gyroplane(), new Multicopter(), new Helicopter(), new TandemHelicopter(), new
                            CoaxialHelicopter(), new Aeroplane(), new Airliner(), new Airship()),
                                    Meanings.INSTANCE.beside(Vehicles.class));

    /** The root. What carries people or goods about. */
    public record Vehicle() implements L0 {
    }

    // on land: on wheels enough to stand by itself, on two and balanced, on tracks
    public record OnLand() implements L1<Vehicle> { public Vehicle parent() { return new Vehicle(); } }
    public record OnWheels() implements L2<OnLand> { public OnLand parent() { return new OnLand(); } }
    public record RoadCar() implements Leaf<OnWheels> { public OnWheels parent() { return new OnWheels(); } }
    public record OffRoadCar() implements Leaf<OnWheels> { public OnWheels parent() { return new OnWheels(); } }
    public record MicroVan() implements Leaf<OnWheels> { public OnWheels parent() { return new OnWheels(); } }

    public record Truck() implements Leaf<OnWheels> { public OnWheels parent() { return new OnWheels(); } }
    public record Bus() implements Leaf<OnWheels> { public OnWheels parent() { return new OnWheels(); } }
    public record FarmTractor() implements Leaf<OnWheels> { public OnWheels parent() { return new OnWheels(); } }
    public record Quad() implements Leaf<OnWheels> { public OnWheels parent() { return new OnWheels(); } }
    public record Trike() implements Leaf<OnWheels> { public OnWheels parent() { return new OnWheels(); } }

    public record SidecarOutfit() implements Leaf<OnWheels> { public OnWheels parent() { return new OnWheels(); } }
    public record Trailer() implements Leaf<OnWheels> { public OnWheels parent() { return new OnWheels(); } }
    public record Balanced() implements L2<OnLand> { public OnLand parent() { return new OnLand(); } }
    public record Motorcycle() implements Leaf<Balanced> { public Balanced parent() { return new Balanced(); } }
    public record OnTracks() implements L2<OnLand> { public OnLand parent() { return new OnLand(); } }
    public record Tracked() implements Leaf<OnTracks> { public OnTracks parent() { return new OnTracks(); } }

    // on water, and in the air
    public record OnWater() implements L1<Vehicle> { public Vehicle parent() { return new Vehicle(); } }
    public record Boat() implements Leaf<OnWater> { public OnWater parent() { return new OnWater(); } }
    public record InAir() implements L1<Vehicle> { public Vehicle parent() { return new Vehicle(); } }
    public record TiltRotor() implements Leaf<InAir> { public InAir parent() { return new InAir(); } }
    public record Gyroplane() implements Leaf<InAir> { public InAir parent() { return new InAir(); } }
    public record Multicopter() implements Leaf<InAir> { public InAir parent() { return new InAir(); } }
    public record Helicopter() implements Leaf<InAir> { public InAir parent() { return new InAir(); } }
    public record TandemHelicopter() implements Leaf<InAir> { public InAir parent() { return new InAir(); } }
    public record CoaxialHelicopter() implements Leaf<InAir> { public InAir parent() { return new InAir(); } }
    public record Aeroplane() implements Leaf<InAir> { public InAir parent() { return new InAir(); } }
    public record Airliner() implements Leaf<InAir> { public InAir parent() { return new InAir(); } }

    public record Airship() implements Leaf<InAir> { public InAir parent() { return new InAir(); } }
}
