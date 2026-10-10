package ma.aboulhoda.campings.listingservice.campsite.dto.response;

import ma.aboulhoda.campings.listingservice.campsite.util.Amenity;
import ma.aboulhoda.campings.listingservice.campsite.util.CampsiteStatus;
import ma.aboulhoda.campings.listingservice.campsite.util.Region;
import ma.aboulhoda.campings.listingservice.unit.dto.response.UnitDto;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class CampsiteDto {
    private String id;
    private String hostId;
    private String name;
    private String description;
    private Region region;
    private String city;
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private CampsiteStatus status;
    private Set<Amenity> amenities;
    /** Lowest nightly price among active units. */
    private BigDecimal priceFrom;
    private List<UnitDto> units;
    private LocalDateTime createdAt;
}
