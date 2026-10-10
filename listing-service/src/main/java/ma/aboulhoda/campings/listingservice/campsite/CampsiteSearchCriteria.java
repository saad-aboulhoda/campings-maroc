package ma.aboulhoda.campings.listingservice.campsite;

import ma.aboulhoda.campings.listingservice.campsite.util.Amenity;
import ma.aboulhoda.campings.listingservice.campsite.util.Region;
import ma.aboulhoda.campings.listingservice.unit.util.UnitType;

public record CampsiteSearchCriteria(Region region, String city, UnitType type, Integer guests, Amenity amenity) {
}
