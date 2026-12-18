package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;

import java.util.List;

/** The ways round the made-up map is to be driven by, each a list of its roads one after another. */
record TestLoops() implements StatelessFunctionalObject {

    /** All of them. */
    List<Loop> all() {
        return List.of(
                new Loop("the ring, as drawn", List.of("Ring Road 1")),
                new Loop("the ring, the other way", List.of("Ring Road 2")),
                new Loop("the 2nd Ring, as drawn", List.of("2nd Ring 1")),
                new Loop("the 2nd Ring, the other way", List.of("2nd Ring 2")),
                new Loop("old town to market", List.of("Long Avenue 1", "Market Avenue 1", "South Road 2")),
                new Loop("round the market", List.of("Grand Avenue 1", "Mill Street 1", "High Street 2",
                        "Park Street 2")),
                new Loop("old town", List.of("Middle Street 1", "North Street 1", "East Street 2", "Long Avenue 2")),
                new Loop("round the rose", List.of("Park Lane 1", "Rose Circle, west to south",
                        "Rose Circle, south to east", "Terminus Road 2", "High Street East 2", "High Street 2")),
                new Loop("out over the ring", List.of("Rose Road 1", "Rose Bridge 1", "Far Road 1", "Terminus Road 1",
                        "Rose Circle, east to north")),
                new Loop("on and off at Rose Gate", List.of("Rose Road 1", "Rose Gate on", "Ring Road 2",
                        "Rose Gate off", "Rose Road 2", "Rose Circle, north to west", "Rose Circle, west to south",
                        "Rose Circle, south to east", "Rose Circle, east to north")),
                new Loop("on and off at Far Gate", List.of("Far Road 2", "Far Gate on", "Ring Road 1", "Far Gate off",
                        "Rose Bridge 2", "Rose Road 2", "Rose Circle, north to west", "Rose Circle, west to south",
                        "Rose Circle, south to east", "Terminus Road 2")),
                new Loop("the slip south-west", List.of("High Street 1", "Mill Square south-west", "Mill Street 2",
                        "Grand Avenue 2", "Park Street 1")),
                new Loop("the slip north-west", List.of("Rose Street 2", "Mill Square north-west", "High Street 2",
                        "Park Lane 1", "Rose Circle, west to south")),
                new Loop("the slip north-east", List.of("High Street East 2", "Mill Square north-east",
                        "Rose Street 1", "Rose Circle, south to east", "Terminus Road 2")),
                new Loop("the slip south-east", List.of("Mill Street 1", "Mill Square south-east",
                        "High Street East 1", "Station Road 2", "Grand Avenue East 2")),
                new Loop("round Mill Circus", List.of("Mill Road 1", "Mill Circus 2", "Mill Circus 1", "Mill Road 2",
                        "Grand Avenue 2", "Park Street 1", "High Street 1", "Mill Street 2")),
                new Loop("on east and off west at Mill Circus", List.of("Mill Road 1", "Mill Circus 2",
                        "Mill Circus east on", "Ring Road 1", "Mill Circus west off", "Mill Circus 1", "Mill Road 2",
                        "Grand Avenue 2", "Park Street 1", "High Street 1", "Mill Street 2")),
                new Loop("on west and off east at Mill Circus", List.of("Mill Road 1", "Mill Circus west on",
                        "Ring Road 2", "Mill Circus east off", "Mill Road 2", "Grand Avenue 2", "Park Street 1",
                        "High Street 1", "Mill Street 2")),
                new Loop("out to Mill Lane", List.of("Mill Road 1", "Mill Circus 2", "Mill Lane 1", "Mill Circus 1",
                        "Mill Road 2", "Grand Avenue 2", "Park Street 1", "High Street 1", "Mill Street 2")),
                new Loop("off by the loop south-west", List.of("Ring Road 2", "Station loop south-west",
                        "Station Avenue 1", "East Lane 1", "Station Avenue 2", "Grand Avenue East 2", "Mill Road 1",
                        "Mill Circus west on")),
                new Loop("off by the loop north-east", List.of("Ring Road 1", "Station loop north-east",
                        "Station Avenue 2", "Grand Avenue East 2", "Mill Road 1", "Mill Circus 2",
                        "Mill Circus east on")),
                new Loop("off by the slip north-west", List.of("Ring Road 2", "Station slip north-west",
                        "Station Avenue 2", "Grand Avenue East 2", "Mill Road 1", "Mill Circus west on")),
                new Loop("off by the slip south-east", List.of("Ring Road 1", "Station slip south-east",
                        "Station Avenue 1", "East Lane 1", "Station Avenue 2", "Grand Avenue East 2", "Mill Road 1",
                        "Mill Circus 2", "Mill Circus east on")),
                new Loop("old town the other way", List.of("Middle Street 2", "Long Avenue 1", "East Street 1",
                        "North Street 2")),
                new Loop("west and round every loop lane", List.of("West Road 1", "Top Loop 1", "North Street 1",
                        "Hill Loop 1", "East Loop 1", "East Street 2", "Long Avenue 2")),
                new Loop("every loop lane the other way", List.of("Long Avenue 1", "East Street 1", "East Loop 2",
                        "Hill Loop 2", "North Street 2", "Top Loop 2", "West Road 2")),
                new Loop("market to old town", List.of("Market Avenue 2", "Long Avenue 2", "South Road 1")),
                new Loop("round by the station", List.of("Grand Avenue East 1", "Station Road 1", "High Street East 2",
                        "Mill Street 2")),
                new Loop("round the rose to Park Lane", List.of("Park Lane 2", "Park Street 2", "Grand Avenue 1",
                        "Mill Street 1", "Rose Street 1", "Rose Circle, south to east", "Rose Circle, east to north",
                        "Rose Circle, north to west")),
                new Loop("both lanes round beyond the ring", List.of("Grand Avenue East 1", "Station Avenue 1",
                        "East Lane 2", "Station Avenue 2", "Grand Avenue East 2", "Mill Road 1", "Mill Circus 2",
                        "Mill Lane 2", "Mill Circus 1", "Mill Road 2")));
    }
}
