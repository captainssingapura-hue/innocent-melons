package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * What is said of a place as a whole, and is in no map of it: where its snow, its scree and its woods begin and end,
 * in metres over the sea, and what kind of rock, of woods and of fields it has.
 *
 * @param snow  where snow lies all year from
 * @param scree where nothing grows from
 * @param trees where trees end
 */
public record PlaceCharacter(double snow, double scree, double trees, Rock rock, WoodsKind woods,
                        CropsKind crops) implements Scalar {

    public PlaceCharacter {
        if (rock == null || woods == null || crops == null || Double.isNaN(snow + scree + trees)) {
            throw new IllegalArgumentException("something of a place's character is left out");
        }
    }
}
